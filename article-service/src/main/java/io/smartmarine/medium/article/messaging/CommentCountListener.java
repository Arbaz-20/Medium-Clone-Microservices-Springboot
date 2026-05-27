package io.smartmarine.medium.article.messaging;

import io.smartmarine.medium.article.repository.ArticleRepository;
import io.smartmarine.medium.common.events.CommentCreatedEvent;
import io.smartmarine.medium.common.events.RabbitTopics;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class CommentCountListener {

    public static final String QUEUE = "article-service.comment-created";

    private final ArticleRepository articles;

    @Transactional
    @RabbitListener(queues = QUEUE)
    public void onCommentCreated(CommentCreatedEvent event) {
        articles.findById(event.getArticleId()).ifPresent(a -> {
            a.setCommentCount(a.getCommentCount() + 1);
            articles.save(a);
        });
    }

    @Configuration
    static class Bindings {
        @Bean
        Queue articleCommentCreatedQueue() { return new Queue(QUEUE, true); }
        @Bean
        Binding articleCommentCreatedBinding(Queue articleCommentCreatedQueue, TopicExchange mediumExchange) {
            return BindingBuilder.bind(articleCommentCreatedQueue)
                .to(mediumExchange)
                .with(RabbitTopics.COMMENT_CREATED);
        }
    }
}
