package io.smartmarine.medium.common.events;

public final class RabbitTopics {
    private RabbitTopics() {}

    public static final String EXCHANGE = "medium.events";

    public static final String USER_REGISTERED = "user.registered";
    public static final String USER_VERIFIED = "user.verified";
    public static final String USER_FOLLOWED = "user.followed";

    public static final String ARTICLE_PUBLISHED = "article.published";
    public static final String ARTICLE_UPDATED = "article.updated";
    public static final String ARTICLE_DELETED = "article.deleted";
    public static final String ARTICLE_CLAPPED = "article.clapped";
    public static final String ARTICLE_VIEWED = "article.viewed";

    public static final String COMMENT_CREATED = "comment.created";

    public static final String NOTIFICATION_EMAIL = "notification.email";
}
