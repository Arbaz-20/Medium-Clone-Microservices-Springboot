package io.smartmarine.medium.comment.controller;

import io.smartmarine.medium.comment.dto.CommentResponse;
import io.smartmarine.medium.comment.dto.CreateCommentRequest;
import io.smartmarine.medium.comment.service.CommentService;
import io.smartmarine.medium.common.dto.PageQuery;
import io.smartmarine.medium.common.dto.PageResponse;
import io.smartmarine.medium.common.security.SecurityUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @PostMapping
    public ResponseEntity<CommentResponse> create(@Valid @RequestBody CreateCommentRequest req) {
        return ResponseEntity.ok(commentService.create(req, SecurityUtils.requireUser()));
    }

    @GetMapping("/article/{articleId}")
    public ResponseEntity<PageResponse<CommentResponse>> byArticle(
        @PathVariable UUID articleId,
        @RequestParam(required = false) String q,
        @RequestParam(required = false) UUID authorId,
        @ModelAttribute PageQuery pageQuery
    ) {
        return ResponseEntity.ok(commentService.listForArticle(articleId, q, authorId, pageQuery));
    }

    @GetMapping("/{commentId}/replies")
    public ResponseEntity<PageResponse<CommentResponse>> replies(
        @PathVariable UUID commentId,
        @RequestParam(required = false) String q,
        @RequestParam(required = false) UUID authorId,
        @ModelAttribute PageQuery pageQuery
    ) {
        return ResponseEntity.ok(commentService.listReplies(commentId, q, authorId, pageQuery));
    }

    @DeleteMapping("/{commentId}")
    public ResponseEntity<Void> delete(@PathVariable UUID commentId) {
        commentService.delete(commentId, SecurityUtils.requireUser());
        return ResponseEntity.noContent().build();
    }
}
