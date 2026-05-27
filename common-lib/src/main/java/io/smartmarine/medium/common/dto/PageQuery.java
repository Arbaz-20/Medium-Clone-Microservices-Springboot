package io.smartmarine.medium.common.dto;

import io.smartmarine.medium.common.exception.ApiException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.Set;

/**
 * Uniform pagination + sorting parameters for every list endpoint.
 *
 * <p>Usage in a controller:
 * <pre>
 *   public ResponseEntity&lt;PageResponse&lt;X&gt;&gt; list(@ModelAttribute PageQuery q) {
 *       Pageable pageable = q.toPageable(Set.of("createdAt", "title"), "createdAt");
 *       ...
 *   }
 * </pre>
 *
 * <p>The whitelist exists because Spring builds the ORDER BY clause from the sort field name —
 * accepting arbitrary user input would let a caller break or probe the schema. Any field not on
 * the whitelist falls back to {@code defaultSort} silently rather than erroring, so older clients
 * keep working when fields are renamed.
 */
public class PageQuery {

    public static final int MAX_SIZE = 100;
    public static final int DEFAULT_SIZE = 20;

    private Integer page;
    private Integer size;
    private String sortBy;
    private String sortDir;

    public PageQuery() {}

    public PageQuery(Integer page, Integer size, String sortBy, String sortDir) {
        this.page = page;
        this.size = size;
        this.sortBy = sortBy;
        this.sortDir = sortDir;
    }

    public Integer getPage() { return page; }
    public void setPage(Integer page) { this.page = page; }
    public Integer getSize() { return size; }
    public void setSize(Integer size) { this.size = size; }
    public String getSortBy() { return sortBy; }
    public void setSortBy(String sortBy) { this.sortBy = sortBy; }
    public String getSortDir() { return sortDir; }
    public void setSortDir(String sortDir) { this.sortDir = sortDir; }

    public int pageOrZero() {
        if (page == null || page < 0) return 0;
        return page;
    }

    public int sizeBounded() {
        if (size == null || size <= 0) return DEFAULT_SIZE;
        return Math.min(size, MAX_SIZE);
    }

    public Sort.Direction direction() {
        if (sortDir == null) return Sort.Direction.DESC;
        return switch (sortDir.toLowerCase()) {
            case "asc", "ascending" -> Sort.Direction.ASC;
            case "desc", "descending" -> Sort.Direction.DESC;
            default -> Sort.Direction.DESC;
        };
    }

    /**
     * Build a Pageable. {@code allowedSortFields} is a whitelist; {@code defaultSort} is used
     * when the caller didn't specify sortBy or specified something not on the whitelist.
     */
    public Pageable toPageable(Set<String> allowedSortFields, String defaultSort) {
        String field = (sortBy != null && allowedSortFields.contains(sortBy)) ? sortBy : defaultSort;
        if (field == null) {
            return PageRequest.of(pageOrZero(), sizeBounded());
        }
        return PageRequest.of(pageOrZero(), sizeBounded(), Sort.by(direction(), field));
    }

    /** Strict variant: throws 400 if sortBy is set but not on the whitelist. */
    public Pageable toPageableStrict(Set<String> allowedSortFields, String defaultSort) {
        if (sortBy != null && !sortBy.isBlank() && !allowedSortFields.contains(sortBy)) {
            throw ApiException.badRequest(
                "Unsupported sortBy='" + sortBy + "'. Allowed: " + allowedSortFields);
        }
        return toPageable(allowedSortFields, defaultSort);
    }
}
