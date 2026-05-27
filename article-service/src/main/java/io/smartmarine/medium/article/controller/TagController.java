package io.smartmarine.medium.article.controller;

import io.smartmarine.medium.article.domain.Tag;
import io.smartmarine.medium.article.service.TagService;
import io.smartmarine.medium.common.dto.PageQuery;
import io.smartmarine.medium.common.dto.PageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tags")
@RequiredArgsConstructor
public class TagController {

    private final TagService tagService;

    @GetMapping
    public ResponseEntity<PageResponse<TagDto>> list(
        @RequestParam(required = false) String q,
        @ModelAttribute PageQuery pageQuery
    ) {
        return ResponseEntity.ok(PageResponse.of(tagService.list(q, pageQuery), TagDto::from));
    }

    public record TagDto(String slug, String name, long useCount) {
        static TagDto from(Tag t) { return new TagDto(t.getSlug(), t.getName(), t.getUseCount()); }
    }
}
