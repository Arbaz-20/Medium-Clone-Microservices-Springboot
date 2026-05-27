package io.smartmarine.medium.article.dto;

import io.smartmarine.medium.article.domain.ArticleStatus;

import java.time.Instant;

/**
 * Optional filters for the article list/feed endpoints. Bound from query string via
 * {@code @ModelAttribute} so Spring populates the fields with sensible defaults (null = ignored).
 */
public class ArticleListFilter {

    private String tag;
    private String authorUsername;
    private ArticleStatus status;
    private String q;
    private Instant dateFrom;
    private Instant dateTo;
    private Long minClaps;

    public String getTag() { return tag; }
    public void setTag(String tag) { this.tag = tag; }
    public String getAuthorUsername() { return authorUsername; }
    public void setAuthorUsername(String authorUsername) { this.authorUsername = authorUsername; }
    public ArticleStatus getStatus() { return status; }
    public void setStatus(ArticleStatus status) { this.status = status; }
    public String getQ() { return q; }
    public void setQ(String q) { this.q = q; }
    public Instant getDateFrom() { return dateFrom; }
    public void setDateFrom(Instant dateFrom) { this.dateFrom = dateFrom; }
    public Instant getDateTo() { return dateTo; }
    public void setDateTo(Instant dateTo) { this.dateTo = dateTo; }
    public Long getMinClaps() { return minClaps; }
    public void setMinClaps(Long minClaps) { this.minClaps = minClaps; }
}
