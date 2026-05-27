package io.smartmarine.medium.article.service;

import com.github.slugify.Slugify;
import io.smartmarine.medium.article.repository.ArticleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SlugService {

    private final ArticleRepository articles;
    private final Slugify slugify = Slugify.builder().lowerCase(true).build();

    public String uniqueSlug(String title) {
        String base = slugify.slugify(title);
        if (base.isBlank()) base = "article";
        String candidate = base;
        int suffix = 2;
        while (articles.existsBySlug(candidate)) {
            candidate = base + "-" + suffix++;
        }
        return candidate;
    }
}
