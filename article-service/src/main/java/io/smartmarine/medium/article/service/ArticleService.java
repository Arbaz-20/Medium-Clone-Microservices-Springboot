package io.smartmarine.medium.article.service;

import io.smartmarine.medium.article.domain.*;
import io.smartmarine.medium.article.dto.*;
import io.smartmarine.medium.article.messaging.ArticleEventPublisher;
import io.smartmarine.medium.article.repository.*;
import io.smartmarine.medium.common.dto.PageQuery;
import io.smartmarine.medium.common.dto.PageResponse;
import io.smartmarine.medium.common.events.ArticleClappedEvent;
import io.smartmarine.medium.common.events.ArticlePublishedEvent;
import io.smartmarine.medium.common.exception.ApiException;
import io.smartmarine.medium.common.security.AuthenticatedUser;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static io.smartmarine.medium.article.repository.ArticleSpecifications.*;

@Service
@RequiredArgsConstructor
public class ArticleService {

    private final ArticleRepository articles;
    private final ClapRepository claps;
    private final BookmarkRepository bookmarks;
    private final ArticleViewRepository views;
    private final ReportRepository reports;
    private final TagService tagService;
    private final SlugService slugService;
    private final ArticleEventPublisher events;

    @Transactional
    public ArticleResponse create(CreateArticleRequest req, AuthenticatedUser user) {
        Article a = Article.builder()
            .slug(slugService.uniqueSlug(req.title()))
            .title(req.title())
            .excerpt(deriveExcerpt(req.excerpt(), req.content()))
            .content(req.content())
            .coverImageUrl(req.coverImageUrl())
            .authorId(user.userId())
            .authorUsername(user.username())
            .status(ArticleStatus.DRAFT)
            .readingTimeMinutes(estimateReadingTime(req.content()))
            .tags(tagService.resolveOrCreate(req.tags()))
            .build();
        return ArticleResponse.from(articles.save(a));
    }

    @Transactional
    public ArticleResponse update(String slug, UpdateArticleRequest req, AuthenticatedUser user) {
        Article a = ownedArticle(slug, user);
        if (req.title() != null) a.setTitle(req.title());
        if (req.excerpt() != null) a.setExcerpt(req.excerpt());
        if (req.content() != null) {
            a.setContent(req.content());
            a.setReadingTimeMinutes(estimateReadingTime(req.content()));
            if (req.excerpt() == null) a.setExcerpt(deriveExcerpt(null, req.content()));
        }
        if (req.coverImageUrl() != null) a.setCoverImageUrl(req.coverImageUrl());
        if (req.tags() != null) a.setTags(tagService.resolveOrCreate(req.tags()));
        Article saved = articles.save(a);
        if (saved.getStatus() == ArticleStatus.PUBLISHED) {
            events.publishUpdated(toPublishedEvent(saved));
        }
        return ArticleResponse.from(saved);
    }

    @Transactional
    public ArticleResponse publish(String slug, AuthenticatedUser user) {
        Article a = ownedArticle(slug, user);
        if (a.getStatus() == ArticleStatus.PUBLISHED) return ArticleResponse.from(a);
        a.setStatus(ArticleStatus.PUBLISHED);
        a.setPublishedAt(Instant.now());
        Article saved = articles.save(a);
        tagService.incrementUsage(saved.getTags());
        events.publishPublished(toPublishedEvent(saved));
        return ArticleResponse.from(saved);
    }

    @Transactional
    public void delete(String slug, AuthenticatedUser user) {
        Article a = ownedArticle(slug, user);
        a.setStatus(ArticleStatus.REMOVED);
        articles.save(a);
        events.publishDeleted(a.getId());
    }

    @Transactional
    public ArticleResponse getBySlug(String slug, AuthenticatedUser viewer) {
        Article a = articles.findBySlug(slug)
            .orElseThrow(() -> ApiException.notFound("Article not found"));
        if (a.getStatus() != ArticleStatus.PUBLISHED) {
            if (viewer == null || (!viewer.userId().equals(a.getAuthorId()) && !viewer.isAdmin())) {
                throw ApiException.notFound("Article not found");
            }
        }
        if (a.getStatus() == ArticleStatus.PUBLISHED) {
            recordView(a, viewer);
        }
        return ArticleResponse.from(a);
    }

    /** Sort fields allowed on the public list/feed/search endpoints. */
    public static final Set<String> PUBLIC_SORT_FIELDS = Set.of(
        "publishedAt", "createdAt", "updatedAt", "title",
        "clapCount", "viewCount", "commentCount", "trendingScore"
    );

    /** Sort fields allowed on the "my articles" endpoint (includes drafts). */
    public static final Set<String> MY_SORT_FIELDS = Set.of(
        "createdAt", "updatedAt", "publishedAt", "title", "status",
        "clapCount", "viewCount", "commentCount"
    );

    /** Sort fields allowed on the admin list endpoint. */
    public static final Set<String> ADMIN_SORT_FIELDS = Set.of(
        "createdAt", "updatedAt", "publishedAt", "title", "status",
        "authorUsername", "clapCount", "viewCount"
    );

