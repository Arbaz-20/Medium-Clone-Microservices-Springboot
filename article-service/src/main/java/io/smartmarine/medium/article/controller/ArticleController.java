package io.smartmarine.medium.article.controller;

import io.smartmarine.medium.article.dto.*;
import io.smartmarine.medium.article.service.ArticleService;
import io.smartmarine.medium.common.dto.PageQuery;
import io.smartmarine.medium.common.dto.PageResponse;
import io.smartmarine.medium.common.security.SecurityUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/articles")
@RequiredArgsConstructor
public class ArticleController {

    private final ArticleService service;

    @PostMapping
    public ResponseEntity<ArticleResponse> create(@Valid @RequestBody CreateArticleRequest req) {
        return ResponseEntity.ok(service.create(req, SecurityUtils.requireUser()));
    }

    @PutMapping("/{slug}")
    public ResponseEntity<ArticleResponse> update(@PathVariable String slug,
                                                  @Valid @RequestBody UpdateArticleRequest req) {
        return ResponseEntity.ok(service.update(slug, req, SecurityUtils.requireUser()));
    }

    @PostMapping("/{slug}/publish")
    public ResponseEntity<ArticleResponse> publish(@PathVariable String slug) {
        return ResponseEntity.ok(service.publish(slug, SecurityUtils.requireUser()));
    }

    @DeleteMapping("/{slug}")
    public ResponseEntity<Void> delete(@PathVariable String slug) {
        service.delete(slug, SecurityUtils.requireUser());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{slug}")
    public ResponseEntity<ArticleResponse> get(@PathVariable String slug) {
        return ResponseEntity.ok(service.getBySlug(slug, SecurityUtils.currentUser().orElse(null)));
    }

    @GetMapping
    public ResponseEntity<PageResponse<ArticleResponse>> list(@ModelAttribute ArticleListFilter filter,
                                                              @ModelAttribute PageQuery pageQuery) {
        return ResponseEntity.ok(service.publicList(filter, pageQuery));
    }

    @GetMapping("/feed/global")
    public ResponseEntity<PageResponse<ArticleResponse>> globalFeed(@ModelAttribute ArticleListFilter filter,
                                                                    @ModelAttribute PageQuery pageQuery) {
        return ResponseEntity.ok(service.publicList(filter, pageQuery));
    }

    @GetMapping("/feed/trending")
    public ResponseEntity<PageResponse<ArticleResponse>> trending(@ModelAttribute ArticleListFilter filter,
                                                                  @ModelAttribute PageQuery pageQuery) {
        return ResponseEntity.ok(service.trending(filter, pageQuery));
    }

    @PostMapping("/feed/following")
    public ResponseEntity<PageResponse<ArticleResponse>> followingFeed(
        @RequestBody Map<String, java.util.List<UUID>> body,
        @ModelAttribute ArticleListFilter filter,
        @ModelAttribute PageQuery pageQuery
    ) {
        return ResponseEntity.ok(service.followingFeed(body.get("authorIds"), filter, pageQuery));
    }

    @GetMapping("/search")
    public ResponseEntity<PageResponse<ArticleResponse>> search(@RequestParam String q,
                                                                @ModelAttribute ArticleListFilter filter,
                                                                @ModelAttribute PageQuery pageQuery) {
        return ResponseEntity.ok(service.search(q, filter, pageQuery));
    }

    @GetMapping("/me")
    public ResponseEntity<PageResponse<ArticleResponse>> mine(@ModelAttribute ArticleListFilter filter,
                                                              @ModelAttribute PageQuery pageQuery) {
        return ResponseEntity.ok(service.myArticles(SecurityUtils.requireUser().userId(), filter, pageQuery));
    }

    @PostMapping("/{slug}/clap")
    public ResponseEntity<Map<String, Long>> clap(@PathVariable String slug,
                                                  @Valid @RequestBody ClapRequest req) {
        long total = service.clap(slug, req.count(), SecurityUtils.requireUser());
        return ResponseEntity.ok(Map.of("clapCount", total));
    }

    @PostMapping("/{slug}/bookmark")
    public ResponseEntity<Void> bookmark(@PathVariable String slug) {
        service.bookmark(slug, SecurityUtils.requireUser().userId());
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{slug}/bookmark")
    public ResponseEntity<Void> unbookmark(@PathVariable String slug) {
        service.unbookmark(slug, SecurityUtils.requireUser().userId());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me/bookmarks")
    public ResponseEntity<PageResponse<ArticleResponse>> bookmarks(@ModelAttribute PageQuery pageQuery) {
        return ResponseEntity.ok(service.myBookmarks(SecurityUtils.requireUser().userId(), pageQuery));
    }

    @PostMapping("/{slug}/report")
    public ResponseEntity<Void> report(@PathVariable String slug,
                                       @Valid @RequestBody ReportRequest req) {
        service.report(slug, req, SecurityUtils.requireUser().userId());
        return ResponseEntity.noContent().build();
    }
}
