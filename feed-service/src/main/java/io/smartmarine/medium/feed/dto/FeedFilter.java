package io.smartmarine.medium.feed.dto;

import java.time.Instant;

public class FeedFilter {
    private String tag;
    private String q;
    private Instant dateFrom;
    private Instant dateTo;

    public String getTag() { return tag; }
    public void setTag(String tag) { this.tag = tag; }
    public String getQ() { return q; }
    public void setQ(String q) { this.q = q; }
    public Instant getDateFrom() { return dateFrom; }
    public void setDateFrom(Instant dateFrom) { this.dateFrom = dateFrom; }
    public Instant getDateTo() { return dateTo; }
    public void setDateTo(Instant dateTo) { this.dateTo = dateTo; }
}
