package io.smartmarine.medium.comment.messaging;

import io.smartmarine.medium.common.events.CommentCreatedEvent;
import io.smartmarine.medium.common.events.RabbitTopics;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CommentEventPublisher {
    private final RabbitTemplate rabbit;

    public void publishCreated(CommentCreatedEvent event) {
        rabbit.convertAndSend(RabbitTopics.EXCHANGE, RabbitTopics.COMMENT_CREATED, event);
    }
}
