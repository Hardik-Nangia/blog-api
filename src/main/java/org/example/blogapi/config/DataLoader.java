package org.example.blogapi.config;

import org.example.blogapi.entity.Article;
import org.example.blogapi.entity.Tag;
import org.example.blogapi.repository.ArticleRepository;
import org.example.blogapi.repository.TagRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@Profile("local")
@Order(1)
public class DataLoader implements CommandLineRunner {

    private final ArticleRepository articleRepository;
    private final TagRepository tagRepository;

    public DataLoader(ArticleRepository articleRepository, TagRepository tagRepository) {
        this.articleRepository = articleRepository;
        this.tagRepository = tagRepository;
    }

    @Override
    public void run(String... args) {
        if (articleRepository.count() > 0) {
            return; // data already exists, don't insert again
        }

        Tag java = getOrCreateTag("java");
        Tag spring = getOrCreateTag("spring");
        Tag database = getOrCreateTag("database");

        Article second = new Article(
                "Learning Spring Boot",
                "Spring Boot makes backend development much easier.",
                LocalDateTime.of(2026, 3, 1, 10, 0));
        second.getTags().add(java);
        second.getTags().add(spring);

        Article first = new Article(
                "Why I Love Java",
                "Java is strongly typed, mature, and everywhere.",
                LocalDateTime.of(2026, 3, 5, 9, 30));
        first.getTags().add(java);
        // second.getTags().add(new Tag("brand-new-tag"));


        Article third = new Article(
                "Understanding MySQL Relationships",
                "Primary keys, foreign keys and join tables explained.",
                LocalDateTime.of(2026, 4, 10, 14, 0));
        third.getTags().add(database);

        Article third1 = new Article(
                "Anderstanding MySQL Relationships",
                "Primary keys, foreign keys and join tables explained.",
                LocalDateTime.of(2026, 4, 10, 14, 0));
        third1.getTags().add(database);


        articleRepository.save(first);
        articleRepository.save(second);
        articleRepository.save(third);
        articleRepository.save(third1);
    }

    private Tag getOrCreateTag(String name) {
        return tagRepository.findByName(name)
                .orElseGet(() -> tagRepository.save(new Tag(name)));
    }
}
