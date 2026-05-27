package io.smartmarine.medium.notification.dto;

import io.smartmarine.medium.notification.domain.Notification;

import java.time.Instant;
import java.util.UUID;

public class NotificationFilter {
    private Notification.Type type;
    private Boolean isRead;
    private UUID actorId;
    private Instant dateFrom;
    private Instant dateTo;

    public Notification.Type getType() { return type; }
    public void setType(Notification.Type type) { this.type = type; }
    public Boolean getIsRead() { return isRead; }
    public void setIsRead(Boolean isRead) { this.isRead = isRead; }
    public UUID getActorId() { return actorId; }
    public void setActorId(UUID actorId) { this.actorId = actorId; }
    public Instant getDateFrom() { return dateFrom; }
    public void setDateFrom(Instant dateFrom) { this.dateFrom = dateFrom; }
    public Instant getDateTo() { return dateTo; }
    public void setDateTo(Instant dateTo) { this.dateTo = dateTo; }
}
