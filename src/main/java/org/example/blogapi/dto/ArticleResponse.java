package org.example.blogapi.dto;

import org.example.blogapi.entity.Article;
import org.example.blogapi.entity.Tag;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.stream.Collectors;

public record ArticleResponse(
        Long id,
        String title,
        String content,
        LocalDateTime publishedAt,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        Set<String> tags
) {

    // Entity -> DTO
    public static ArticleResponse from(Article article) {
        Set<String> tagNames = article.getTags().stream()
                .map(Tag::getName)
                .collect(Collectors.toSet());

        return new ArticleResponse(
                article.getId(),
                article.getTitle(),
                article.getContent(),
                article.getPublishedAt(),
                article.getCreatedAt(),
                article.getUpdatedAt(),
                tagNames
        );
    }
}
