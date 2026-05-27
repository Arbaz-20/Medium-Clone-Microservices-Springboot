package io.smartmarine.medium.feed.messaging;

import io.smartmarine.medium.common.events.ArticleClappedEvent;
import io.smartmarine.medium.common.events.ArticlePublishedEvent;
import io.smartmarine.medium.common.events.RabbitTopics;
import io.smartmarine.medium.common.events.UserFollowedEvent;
import io.smartmarine.medium.feed.domain.FeedArticle;
import io.smartmarine.medium.feed.domain.FeedFollow;
import io.smartmarine.medium.feed.repository.FeedArticleRepository;
import io.smartmarine.medium.feed.repository.FeedFollowRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class FeedEventListeners {

    public static final String Q_ARTICLE_PUBLISHED = "feed-service.article-published";
    public static final String Q_ARTICLE_UPDATED = "feed-service.article-updated";
    public static final String Q_ARTICLE_DELETED = "feed-service.article-deleted";
    public static final String Q_ARTICLE_CLAPPED = "feed-service.article-clapped";
    public static final String Q_USER_FOLLOWED = "feed-service.user-followed";

    private final FeedArticleRepository feedArticles;
    private final FeedFollowRepository feedFollows;

    @Transactional
    @RabbitListener(queues = Q_ARTICLE_PUBLISHED)
    public void onArticlePublished(ArticlePublishedEvent event) {
        FeedArticle a = feedArticles.findById(event.getArticleId())
            .orElseGet(() -> FeedArticle.builder().articleId(event.getArticleId()).build());
        a.setAuthorId(event.getAuthorId());
        a.setSlug(event.getSlug());
        a.setTitle(event.getTitle());
        a.setExcerpt(event.getExcerpt());
        a.setTags(event.getTags());
        a.setPublishedAt(event.getPublishedAt());
        a.setDeleted(false);
        feedArticles.save(a);
    }

    @Transactional
    @RabbitListener(queues = Q_ARTICLE_UPDATED)
    public void onArticleUpdated(ArticlePublishedEvent event) {
        onArticlePublished(event);
    }

    @Transactional
    @RabbitListener(queues = Q_ARTICLE_DELETED)
    public void onArticleDeleted(String articleId) {
        try {
            UUID id = UUID.fromString(articleId.replace("\"", ""));
            feedArticles.findById(id).ifPresent(a -> {
                a.setDeleted(true);
                feedArticles.save(a);
            });
        } catch (IllegalArgumentException e) {
            log.warn("Bad article id payload: {}", articleId);
        }
    }

    @Transactional
    @RabbitListener(queues = Q_ARTICLE_CLAPPED)
    public void onArticleClapped(ArticleClappedEvent event) {
        feedArticles.findById(event.getArticleId()).ifPresent(a -> {
            a.setScore(a.getScore() + event.getClapCount());
            feedArticles.save(a);
        });
    }

    @Transactional
    @RabbitListener(queues = Q_USER_FOLLOWED)
    public void onUserFollowed(UserFollowedEvent event) {
        if (feedFollows.existsByFollowerIdAndFolloweeId(event.getFollowerId(), event.getFolloweeId())) return;
        feedFollows.save(FeedFollow.builder()
            .followerId(event.getFollowerId())
            .followeeId(event.getFolloweeId())
            .build());
    }

    @Configuration
    static class Bindings {
        private Binding bind(Queue q, TopicExchange ex, String key) {
            return BindingBuilder.bind(q).to(ex).with(key);
        }
        @Bean Queue feedArticlePublished() { return new Queue(Q_ARTICLE_PUBLISHED, true); }
        @Bean Queue feedArticleUpdated() { return new Queue(Q_ARTICLE_UPDATED, true); }
        @Bean Queue feedArticleDeleted() { return new Queue(Q_ARTICLE_DELETED, true); }
        @Bean Queue feedArticleClapped() { return new Queue(Q_ARTICLE_CLAPPED, true); }
        @Bean Queue feedUserFollowed() { return new Queue(Q_USER_FOLLOWED, true); }

        @Bean Binding bArticlePublished(Queue feedArticlePublished, TopicExchange mediumExchange) {
            return bind(feedArticlePublished, mediumExchange, RabbitTopics.ARTICLE_PUBLISHED);
        }
        @Bean Binding bArticleUpdated(Queue feedArticleUpdated, TopicExchange mediumExchange) {
            return bind(feedArticleUpdated, mediumExchange, RabbitTopics.ARTICLE_UPDATED);
        }
        @Bean Binding bArticleDeleted(Queue feedArticleDeleted, TopicExchange mediumExchange) {
            return bind(feedArticleDeleted, mediumExchange, RabbitTopics.ARTICLE_DELETED);
        }
        @Bean Binding bArticleClapped(Queue feedArticleClapped, TopicExchange mediumExchange) {
            return bind(feedArticleClapped, mediumExchange, RabbitTopics.ARTICLE_CLAPPED);
        }
        @Bean Binding bUserFollowed(Queue feedUserFollowed, TopicExchange mediumExchange) {
            return bind(feedUserFollowed, mediumExchange, RabbitTopics.USER_FOLLOWED);
        }
    }
}
