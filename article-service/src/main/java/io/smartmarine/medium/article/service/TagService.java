package io.smartmarine.medium.article.service;

import com.github.slugify.Slugify;
import io.smartmarine.medium.article.domain.Tag;
import io.smartmarine.medium.article.repository.TagRepository;
import io.smartmarine.medium.common.dto.PageQuery;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class TagService {

    private final TagRepository tagRepository;
    private final Slugify slugify = Slugify.builder().lowerCase(true).build();

    @Transactional
    public Set<Tag> resolveOrCreate(Set<String> tagNames) {
        Set<Tag> result = new HashSet<>();
        if (tagNames == null) return result;
        for (String raw : tagNames) {
            if (raw == null || raw.isBlank()) continue;
            String slug = slugify.slugify(raw.trim());
            Tag tag = tagRepository.findBySlug(slug).orElseGet(() ->
                tagRepository.save(Tag.builder()
                    .slug(slug)
                    .name(raw.trim())
                    .useCount(0)
                    .build()));
            result.add(tag);
        }
        return result;
    }

    @Transactional
    public void incrementUsage(Set<Tag> tags) {
        for (Tag t : tags) {
            t.setUseCount(t.getUseCount() + 1);
            tagRepository.save(t);
        }
    }

    public static final Set<String> SORT_FIELDS = Set.of("useCount", "name", "slug", "createdAt");

    public Page<Tag> list(String q, PageQuery pageQuery) {
        Pageable pageable = pageQuery.toPageableStrict(SORT_FIELDS, "useCount");
        if (q != null && !q.isBlank()) {
            return tagRepository.findByNameContainingIgnoreCase(q.trim(), pageable);
        }
        // If caller didn't ask for any sort, keep the convenient "popular tags" default.
        if (pageQuery.getSortBy() == null) {
            return tagRepository.findAllByOrderByUseCountDesc(pageable);
        }
        return tagRepository.findAll(pageable);
    }
}
