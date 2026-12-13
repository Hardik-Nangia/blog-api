package org.example.blogapi.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.example.blogapi.dto.ArticleResponse;
import org.example.blogapi.dto.PageResponse;
import org.example.blogapi.service.ArticleService;
import org.example.blogapi.dto.ArticleRequest;

import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;

import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.format.annotation.DateTimeFormat;

import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import java.net.URI;
import java.time.LocalDate;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/articles")
@Tag(name = "Articles", description = "Create, read, update, delete and search blog articles")
public class ArticleController {

    private final ArticleService articleService;

    public ArticleController(ArticleService articleService) {
        this.articleService = articleService;
    }

    @Operation(summary = "Get one article by ID")
    @ApiResponse(responseCode = "200", description = "The article")
    @ApiResponse(responseCode = "404", description = "No article with that ID",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @GetMapping("/{id}")
    public ArticleResponse getArticle(@PathVariable Long id) {
        return articleService.getArticleById(id);
    }

    @Operation(summary = "List articles",
            description = "Returns a page of articles. All filters are optional and can be combined.")
    @ApiResponse(responseCode = "200", description = "Page of articles (may be empty)")
    @ApiResponse(responseCode = "400", description = "Invalid paging, sorting or date parameter",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @GetMapping
    public PageResponse<ArticleResponse> getAllArticles(
            @RequestParam(required = false) String tag,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate publishedAfter,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate publishedBefore,
            @RequestParam(defaultValue="0") int page,
            @RequestParam(defaultValue="10") int size,
            @RequestParam(defaultValue = "publishedAt,desc") String sort
            ) {
        return articleService.getAllArticles(tag,publishedAfter,publishedBefore,page,size,sort);
    }

    @Operation(summary = "Create an article",
            description = "Tags are trimmed and lowercased. Unknown tags are created, existing ones are reused.")
    @ApiResponse(responseCode = "201", description = "Created. The Location header holds the new URL")
    @ApiResponse(responseCode = "400", description = "Validation failed or malformed JSON",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PostMapping
    public ResponseEntity<ArticleResponse> createArticle(@Valid @RequestBody ArticleRequest request) {
        ArticleResponse created = articleService.createArticle(request);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();

        return ResponseEntity.created(location).body(created);
    }

    @Operation(summary = "Replace an article",
            description = "Full replacement. If publishedAt is omitted the old date is kept.")
    @ApiResponse(responseCode = "200", description = "The updated article")
    @ApiResponse(responseCode = "400", description = "Validation failed",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "No article with that ID",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PutMapping("/{id}")
    public ArticleResponse updateArticle(@PathVariable Long id,@Valid @RequestBody ArticleRequest request) {
        return articleService.updateArticle(id,request);
    }

    @Operation(summary = "Delete an article",
            description = "Removes the article and its tag links. The tags themselves are kept.")
    @ApiResponse(responseCode = "204", description = "Deleted, no body")
    @ApiResponse(responseCode = "404", description = "No article with that ID",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteArticle(@PathVariable Long id) {
        articleService.deleteArticle(id);
    }
}
