package io.smartmarine.medium.feed.controller;

import io.smartmarine.medium.common.dto.PageQuery;
import io.smartmarine.medium.common.dto.PageResponse;
import io.smartmarine.medium.common.security.SecurityUtils;
import io.smartmarine.medium.feed.dto.FeedArticleResponse;
import io.smartmarine.medium.feed.dto.FeedFilter;
import io.smartmarine.medium.feed.service.FeedService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/feed")
@RequiredArgsConstructor
public class FeedController {

    private final FeedService feedService;

    @GetMapping("/following")
    public ResponseEntity<PageResponse<FeedArticleResponse>> following(
        @ModelAttribute FeedFilter filter,
        @ModelAttribute PageQuery pageQuery
    ) {
        return ResponseEntity.ok(
            feedService.followingFeed(SecurityUtils.requireUser().userId(), filter, pageQuery));
    }

    @GetMapping("/tag/{tag}")
    public ResponseEntity<PageResponse<FeedArticleResponse>> byTag(
        @PathVariable String tag,
        @ModelAttribute FeedFilter filter,
        @ModelAttribute PageQuery pageQuery
    ) {
        return ResponseEntity.ok(feedService.tagFeed(tag, filter, pageQuery));
    }

    @GetMapping("/discover")
    public ResponseEntity<PageResponse<FeedArticleResponse>> discover(
        @RequestParam List<String> tags,
        @ModelAttribute FeedFilter filter,
        @ModelAttribute PageQuery pageQuery
    ) {
        return ResponseEntity.ok(feedService.discover(tags, filter, pageQuery));
    }
}