    @Transactional(readOnly = true)
    public PageResponse<ArticleResponse> publicList(ArticleListFilter filter, PageQuery pageQuery) {
        Pageable pageable = pageQuery.toPageableStrict(PUBLIC_SORT_FIELDS, "publishedAt");
        Specification<Article> spec = Specification
            .where(status(ArticleStatus.PUBLISHED))
            .and(hasTag(filter.getTag()))
            .and(authorUsername(filter.getAuthorUsername()))
            .and(textSearch(filter.getQ()))
            .and(publishedBetween(filter.getDateFrom(), filter.getDateTo()))
            .and(minClapCount(filter.getMinClaps()));
        return PageResponse.of(articles.findAll(spec, pageable), ArticleResponse::summary);
    }

    @Transactional(readOnly = true)
    public PageResponse<ArticleResponse> trending(ArticleListFilter filter, PageQuery pageQuery) {
        // For trending, ignore caller-supplied sort field and force trendingScore.
        Pageable pageable = PageRequest.of(
            pageQuery.pageOrZero(), pageQuery.sizeBounded(),
            Sort.by(pageQuery.direction(), "trendingScore"));
        Specification<Article> spec = Specification
            .where(status(ArticleStatus.PUBLISHED))
            .and(hasTag(filter.getTag()))
            .and(publishedBetween(filter.getDateFrom(), filter.getDateTo()));
        return PageResponse.of(articles.findAll(spec, pageable), ArticleResponse::summary);
    }

    @Transactional(readOnly = true)
    public PageResponse<ArticleResponse> followingFeed(List<UUID> authorIds,
                                                       ArticleListFilter filter,
                                                       PageQuery pageQuery) {
        if (authorIds == null || authorIds.isEmpty()) {
            return new PageResponse<>(List.of(), pageQuery.pageOrZero(), pageQuery.sizeBounded(), 0, 0, true);
        }
        Pageable pageable = pageQuery.toPageableStrict(PUBLIC_SORT_FIELDS, "publishedAt");
        Specification<Article> spec = Specification
            .where(status(ArticleStatus.PUBLISHED))
            .and((root, q, cb) -> root.get("authorId").in(authorIds))
            .and(hasTag(filter.getTag()))
            .and(textSearch(filter.getQ()))
            .and(publishedBetween(filter.getDateFrom(), filter.getDateTo()));
        return PageResponse.of(articles.findAll(spec, pageable), ArticleResponse::summary);
    }

    @Transactional(readOnly = true)
    public PageResponse<ArticleResponse> search(String q, ArticleListFilter filter, PageQuery pageQuery) {
        if (q == null || q.isBlank()) {
            return new PageResponse<>(List.of(), pageQuery.pageOrZero(), pageQuery.sizeBounded(), 0, 0, true);
        }
        // Merge q into the filter so callers can also pass author/tag/date alongside the search term.
        filter.setQ(q);
        return publicList(filter, pageQuery);
    }

    @Transactional(readOnly = true)
    public PageResponse<ArticleResponse> myArticles(UUID userId,
                                                    ArticleListFilter filter,
                                                    PageQuery pageQuery) {
        Pageable pageable = pageQuery.toPageableStrict(MY_SORT_FIELDS, "updatedAt");
        Specification<Article> spec = Specification
            .where(authorId(userId))
            .and(notRemoved())
            .and(status(filter.getStatus()))
            .and(hasTag(filter.getTag()))
            .and(textSearch(filter.getQ()))
            .and(publishedBetween(filter.getDateFrom(), filter.getDateTo()));
        return PageResponse.of(articles.findAll(spec, pageable), ArticleResponse::summary);
    }

    @Transactional
    public long clap(String slug, int count, AuthenticatedUser user) {
        Article a = publishedArticle(slug);
        Clap c = claps.findByUserIdAndArticleId(user.userId(), a.getId())
            .orElseGet(() -> Clap.builder()
                .userId(user.userId())
                .articleId(a.getId())
                .count(0)
                .build());
        int newCount = Math.min(50, c.getCount() + count);
        int delta = newCount - c.getCount();
        if (delta <= 0) return a.getClapCount();
        c.setCount(newCount);
        claps.save(c);
        a.setClapCount(a.getClapCount() + delta);
        articles.save(a);
        events.publishClapped(ArticleClappedEvent.builder()
            .articleId(a.getId())
            .authorId(a.getAuthorId())
            .clapperId(user.userId())
            .clapCount(delta)
            .occurredAt(Instant.now())
            .build());
        return a.getClapCount();
    }

    @Transactional
    public void bookmark(String slug, UUID userId) {
        Article a = publishedArticle(slug);
        if (bookmarks.findByUserIdAndArticleId(userId, a.getId()).isPresent()) return;
        bookmarks.save(Bookmark.builder().userId(userId).articleId(a.getId()).build());
    }

