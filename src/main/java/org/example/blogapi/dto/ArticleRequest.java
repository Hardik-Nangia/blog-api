package org.example.blogapi.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.Set;

public record ArticleRequest(

        @Schema(example = "Why I Love Spring Boot")
        @NotBlank(message = "Title is required")
        @Size(max = 255, message = "Title must be at most 255 characters")
        String title,

        @Schema(example = "Spring Boot removes a lot of boilerplate...")
        @NotBlank(message = "Content is required")
        @Size(max=10000, message = "content can be at most 10k characters")
        String content,

        @Schema(description = "Optional. Defaults to now on create, kept on update",
                example = "2026-05-01T08:00:00")
        LocalDateTime publishedAt,

        @Schema(description = "Tag names, trimmed and lowercased by the server",
                example = "[\"java\", \"spring\"]")
        Set<@NotBlank(message = "Tags must not be blank")
        @Size(max = 50, message = "Each tag must be at most 50 characters")String> tags
) {
}

// no id,createdAt,updatedAt
