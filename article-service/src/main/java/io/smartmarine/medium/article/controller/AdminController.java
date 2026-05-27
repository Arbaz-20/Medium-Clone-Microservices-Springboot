package io.smartmarine.medium.article.controller;

import io.smartmarine.medium.article.domain.Report;
import io.smartmarine.medium.article.dto.ArticleListFilter;
import io.smartmarine.medium.article.dto.ArticleResponse;
import io.smartmarine.medium.article.service.ArticleService;
import io.smartmarine.medium.common.dto.PageQuery;
import io.smartmarine.medium.common.dto.PageResponse;
import io.smartmarine.medium.common.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final ArticleService articleService;

    @GetMapping("/articles")
    public ResponseEntity<PageResponse<ArticleResponse>> listAll(@ModelAttribute ArticleListFilter filter,
                                                                 @ModelAttribute PageQuery pageQuery) {
        return ResponseEntity.ok(articleService.adminListAll(filter, pageQuery));
    }

    @DeleteMapping("/articles/{slug}")
    public ResponseEntity<Void> remove(@PathVariable String slug) {
        articleService.adminRemove(slug);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/reports")
    public ResponseEntity<PageResponse<Report>> reports(@RequestParam(required = false) Report.Status status,
                                                        @ModelAttribute PageQuery pageQuery) {
        return ResponseEntity.ok(articleService.adminListReports(status, pageQuery));
    }

    @PutMapping("/reports/{id}/resolve")
    public ResponseEntity<Void> resolve(@PathVariable UUID id,
                                        @RequestBody Map<String, String> body) {
        Report.Status status = Report.Status.valueOf(body.getOrDefault("status", "RESOLVED").toUpperCase());
        articleService.adminResolveReport(id, status, SecurityUtils.requireUser().userId());
        return ResponseEntity.noContent().build();
    }
}
