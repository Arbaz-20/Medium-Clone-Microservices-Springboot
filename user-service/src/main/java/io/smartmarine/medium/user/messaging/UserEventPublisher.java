package io.smartmarine.medium.user.messaging;

import io.smartmarine.medium.common.events.RabbitTopics;
import io.smartmarine.medium.common.events.UserFollowedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UserEventPublisher {
    private final RabbitTemplate rabbit;

    public void publishFollowed(UserFollowedEvent event) {
        rabbit.convertAndSend(RabbitTopics.EXCHANGE, RabbitTopics.USER_FOLLOWED, event);
    }
}
