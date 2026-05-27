package io.smartmarine.medium.notification.messaging;

import io.smartmarine.medium.common.events.*;
import io.smartmarine.medium.notification.domain.Notification;
import io.smartmarine.medium.notification.repository.NotificationRepository;
import io.smartmarine.medium.notification.service.EmailService;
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

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationListeners {

    public static final String Q_FOLLOW = "notification-service.user-followed";
    public static final String Q_COMMENT = "notification-service.comment-created";
    public static final String Q_CLAP = "notification-service.article-clapped";
    public static final String Q_EMAIL = "notification-service.email";

    private final NotificationRepository notifications;
    private final EmailService email;

    @Transactional
    @RabbitListener(queues = Q_FOLLOW)
    public void onUserFollowed(UserFollowedEvent event) {
        notifications.save(Notification.builder()
            .userId(event.getFolloweeId())
            .type(Notification.Type.FOLLOW)
            .actorId(event.getFollowerId())
            .message("started following you")
            .build());
    }

    @Transactional
    @RabbitListener(queues = Q_COMMENT)
    public void onCommentCreated(CommentCreatedEvent event) {
        if (event.getCommenterId().equals(event.getArticleAuthorId())) return;
        notifications.save(Notification.builder()
            .userId(event.getArticleAuthorId())
            .type(Notification.Type.COMMENT)
            .actorId(event.getCommenterId())
            .targetId(event.getArticleId())
            .message("commented on your article: " + event.getSnippet())
            .link("/articles/" + event.getArticleId())
            .build());
    }

    @Transactional
    @RabbitListener(queues = Q_CLAP)
    public void onArticleClapped(ArticleClappedEvent event) {
        if (event.getClapperId().equals(event.getAuthorId())) return;
        notifications.save(Notification.builder()
            .userId(event.getAuthorId())
            .type(Notification.Type.CLAP)
            .actorId(event.getClapperId())
            .targetId(event.getArticleId())
            .message("clapped %d time(s) on your article".formatted(event.getClapCount()))
            .link("/articles/" + event.getArticleId())
            .build());
    }

    @RabbitListener(queues = Q_EMAIL)
    public void onEmail(EmailNotificationEvent event) {
        email.send(event);
    }

    @Configuration
    static class Bindings {
        private Binding bind(Queue q, TopicExchange ex, String key) {
            return BindingBuilder.bind(q).to(ex).with(key);
        }
        @Bean Queue notifFollow() { return new Queue(Q_FOLLOW, true); }
        @Bean Queue notifComment() { return new Queue(Q_COMMENT, true); }
        @Bean Queue notifClap() { return new Queue(Q_CLAP, true); }
        @Bean Queue notifEmail() { return new Queue(Q_EMAIL, true); }

        @Bean Binding bFollow(Queue notifFollow, TopicExchange mediumExchange) {
            return bind(notifFollow, mediumExchange, RabbitTopics.USER_FOLLOWED);
        }
        @Bean Binding bComment(Queue notifComment, TopicExchange mediumExchange) {
            return bind(notifComment, mediumExchange, RabbitTopics.COMMENT_CREATED);
        }
        @Bean Binding bClap(Queue notifClap, TopicExchange mediumExchange) {
            return bind(notifClap, mediumExchange, RabbitTopics.ARTICLE_CLAPPED);
        }
        @Bean Binding bEmail(Queue notifEmail, TopicExchange mediumExchange) {
            return bind(notifEmail, mediumExchange, RabbitTopics.NOTIFICATION_EMAIL);
        }
    }
}
