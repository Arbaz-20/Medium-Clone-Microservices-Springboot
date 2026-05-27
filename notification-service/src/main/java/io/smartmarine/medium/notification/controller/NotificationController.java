package io.smartmarine.medium.notification.controller;

import io.smartmarine.medium.common.dto.PageQuery;
import io.smartmarine.medium.common.dto.PageResponse;
import io.smartmarine.medium.common.security.SecurityUtils;
import io.smartmarine.medium.notification.domain.Notification;
import io.smartmarine.medium.notification.dto.NotificationFilter;
import io.smartmarine.medium.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    public static final Set<String> SORT_FIELDS = Set.of("createdAt", "type");

    private final NotificationRepository notifications;

    @GetMapping
    public ResponseEntity<PageResponse<Notification>> list(
        @ModelAttribute NotificationFilter filter,
        @ModelAttribute PageQuery pageQuery
    ) {
        Pageable pageable = pageQuery.toPageableStrict(SORT_FIELDS, "createdAt");
        var userId = SecurityUtils.requireUser().userId();
        return ResponseEntity.ok(PageResponse.of(
            notifications.findFiltered(userId, filter.getType(), filter.getIsRead(),
                filter.getActorId(), filter.getDateFrom(), filter.getDateTo(), pageable),
            n -> n));
    }

    @GetMapping("/unread-count")
    public ResponseEntity<Map<String, Long>> unreadCount() {
        long count = notifications.countByUserIdAndReadFalse(SecurityUtils.requireUser().userId());
        return ResponseEntity.ok(Map.of("count", count));
    }

    @Transactional
    @PostMapping("/mark-all-read")
    public ResponseEntity<Map<String, Integer>> markAllRead() {
        int updated = notifications.markAllRead(SecurityUtils.requireUser().userId());
        return ResponseEntity.ok(Map.of("updated", updated));
    }
}
