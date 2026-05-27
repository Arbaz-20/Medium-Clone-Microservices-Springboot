package io.smartmarine.medium.user.messaging;

import io.smartmarine.medium.common.events.RabbitTopics;
import io.smartmarine.medium.common.events.UserRegisteredEvent;
import io.smartmarine.medium.user.domain.Profile;
import io.smartmarine.medium.user.repository.ProfileRepository;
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

@Slf4j
@Component
@RequiredArgsConstructor
public class UserRegisteredListener {

    public static final String QUEUE = "user-service.user-registered";

    private final ProfileRepository profiles;

    @RabbitListener(queues = QUEUE)
    public void onUserRegistered(UserRegisteredEvent event) {
        log.info("Received UserRegistered for {}", event.getUsername());
        if (profiles.existsById(event.getUserId())) return;
        Profile p = Profile.builder()
            .userId(event.getUserId())
            .username(event.getUsername())
            .email(event.getEmail())
            .displayName(event.getUsername())
            .followerCount(0)
            .followingCount(0)
            .build();
        profiles.save(p);
    }

    @Configuration
    static class Bindings {
        @Bean
        Queue userRegisteredQueue() { return new Queue(QUEUE, true); }
        @Bean
        Binding userRegisteredBinding(Queue userRegisteredQueue, TopicExchange mediumExchange) {
            return BindingBuilder.bind(userRegisteredQueue).to(mediumExchange).with(RabbitTopics.USER_REGISTERED);
        }
    }
}
