package org.example.blogapi.service;

import org.example.blogapi.dto.ArticleRequest;
import org.example.blogapi.dto.ArticleResponse;
import org.example.blogapi.entity.Article;
import org.example.blogapi.entity.Tag;
import org.example.blogapi.exception.ArticleNotFoundException;
import org.example.blogapi.exception.InvalidRequestException;
import org.example.blogapi.repository.ArticleRepository;
import org.example.blogapi.repository.TagRepository;
import org.example.blogapi.dto.PageResponse;
import org.example.blogapi.specifications.ArticleSpecifications;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;
import java.time.LocalDate;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class ArticleService {
    private final ArticleRepository articleRepository;
    private final TagRepository tagRepository;

    // Constructor injection: Spring passes in the ArticleRepository bean.
    public ArticleService(ArticleRepository articleRepository, TagRepository tagRepository) {
        this.articleRepository = articleRepository;
        this.tagRepository = tagRepository;
    }

    private Article findArticleOrThrow(Long id) {
        return articleRepository.findById(id).
                orElseThrow(() -> new ArticleNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public ArticleResponse getArticleById(Long id) {
        return ArticleResponse.from(findArticleOrThrow(id));
    }

    @Transactional(readOnly = true)
    public PageResponse<ArticleResponse> getAllArticles(String tag, LocalDate publishedAfter, LocalDate publishedBefore, int page, int size, String sort) {
        validatePaging(page,size);
        validateDateRange(publishedAfter, publishedBefore);

        String normalizedTag = (tag == null || tag.isBlank()) ? null : tag.trim().toLowerCase();
        LocalDateTime from = publishedAfter != null ? publishedAfter.atStartOfDay() : null;
        LocalDateTime before = publishedBefore != null ? publishedBefore.plusDays(1).atStartOfDay() : null;

        Specification<Article> spec = ArticleSpecifications.withFilters(normalizedTag, from, before);
        Pageable pageable = PageRequest.of(page, size, buildSort(sort));

        Page<ArticleResponse> result = articleRepository.findAll(spec, pageable).map(ArticleResponse::from);
        return PageResponse.from(result);
    }

    @Transactional
    public ArticleResponse createArticle(ArticleRequest request) {
        LocalDateTime publishedAt = request.publishedAt() != null
                ? request.publishedAt()
                : LocalDateTime.now();

        Article article = new Article(request.title(), request.content(), publishedAt);
        article.setTags(resolveTags(request.tags()));

        Article saved = articleRepository.save(article);
        return ArticleResponse.from(saved);
    }

    private Set<Tag> resolveTags(Set<String> tagNames) {
        Set<Tag> tags = new HashSet<>();
        if (tagNames == null) {
            return tags;
        }
        for (String rawName : tagNames) {
            String name = rawName.trim().toLowerCase();
            if (name.isEmpty()) {
                continue;
            }
            Tag tag = tagRepository.findByName(name)
                    .orElseGet(() -> tagRepository.save(new Tag(name)));
            tags.add(tag);
        }
        return tags;
    }

    @Transactional
    public ArticleResponse updateArticle(Long id, ArticleRequest request) {
        Article article = findArticleOrThrow(id); // entity or 404 exception

        article.setTitle(request.title());
        article.setContent(request.content());
        if (request.publishedAt() != null) {
            article.setPublishedAt(request.publishedAt());
        }

        article.getTags().clear();
        article.getTags().addAll(resolveTags(request.tags()));

        return ArticleResponse.from(article);
    }

    @Transactional
    public void deleteArticle(Long id) {
        Article article = findArticleOrThrow(id);
        articleRepository.delete(article);
    }

    private static final List<String> SORTABLE_FIELDS = List.of("publishedAt", "createdAt", "updatedAt", "title");

    private Sort buildSort(String sort) {
        String[] parts = sort.split(",");
        String field = parts[0].trim();

        if (!SORTABLE_FIELDS.contains(field))
            throw new InvalidRequestException("Cannot sort by " + field + ". Allowed fields are " + SORTABLE_FIELDS);

        Sort.Direction direction = Sort.Direction.ASC;
        if (parts.length > 1) {
            String dir = parts[1].trim();
            if (dir.equalsIgnoreCase("desc")) direction = Sort.Direction.DESC;
            else if (!dir.equalsIgnoreCase("asc"))
                throw new InvalidRequestException("Sort direction must be asc or desc , but was " + dir + " ");
        }

        return Sort.by(direction, field).and(Sort.by(Sort.Direction.ASC, "id"));
    }

    static int maxPageSize = 100;

    private void validatePaging(int page, int size) {
        if(page<0) throw new InvalidRequestException("Page must be greater than or equal to 0");
        if(size<1 || size>maxPageSize) throw new InvalidRequestException("Size must be between 1 and "+maxPageSize);
    }

    private void validateDateRange(LocalDate after, LocalDate before) {
        if(after!=null && before!=null && after.isAfter(before)) throw new InvalidRequestException("publishedAfter must not be later than publishedBefore");
    }
}