    @Transactional
    public void unbookmark(String slug, UUID userId) {
        Article a = articles.findBySlug(slug)
            .orElseThrow(() -> ApiException.notFound("Article not found"));
        bookmarks.deleteByUserIdAndArticleId(userId, a.getId());
    }

    /** Sort fields allowed on /me/bookmarks (sorting the bookmark row itself, not the article). */
    public static final Set<String> BOOKMARK_SORT_FIELDS = Set.of("createdAt");

    @Transactional(readOnly = true)
    public PageResponse<ArticleResponse> myBookmarks(UUID userId, PageQuery pageQuery) {
        Pageable pageable = pageQuery.toPageableStrict(BOOKMARK_SORT_FIELDS, "createdAt");
        Page<Bookmark> result = bookmarks.findByUserId(userId, pageable);
        return PageResponse.of(result, b -> articles.findById(b.getArticleId())
            .map(ArticleResponse::summary).orElse(null));
    }

    @Transactional
    public void report(String slug, ReportRequest req, UUID reporterId) {
        Article a = articles.findBySlug(slug)
            .orElseThrow(() -> ApiException.notFound("Article not found"));
        reports.save(Report.builder()
            .articleId(a.getId())
            .reporterId(reporterId)
            .reason(req.reason())
            .details(req.details())
            .build());
    }

    // ---- admin ----

    @Transactional(readOnly = true)
    public PageResponse<ArticleResponse> adminListAll(ArticleListFilter filter, PageQuery pageQuery) {
        Pageable pageable = pageQuery.toPageableStrict(ADMIN_SORT_FIELDS, "createdAt");
        Specification<Article> spec = Specification
            .where(status(filter.getStatus()))
            .and(authorUsername(filter.getAuthorUsername()))
            .and(hasTag(filter.getTag()))
            .and(textSearch(filter.getQ()))
            .and(publishedBetween(filter.getDateFrom(), filter.getDateTo()));
        return PageResponse.of(articles.findAll(spec, pageable), ArticleResponse::summary);
    }

    @Transactional
    public void adminRemove(String slug) {
        Article a = articles.findBySlug(slug)
            .orElseThrow(() -> ApiException.notFound("Article not found"));
        a.setStatus(ArticleStatus.REMOVED);
        articles.save(a);
        events.publishDeleted(a.getId());
    }

    public static final Set<String> REPORT_SORT_FIELDS = Set.of("createdAt", "status", "resolvedAt");

    @Transactional(readOnly = true)
    public PageResponse<Report> adminListReports(Report.Status status, PageQuery pageQuery) {
        Pageable pageable = pageQuery.toPageableStrict(REPORT_SORT_FIELDS, "createdAt");
        Page<Report> result = status == null ? reports.findAll(pageable) : reports.findByStatus(status, pageable);
        return PageResponse.of(result, r -> r);
    }

    @Transactional
    public void adminResolveReport(UUID reportId, Report.Status status, UUID adminId) {
        Report r = reports.findById(reportId)
            .orElseThrow(() -> ApiException.notFound("Report not found"));
        r.setStatus(status);
        r.setResolvedBy(adminId);
        r.setResolvedAt(Instant.now());
        reports.save(r);
    }

    // ---- internal helpers ----

    private Article ownedArticle(String slug, AuthenticatedUser user) {
        Article a = articles.findBySlug(slug)
            .orElseThrow(() -> ApiException.notFound("Article not found"));
        if (!a.getAuthorId().equals(user.userId()) && !user.isAdmin()) {
            throw ApiException.forbidden("Not your article");
        }
        return a;
    }

    private Article publishedArticle(String slug) {
        Article a = articles.findBySlug(slug)
            .orElseThrow(() -> ApiException.notFound("Article not found"));
        if (a.getStatus() != ArticleStatus.PUBLISHED) {
            throw ApiException.badRequest("Article is not published");
        }
        return a;
    }

    private void recordView(Article a, AuthenticatedUser viewer) {
        views.save(ArticleView.builder()
            .articleId(a.getId())
            .userId(viewer == null ? null : viewer.userId())
            .build());
        a.setViewCount(a.getViewCount() + 1);
        articles.save(a);
    }

    private ArticlePublishedEvent toPublishedEvent(Article a) {
        return ArticlePublishedEvent.builder()
            .articleId(a.getId())
            .authorId(a.getAuthorId())
            .slug(a.getSlug())
            .title(a.getTitle())
            .excerpt(a.getExcerpt())
            .tags(a.getTags().stream().map(Tag::getSlug).toList())
            .publishedAt(a.getPublishedAt())
            .build();
    }

    private String deriveExcerpt(String provided, String content) {
        if (provided != null && !provided.isBlank()) return provided;
        if (content == null) return "";
        String stripped = content.replaceAll("\\s+", " ").trim();
        return stripped.length() <= 300 ? stripped : stripped.substring(0, 300) + "…";
    }

    private int estimateReadingTime(String content) {
        if (content == null) return 1;
        int words = content.trim().isEmpty() ? 0 : content.trim().split("\\s+").length;
        return Math.max(1, (int) Math.ceil(words / 200.0));
    }
}
