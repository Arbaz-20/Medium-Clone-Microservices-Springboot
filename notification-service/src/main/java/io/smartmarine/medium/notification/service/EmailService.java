package io.smartmarine.medium.notification.service;

import io.smartmarine.medium.common.events.EmailNotificationEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * Sends emails. When `mail.enabled` is false (default for dev/docker), logs instead of sending —
 * this avoids needing real SMTP credentials to run the stack locally.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${mail.enabled:false}")
    private boolean mailEnabled;

    @Value("${mail.from:no-reply@medium-clone.local}")
    private String from;

    public void send(EmailNotificationEvent event) {
        String body = renderBody(event);
        if (!mailEnabled) {
            log.info("[EMAIL stub] to={} subject={} body={}", event.getTo(), event.getSubject(), body);
            return;
        }
        SimpleMailMessage msg = new SimpleMailMessage();
        msg.setFrom(from);
        msg.setTo(event.getTo());
        msg.setSubject(event.getSubject());
        msg.setText(body);
        mailSender.send(msg);
    }

    private String renderBody(EmailNotificationEvent event) {
        return switch (event.getTemplate()) {
            case "email-verification" -> """
                Hi %s,

                Verify your account by clicking:
                http://localhost:8080/api/auth/verify-email?token=%s

                — Medium Clone
                """.formatted(
                    event.getVariables().get("username"),
                    event.getVariables().get("verificationToken"));
            case "password-reset" -> """
                Hi %s,

                Reset your password with this token: %s

                — Medium Clone
                """.formatted(
                    event.getVariables().get("username"),
                    event.getVariables().get("resetToken"));
            case "weekly-digest" -> """
                Your weekly digest is ready. Check the trending feed for new stories.

                — Medium Clone
                """;
            default -> event.getVariables() == null ? "" : event.getVariables().toString();
        };
    }
}
