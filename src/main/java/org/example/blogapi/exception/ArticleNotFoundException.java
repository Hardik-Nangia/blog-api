package org.example.blogapi.exception;

public class ArticleNotFoundException extends RuntimeException {

    public ArticleNotFoundException(Long id) {
        super("Article with id "+id+" does not exist");
    }
}
