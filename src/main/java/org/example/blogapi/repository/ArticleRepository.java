package org.example.blogapi.repository;

import org.example.blogapi.entity.Article;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import java.util.List;

public interface ArticleRepository extends JpaRepository<Article,Long>,JpaSpecificationExecutor<Article> {
    List<Article> findByTitleContainingIgnoreCase(String keyword);
}
