package io.smartmarine.medium.feed.service;

import io.smartmarine.medium.common.dto.PageQuery;
import io.smartmarine.medium.common.dto.PageResponse;
import io.smartmarine.medium.feed.dto.FeedArticleResponse;
import io.smartmarine.medium.feed.dto.FeedFilter;
import io.smartmarine.medium.feed.repository.FeedArticleRepository;
import io.smartmarine.medium.feed.repository.FeedFollowRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FeedService {

    public static final Set<String> SORT_FIELDS = Set.of("publishedAt", "score", "title");

    private final FeedArticleRepository feedArticles;
    private final FeedFollowRepository feedFollows;

    @Transactional(readOnly = true)
    public PageResponse<FeedArticleResponse> followingFeed(UUID userId, FeedFilter filter, PageQuery pageQuery) {
        List<UUID> followees = feedFollows.findByFollowerId(userId).stream()
            .map(f -> f.getFolloweeId()).toList();
        if (followees.isEmpty()) {
            return new PageResponse<>(List.of(), pageQuery.pageOrZero(), pageQuery.sizeBounded(), 0, 0, true);
        }
        Pageable pageable = pageQuery.toPageableStrict(SORT_FIELDS, "publishedAt");
        return PageResponse.of(
            feedArticles.findFollowingFeed(followees, filter.getTag(), filter.getQ(),
                filter.getDateFrom(), filter.getDateTo(), pageable),
            FeedArticleResponse::from);
    }

    @Transactional(readOnly = true)
    public PageResponse<FeedArticleResponse> tagFeed(String tag, FeedFilter filter, PageQuery pageQuery) {
        Pageable pageable = pageQuery.toPageableStrict(SORT_FIELDS, "publishedAt");
        return PageResponse.of(
            feedArticles.findByTagFiltered(tag, filter.getQ(),
                filter.getDateFrom(), filter.getDateTo(), pageable),
            FeedArticleResponse::from);
    }

    @Transactional(readOnly = true)
    public PageResponse<FeedArticleResponse> discover(List<String> tags, FeedFilter filter, PageQuery pageQuery) {
        if (tags == null || tags.isEmpty()) {
            return new PageResponse<>(List.of(), pageQuery.pageOrZero(), pageQuery.sizeBounded(), 0, 0, true);
        }
        // Default to score-desc for discover; callers can override via sortBy.
        if (pageQuery.getSortBy() == null) pageQuery.setSortBy("score");
        Pageable pageable = pageQuery.toPageableStrict(SORT_FIELDS, "score");
        return PageResponse.of(
            feedArticles.findByTagsScored(tags, filter.getQ(),
                filter.getDateFrom(), filter.getDateTo(), pageable),
            FeedArticleResponse::from);
    }
}
