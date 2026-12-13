package org.example.blogapi.specifications;

import org.example.blogapi.entity.Article;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public final class ArticleSpecifications {
    private ArticleSpecifications() {
    }

    public static Specification<Article> withFilters(String tagName,
                                                     LocalDateTime publishedFrom,
                                                     LocalDateTime publishedBefore) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (tagName != null) {
                predicates.add(cb.equal(root.join("tags").get("name"), tagName));
            }
            if (publishedFrom != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("publishedAt"), publishedFrom));
            }
            if (publishedBefore != null) {
                predicates.add(cb.lessThan(root.get("publishedAt"), publishedBefore));
            }

            return cb.and(predicates.toArray(new Predicate[0]));

        };
    }
}
