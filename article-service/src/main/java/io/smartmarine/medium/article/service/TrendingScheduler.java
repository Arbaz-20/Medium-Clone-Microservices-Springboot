package io.smartmarine.medium.article.service;

import io.smartmarine.medium.article.domain.Article;
import io.smartmarine.medium.article.repository.ArticleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

/**
 * Computes a Hacker-News-style trending score:
 *   score = (claps + 2*comments + 0.5*views) / (hoursSincePublished + 2)^1.5
 * Run every 15 minutes; only scores articles published in the last 14 days.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TrendingScheduler {

    private final ArticleRepository articles;

    @Transactional
    @Scheduled(fixedDelayString = "${trending.refresh-millis:900000}", initialDelay = 60_000)
    public void updateTrendingScores() {
        Instant cutoff = Instant.now().minus(Duration.ofDays(14));
        List<Article> recent = articles.findRecentPublished(cutoff);
        Instant now = Instant.now();
        for (Article a : recent) {
            if (a.getPublishedAt() == null) continue;
            double hours = Math.max(0, Duration.between(a.getPublishedAt(), now).toMinutes() / 60.0);
            double engagement = a.getClapCount() + 2.0 * a.getCommentCount() + 0.5 * a.getViewCount();
            double score = engagement / Math.pow(hours + 2.0, 1.5);
            a.setTrendingScore(score);
        }
        articles.saveAll(recent);
        log.debug("Updated trending scores for {} articles", recent.size());
    }
}
