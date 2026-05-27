package io.smartmarine.medium.article.messaging;

import io.smartmarine.medium.common.events.ArticleClappedEvent;
import io.smartmarine.medium.common.events.ArticlePublishedEvent;
import io.smartmarine.medium.common.events.RabbitTopics;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ArticleEventPublisher {

    private final RabbitTemplate rabbit;

    public void publishPublished(ArticlePublishedEvent event) {
        rabbit.convertAndSend(RabbitTopics.EXCHANGE, RabbitTopics.ARTICLE_PUBLISHED, event);
    }

    public void publishClapped(ArticleClappedEvent event) {
        rabbit.convertAndSend(RabbitTopics.EXCHANGE, RabbitTopics.ARTICLE_CLAPPED, event);
    }

    public void publishUpdated(ArticlePublishedEvent event) {
        rabbit.convertAndSend(RabbitTopics.EXCHANGE, RabbitTopics.ARTICLE_UPDATED, event);
    }

    public void publishDeleted(java.util.UUID articleId) {
        rabbit.convertAndSend(RabbitTopics.EXCHANGE, RabbitTopics.ARTICLE_DELETED, articleId.toString());
    }
}
