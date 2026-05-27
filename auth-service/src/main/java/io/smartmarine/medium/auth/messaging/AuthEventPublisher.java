package io.smartmarine.medium.auth.messaging;

import io.smartmarine.medium.common.events.EmailNotificationEvent;
import io.smartmarine.medium.common.events.RabbitTopics;
import io.smartmarine.medium.common.events.UserRegisteredEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class AuthEventPublisher {

    private final RabbitTemplate rabbit;

    public void publishUserRegistered(UserRegisteredEvent event) {
        log.info("Publishing UserRegistered for {}", event.getEmail());
        rabbit.convertAndSend(RabbitTopics.EXCHANGE, RabbitTopics.USER_REGISTERED, event);

        EmailNotificationEvent email = EmailNotificationEvent.builder()
            .to(event.getEmail())
            .subject("Verify your Medium Clone account")
            .template("email-verification")
            .variables(Map.of(
                "username", event.getUsername(),
                "verificationToken", event.getVerificationToken()
            ))
            .build();
        rabbit.convertAndSend(RabbitTopics.EXCHANGE, RabbitTopics.NOTIFICATION_EMAIL, email);
    }

    public void publishPasswordReset(String email, String username, String resetToken) {
        EmailNotificationEvent ev = EmailNotificationEvent.builder()
            .to(email)
            .subject("Reset your Medium Clone password")
            .template("password-reset")
            .variables(Map.of("username", username, "resetToken", resetToken))
            .build();
        rabbit.convertAndSend(RabbitTopics.EXCHANGE, RabbitTopics.NOTIFICATION_EMAIL, ev);
    }
}
