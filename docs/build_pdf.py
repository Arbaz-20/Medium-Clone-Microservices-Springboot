"""
Generate a comprehensive PDF documenting the Medium Clone Spring Boot Microservices project.
Output: docs/Medium-Clone-Backend-Documentation.pdf
"""
from pathlib import Path

from reportlab.lib import colors
from reportlab.lib.enums import TA_CENTER, TA_LEFT
from reportlab.lib.pagesizes import A4
from reportlab.lib.styles import ParagraphStyle, getSampleStyleSheet
from reportlab.lib.units import cm, mm
from reportlab.platypus import (
    BaseDocTemplate, Frame, PageTemplate, Paragraph, Preformatted, Spacer,
    PageBreak, Table, TableStyle, KeepTogether,
)

OUT = Path(__file__).resolve().parent / "Medium-Clone-Backend-Documentation.pdf"


# ---------- styles ----------
styles = getSampleStyleSheet()

TITLE = ParagraphStyle(
    "TitleBig", parent=styles["Title"], fontName="Helvetica-Bold",
    fontSize=28, leading=34, alignment=TA_CENTER, textColor=colors.HexColor("#1a1a1a"),
    spaceAfter=12,
)
SUBTITLE = ParagraphStyle(
    "Subtitle", parent=styles["Normal"], fontSize=14, leading=18,
    alignment=TA_CENTER, textColor=colors.HexColor("#555555"), spaceAfter=20,
)
H1 = ParagraphStyle(
    "H1", parent=styles["Heading1"], fontName="Helvetica-Bold",
    fontSize=20, leading=24, spaceBefore=18, spaceAfter=10,
    textColor=colors.HexColor("#0b3d91"),
)
H2 = ParagraphStyle(
    "H2", parent=styles["Heading2"], fontName="Helvetica-Bold",
    fontSize=15, leading=20, spaceBefore=14, spaceAfter=8,
    textColor=colors.HexColor("#0b3d91"),
)
H3 = ParagraphStyle(
    "H3", parent=styles["Heading3"], fontName="Helvetica-Bold",
    fontSize=12, leading=16, spaceBefore=10, spaceAfter=6,
    textColor=colors.HexColor("#222222"),
)
BODY = ParagraphStyle(
    "Body", parent=styles["Normal"], fontName="Helvetica",
    fontSize=10.5, leading=15, alignment=TA_LEFT, spaceAfter=6,
)
BULLET = ParagraphStyle(
    "Bullet", parent=BODY, leftIndent=14, bulletIndent=4, spaceAfter=3,
)
CODE = ParagraphStyle(
    "Code", parent=styles["Code"], fontName="Courier", fontSize=9, leading=12,
    backColor=colors.HexColor("#f4f4f4"), borderColor=colors.HexColor("#dddddd"),
    borderWidth=0.5, borderPadding=6, leftIndent=0, rightIndent=0, spaceBefore=4,
    spaceAfter=8,
)
NOTE = ParagraphStyle(
    "Note", parent=BODY, backColor=colors.HexColor("#fff7e0"),
    borderColor=colors.HexColor("#e0c060"), borderWidth=0.5, borderPadding=8,
    leftIndent=0, rightIndent=0, spaceAfter=10,
)
TOC_ENTRY = ParagraphStyle(
    "TOC", parent=BODY, fontSize=11, leading=18, leftIndent=10,
)


# ---------- page template with header/footer ----------
def on_page(canvas, doc):
    canvas.saveState()
    # footer
    canvas.setFont("Helvetica", 8)
    canvas.setFillColor(colors.HexColor("#888888"))
    canvas.drawString(2 * cm, 1.2 * cm, "Medium Clone — Spring Boot Microservices Backend")
    canvas.drawRightString(A4[0] - 2 * cm, 1.2 * cm, f"Page {doc.page}")
    # top rule
    canvas.setStrokeColor(colors.HexColor("#dddddd"))
    canvas.setLineWidth(0.5)
    canvas.line(2 * cm, A4[1] - 1.5 * cm, A4[0] - 2 * cm, A4[1] - 1.5 * cm)
    canvas.restoreState()


def make_doc(path):
    doc = BaseDocTemplate(
        str(path), pagesize=A4,
        leftMargin=2 * cm, rightMargin=2 * cm,
        topMargin=2 * cm, bottomMargin=2 * cm,
        title="Medium Clone Backend Documentation",
        author="Medium Clone Project",
    )
    frame = Frame(doc.leftMargin, doc.bottomMargin,
                  doc.width, doc.height, id="normal")
    doc.addPageTemplates([PageTemplate(id="main", frames=[frame], onPage=on_page)])
    return doc


def p(txt, style=BODY):
    return Paragraph(txt, style)


def code(txt):
    return Preformatted(txt, CODE)


def bullets(items):
    return [Paragraph(f"&bull; {item}", BULLET) for item in items]


def table(data, col_widths=None, header=True):
    t = Table(data, colWidths=col_widths, repeatRows=1 if header else 0)
    style = TableStyle([
        ("FONT", (0, 0), (-1, -1), "Helvetica", 9),
        ("VALIGN", (0, 0), (-1, -1), "TOP"),
        ("GRID", (0, 0), (-1, -1), 0.4, colors.HexColor("#cccccc")),
        ("LEFTPADDING", (0, 0), (-1, -1), 5),
        ("RIGHTPADDING", (0, 0), (-1, -1), 5),
        ("TOPPADDING", (0, 0), (-1, -1), 4),
        ("BOTTOMPADDING", (0, 0), (-1, -1), 4),
        ("ROWBACKGROUNDS", (0, 1), (-1, -1),
         [colors.white, colors.HexColor("#f7f9fc")]),
    ])
    if header:
        style.add("BACKGROUND", (0, 0), (-1, 0), colors.HexColor("#0b3d91"))
        style.add("TEXTCOLOR", (0, 0), (-1, 0), colors.white)
        style.add("FONT", (0, 0), (-1, 0), "Helvetica-Bold", 9)
    t.setStyle(style)
    return t


# ---------- build story ----------
story = []

# === Cover ===
story.append(Spacer(1, 4 * cm))
story.append(p("Medium Clone Backend", TITLE))
story.append(p("Spring Boot Microservices Implementation", SUBTITLE))
story.append(Spacer(1, 2 * cm))

cover_table = Table([
    ["Stack", "Java 17 · Spring Boot 3.2.5 · Spring Cloud 2023.0.1"],
    ["ORM", "Hibernate / Spring Data JPA"],
    ["Database", "PostgreSQL (one schema per microservice)"],
    ["Messaging", "RabbitMQ (topic exchange: medium.events)"],
    ["Discovery", "Eureka"],
    ["Gateway", "Spring Cloud Gateway (with JWT validation)"],
    ["Auth", "JWT (access + refresh), BCrypt"],
    ["Caching", "Redis"],
    ["Email", "Spring Mail + MailHog (for local dev)"],
    ["Containerization", "Docker Compose (8 services + 6 Postgres + Rabbit + Redis + MailHog)"],
    ["API docs", "springdoc-openapi (Swagger UI per service)"],
], colWidths=[4.5 * cm, 11 * cm])
cover_table.setStyle(TableStyle([
    ("FONT", (0, 0), (-1, -1), "Helvetica", 10),
    ("FONT", (0, 0), (0, -1), "Helvetica-Bold", 10),
    ("BACKGROUND", (0, 0), (0, -1), colors.HexColor("#0b3d91")),
    ("TEXTCOLOR", (0, 0), (0, -1), colors.white),
    ("VALIGN", (0, 0), (-1, -1), "MIDDLE"),
    ("LEFTPADDING", (0, 0), (-1, -1), 8),
    ("RIGHTPADDING", (0, 0), (-1, -1), 8),
    ("TOPPADDING", (0, 0), (-1, -1), 6),
    ("BOTTOMPADDING", (0, 0), (-1, -1), 6),
    ("GRID", (0, 0), (-1, -1), 0.4, colors.HexColor("#cccccc")),
]))
story.append(cover_table)
story.append(Spacer(1, 3 * cm))
story.append(p(
    "A complete backend implementation of the Medium Clone Development Plan. "
    "Where the original plan called for Node.js + Prisma + BullMQ, this project uses a "
    "Spring Boot microservices stack with Hibernate ORM and RabbitMQ for inter-service messaging.",
    BODY,
))
story.append(PageBreak())

# === TOC ===
story.append(p("Table of Contents", H1))
toc_entries = [
    "1. Project Overview",
    "2. Architecture",
    "3. Microservices Inventory",
    "4. Tech Stack Comparison",
    "5. Running the Stack",
    "6. Authentication Flow",
    "7. Event-Driven Communication (RabbitMQ)",
    "8. Database Schema",
    "9. Complete API Reference",
    "10. Postman Collection Usage",
    "11. Project Layout",
    "12. Configuration Reference",
    "13. Development Phases & Status",
    "14. Production Readiness Checklist",
    "15. Known Limitations",
    "16. Glossary",
]
for entry in toc_entries:
    story.append(p(entry, TOC_ENTRY))
story.append(PageBreak())


# === 1. Project Overview ===
story.append(p("1. Project Overview", H1))
story.append(p(
    "Medium Clone Backend is a multi-module Spring Boot microservices system that replicates the core "
    "functionality of Medium.com: user registration, article authoring with drafts and publishing, "
    "comments, claps, bookmarks, follows, personalized feeds, search, tag-based discovery, and admin "
    "moderation. It follows the original Medium Clone Development Plan section by section but swaps "
    "the implementation stack from Node.js + Prisma + BullMQ to Java + Spring Boot + Hibernate + RabbitMQ.",
    BODY,
))
story.append(p("Core features implemented:", H3))
story.extend(bullets([
    "User authentication (registration, login, refresh tokens, email verification, password reset)",
    "User profiles with bio, avatar, cover, location, website, and follower/following counters",
    "Article CRUD with drafts, publishing, and soft-delete",
    "Tags with usage counters and popularity ranking",
    "Threaded comments with replies",
    "Claps (capped at 50 per user per article, like Medium)",
    "Bookmarks per user",
    "Article view tracking",
    "Global feed (latest published articles)",
    "Trending feed (Hacker News-style decaying score, recomputed every 15 minutes)",
    "Following feed (personalized per user, backed by a denormalized cache in feed-service)",
    "Tag-based feed and discovery feed",
    "Full-text-ish search (LIKE-based; documented upgrade path to Elasticsearch)",
    "In-app notifications for follows, comments, and claps",
    "Email notifications (verification + password reset; weekly digest scheduled job)",
    "Admin moderation: remove articles, view reports, resolve reports",
    "Reports (spam, abuse) submitted by users",
]))
story.append(PageBreak())


# === 2. Architecture ===
story.append(p("2. Architecture", H1))
story.append(p(
    "The system uses an API-gateway-fronted microservices architecture with service discovery and "
    "asynchronous event-driven coupling. Each business service owns its own PostgreSQL database; "
    "no service queries another service's database directly. Cross-service state propagation happens "
    "exclusively through RabbitMQ events.",
    BODY,
))

story.append(p("High-level diagram", H3))
diagram = """\
                              +-------------------------+
                              |   Client (web / mobile) |
                              +-----------+-------------+
                                          |
                                          | HTTPS + JWT Bearer
                                          v
                              +-------------------------+
                              |       API Gateway       |  :8080
                              |  (Spring Cloud Gateway) |
                              |  - validates JWT        |
                              |  - injects identity     |
                              |    headers downstream   |
                              +-----------+-------------+
                                          |
              load-balanced via Eureka, routed by path
              -------------------------------------------------
              |       |        |        |        |        |
              v       v        v        v        v        v
          +------+ +------+ +-------+ +-------+ +-----+ +--------+
          | auth | | user | |article| |comment| |feed | |notif.  |
          | 8081 | | 8082 | | 8083  | | 8084  | |8085 | | 8086   |
          +--+---+ +--+---+ +---+---+ +---+---+ +--+--+ +---+----+
             |       |         |         |        |        |
             v       v         v         v        v        v
           PG-auth PG-user  PG-article PG-comment PG-feed PG-notif

                              +-------------------------+
                              |       RabbitMQ          |
                              |  Topic exchange:        |
                              |  medium.events          |
                              +-------------------------+

                              +-------------------------+
                              |     Eureka Discovery    |  :8761
                              +-------------------------+
"""
story.append(code(diagram))

story.append(p("Key design choices", H3))
story.extend(bullets([
    "<b>Database per service</b> &mdash; no cross-DB joins; each service is the single writer of its own data.",
    "<b>Identity at the edge</b> &mdash; only the gateway validates JWTs. Downstream services trust the "
    "<i>X-User-Id</i>, <i>X-Username</i>, and <i>X-User-Role</i> headers injected by the gateway. "
    "A shared <i>GatewayHeaderAuthFilter</i> in common-lib populates the Spring SecurityContext from these headers.",
    "<b>Async fan-out via topic exchange</b> &mdash; producers don't know consumers. Adding a new "
    "consumer (e.g. an analytics service) is a code-only change with no producer impact.",
    "<b>Denormalized read models</b> &mdash; feed-service maintains a local copy of article metadata "
    "(slug, title, excerpt, tags, score) fed by article.published events. This avoids cross-service "
    "calls on read paths.",
    "<b>Service discovery</b> &mdash; the gateway uses <i>lb://service-name</i> URIs that Eureka resolves "
    "to actual instances. Scaling a service to N instances requires no gateway config change.",
    "<b>Shared common-lib</b> &mdash; events, exceptions, JwtService, GatewayHeaderAuthFilter, RabbitConfig, "
    "and PageResponse live in a single Maven module imported by all services.",
]))
story.append(PageBreak())


# === 3. Microservices Inventory ===
story.append(p("3. Microservices Inventory", H1))
services_data = [
    ["#", "Service", "Port", "DB", "Responsibility"],
    ["1", "discovery-server", "8761", "—", "Eureka registry"],
    ["2", "api-gateway", "8080", "—", "Routing, JWT validation, header injection"],
    ["3", "auth-service", "8081", "medium_auth", "Register/login/refresh, password reset, email verification"],
    ["4", "user-service", "8082", "medium_user", "Profiles, follows, follower/following lists"],
    ["5", "article-service", "8083", "medium_article", "Articles, tags, claps, bookmarks, views, reports, admin"],
    ["6", "comment-service", "8084", "medium_comment", "Threaded comments"],
    ["7", "feed-service", "8085", "medium_feed", "Following / tag / discover feeds (denormalized cache)"],
    ["8", "notification-service", "8086", "medium_notification", "In-app notifications + email + weekly digest"],
]
story.append(table(services_data, col_widths=[0.8*cm, 3.6*cm, 1.4*cm, 3.4*cm, 7.5*cm]))

story.append(p("Service responsibilities in detail", H2))

story.append(p("auth-service", H3))
story.extend(bullets([
    "Owns the <i>users</i> and <i>refresh_tokens</i> tables.",
    "Hashes passwords with BCrypt (default strength 10).",
    "Issues JWT access tokens (1h) and refresh tokens (14d) signed with HS256.",
    "Refresh token rotation: each refresh revokes the old token and issues a new pair.",
    "Publishes <i>user.registered</i> with a one-time verification token.",
    "Publishes <i>notification.email</i> for verification and password-reset emails.",
]))

story.append(p("user-service", H3))
story.extend(bullets([
    "Owns the <i>profiles</i> and <i>follows</i> tables.",
    "Consumes <i>user.registered</i> to create a default profile row.",
    "Publishes <i>user.followed</i> when a follow relationship is created.",
    "Maintains denormalized follower/following counters on profiles.",
]))

story.append(p("article-service", H3))
story.extend(bullets([
    "Owns articles, tags, article_tags, claps, bookmarks, article_views, and reports tables.",
    "Generates unique slugs from titles (via Slugify), retries with a numeric suffix on collision.",
    "Soft-deletes via a <i>REMOVED</i> status; the row stays for audit/admin recovery.",
    "Records every read on a published article (anonymous or authenticated) into article_views.",
    "Runs a Spring <i>@Scheduled</i> job every 15 minutes that recomputes <i>trending_score</i> "
    "using a Hacker News-style decay: (claps + 2&middot;comments + 0.5&middot;views) / (hours+2)^1.5.",
    "Publishes article.published, article.updated, article.deleted, article.clapped.",
    "Consumes <i>comment.created</i> to bump the comment counter on the article.",
    "Hosts admin endpoints under <i>/api/admin/articles</i> and <i>/api/admin/reports</i> (ROLE_ADMIN required).",
]))

story.append(p("comment-service", H3))
story.extend(bullets([
    "Owns the <i>comments</i> table; supports threading via parent_id.",
    "Soft-deletes comments; the row remains but body returns as <i>[deleted]</i>.",
    "Publishes <i>comment.created</i> for the article-service (counter update) and "
    "notification-service (author notification).",
]))

story.append(p("feed-service", H3))
story.extend(bullets([
    "Owns its own denormalized cache: feed_articles, feed_article_tags, feed_follows.",
    "Consumes article.published / article.updated &rarr; upsert; article.deleted &rarr; soft-delete; "
    "article.clapped &rarr; bump local score.",
    "Consumes user.followed to maintain a local copy of the follow graph.",
    "Serves /api/feed/following, /api/feed/tag/{tag}, /api/feed/discover.",
]))

story.append(p("notification-service", H3))
story.extend(bullets([
    "Owns the <i>notifications</i> table.",
    "Consumes user.followed, comment.created, and article.clapped to insert notification rows "
    "(skipping self-follow / self-clap edge cases).",
    "Consumes <i>notification.email</i> and renders a body from a small template registry "
    "(email-verification, password-reset, weekly-digest).",
    "When mail.enabled=false (default), logs the rendered email instead of sending &mdash; useful for local dev.",
    "In Docker, mail.enabled=true and SMTP points at MailHog so emails are captured in its web UI at http://localhost:8025.",
    "Runs a weekly cron at 09:00 UTC every Monday (placeholder for digest emails).",
]))

story.append(p("common-lib", H3))
story.extend(bullets([
    "Not a runnable service &mdash; shared classes only.",
    "Event DTOs: UserRegisteredEvent, UserFollowedEvent, ArticlePublishedEvent, ArticleClappedEvent, "
    "CommentCreatedEvent, EmailNotificationEvent.",
    "RabbitTopics constants (routing keys + exchange name).",
    "RabbitConfig (TopicExchange + RabbitTemplate + Jackson2JsonMessageConverter).",
    "GlobalExceptionHandler &mdash; @RestControllerAdvice for ApiException + validation errors.",
    "JwtService and JwtProperties (used by auth-service; gateway has its own thin variant).",
    "GatewayHeaderAuthFilter &mdash; servlet filter that reads X-User-Id/Username/Role and "
    "populates Spring SecurityContext.",
    "PageResponse&lt;T&gt; &mdash; consistent paginated wrapper around Spring Data Page.",
]))
story.append(PageBreak())


# === 4. Tech Stack Comparison ===
story.append(p("4. Tech Stack Comparison", H1))
story.append(p(
    "The original PDF plan recommended a Node.js-based stack. This project translates each piece to "
    "the equivalent in the Spring Boot ecosystem.",
    BODY,
))
stack_data = [
    ["Concern", "Plan (Node.js stack)", "This project (Spring Boot stack)"],
    ["Language", "JavaScript / TypeScript", "Java 17"],
    ["Framework", "Express.js or NestJS", "Spring Boot 3.2.5"],
    ["ORM", "Prisma", "Hibernate / Spring Data JPA"],
    ["Database", "PostgreSQL", "PostgreSQL (one per service)"],
    ["Authentication", "JWT (jsonwebtoken)", "JWT (JJWT 0.12) + Spring Security"],
    ["Password hashing", "bcrypt", "BCryptPasswordEncoder"],
    ["Background jobs", "BullMQ + Redis", "Spring AMQP + RabbitMQ (+ @Scheduled)"],
    ["Caching", "Redis (cache-aside)", "Spring Data Redis (configured, ready to use)"],
    ["File storage", "AWS S3 / Cloudinary", "Cover image URL stored as string (TODO: S3 integration)"],
    ["Validation", "class-validator", "Jakarta Bean Validation (Hibernate Validator)"],
    ["Security headers", "Helmet", "Spring Security defaults + gateway configurable"],
    ["Reverse proxy", "Nginx", "Spring Cloud Gateway"],
    ["API docs", "Swagger via swagger-jsdoc", "springdoc-openapi (Swagger UI per service)"],
    ["Container", "Docker", "Docker + Docker Compose"],
    ["Service discovery", "(not in plan)", "Spring Cloud Netflix Eureka"],
    ["Inter-service IPC", "(not in plan)", "RabbitMQ topic exchange"],
]
story.append(table(stack_data, col_widths=[3.7*cm, 5.5*cm, 7.5*cm]))
story.append(PageBreak())


# === 5. Running the Stack ===
story.append(p("5. Running the Stack", H1))

story.append(p("5.1 Option A &mdash; Docker Compose (recommended)", H2))
story.append(p(
    "The fastest way to get the whole stack running. Requires Docker Desktop. From the project root:",
    BODY,
))
story.append(code("""copy .env.example .env
# edit .env and set a JWT_SECRET of at least 32 random characters
docker compose up --build"""))
story.append(p("This brings up, in order:", BODY))
story.extend(bullets([
    "6 PostgreSQL containers (db-auth, db-user, db-article, db-comment, db-feed, db-notification) "
    "exposed on host ports 5433–5438",
    "RabbitMQ (ports 5672 for AMQP, 15672 for the management UI)",
    "Redis (port 6379)",
    "MailHog (1025 SMTP, 8025 web UI)",
    "Eureka discovery (port 8761)",
    "API gateway (port 8080) and all 6 business services",
]))
story.append(p("Useful URLs once the stack is up:", H3))
urls_data = [
    ["URL", "What it is"],
    ["http://localhost:8080", "API Gateway &mdash; point Postman here"],
    ["http://localhost:8761", "Eureka dashboard (verify all services registered)"],
    ["http://localhost:15672", "RabbitMQ management (guest / guest)"],
    ["http://localhost:8025", "MailHog inbox (verification + password-reset emails)"],
    ["http://localhost:8081/swagger-ui.html", "auth-service Swagger UI (similar pattern per service port)"],
]
story.append(table(urls_data, col_widths=[6.5*cm, 9.5*cm]))

story.append(p("5.2 Option B &mdash; Local Maven", H2))
story.append(p(
    "Requires Java 17, Maven 3.9+, a local Postgres (or the 6 schemas), a local RabbitMQ, and "
    "optionally Redis. A Maven wrapper (mvnw / mvnw.cmd) is included so you don't have to install Maven globally.",
    BODY,
))
story.append(code(""".\\mvnw.cmd -DskipTests package

REM in separate terminals, in this order:
.\\mvnw.cmd -pl discovery-server spring-boot:run
.\\mvnw.cmd -pl api-gateway spring-boot:run
.\\mvnw.cmd -pl auth-service spring-boot:run
.\\mvnw.cmd -pl user-service spring-boot:run
.\\mvnw.cmd -pl article-service spring-boot:run
.\\mvnw.cmd -pl comment-service spring-boot:run
.\\mvnw.cmd -pl feed-service spring-boot:run
.\\mvnw.cmd -pl notification-service spring-boot:run"""))

story.append(p("Each service reads DB_URL, RABBITMQ_HOST, EUREKA_URL, JWT_SECRET from environment "
               "variables &mdash; see Section 12 for the full list of overrides.", BODY))
story.append(PageBreak())


# === 6. Authentication Flow ===
story.append(p("6. Authentication Flow", H1))

story.append(p("6.1 Registration", H2))
story.append(p("When a new user posts to <i>/api/auth/register</i>:", BODY))
story.extend(bullets([
    "auth-service validates the request (email + username uniqueness, password length).",
    "Hashes the password with BCrypt and saves a row in the users table.",
    "Generates a 32-character verification token and stores it on the user row.",
    "Publishes user.registered on the medium.events exchange &rarr; user-service creates a Profile row.",
    "Publishes notification.email (template=email-verification) &rarr; notification-service sends the email.",
    "Issues an access token + refresh token and returns them to the caller in one shot.",
]))

story.append(p("6.2 Login + refresh", H2))
story.extend(bullets([
    "<i>POST /api/auth/login</i> with emailOrUsername + password. Returns access + refresh tokens.",
    "<i>POST /api/auth/refresh</i> with the refresh token in the body. The old refresh token is revoked, "
    "a new pair is issued. This is single-use rotation.",
    "<i>POST /api/auth/logout</i> revokes all active refresh tokens for the user.",
]))

story.append(p("6.3 Gateway JWT validation", H2))
story.append(p(
    "Every request to the gateway goes through <i>JwtAuthGatewayFilter</i>. Public paths "
    "(<i>/api/auth/**</i>, GET on articles/users/tags/search) are forwarded as-is. All other paths require a "
    "Bearer token, which the gateway parses and validates with the shared HS256 secret. If valid, the filter "
    "rewrites the request to add three headers:",
    BODY,
))
story.extend(bullets([
    "X-User-Id &mdash; the UUID of the user (JWT subject)",
    "X-Username &mdash; the username claim",
    "X-User-Role &mdash; USER or ADMIN",
]))
story.append(p(
    "Downstream services pick these up via <i>GatewayHeaderAuthFilter</i> (in common-lib) and populate "
    "Spring SecurityContextHolder with an AuthenticatedUser principal. From that point on, services can "
    "call <i>SecurityUtils.requireUser()</i> or use @PreAuthorize / hasRole(\"ADMIN\") naturally.",
    BODY,
))

story.append(p("6.4 Token configuration", H2))
token_data = [
    ["Property", "Default", "Notes"],
    ["security.jwt.secret", "(dev default)", "Must be ≥ 32 chars (HS256 minimum)"],
    ["security.jwt.access-token-seconds", "3600", "1 hour"],
    ["security.jwt.refresh-token-seconds", "1209600", "14 days"],
    ["security.jwt.issuer", "medium-clone", "iss claim"],
]
story.append(table(token_data, col_widths=[6.5*cm, 4*cm, 5*cm]))

story.append(p(
    "<b>Important:</b> the dev default secret is shared across this README and is not secret. "
    "Always override JWT_SECRET in any deployment.",
    NOTE,
))
story.append(PageBreak())


# === 7. Event-Driven Communication ===
story.append(p("7. Event-Driven Communication (RabbitMQ)", H1))
story.append(p(
    "All services bind their queues to a single topic exchange named <i>medium.events</i>. Messages are "
    "JSON-encoded (Jackson2JsonMessageConverter) so they're inspectable in the RabbitMQ management UI.",
    BODY,
))

events_data = [
    ["Routing key", "Producer", "Consumers", "Effect on consumer"],
    ["user.registered", "auth", "user", "Create Profile row"],
    ["user.followed", "user", "feed, notification", "Cache follow / create notification"],
    ["article.published", "article", "feed", "Insert into feed_articles"],
    ["article.updated", "article", "feed", "Refresh feed_articles row"],
    ["article.deleted", "article", "feed", "Soft-delete feed_articles row"],
    ["article.clapped", "article", "feed, notification", "Bump score / notify author"],
    ["comment.created", "comment", "article, notification", "Increment commentCount / notify author"],
    ["notification.email", "auth", "notification", "Render template + send via SMTP"],
]
story.append(table(events_data, col_widths=[4*cm, 2.4*cm, 4.2*cm, 5*cm]))

story.append(p("Queue naming convention", H3))
story.append(p(
    "Each consumer creates its own durable queue named <i>{service}.{routing-key}</i>, e.g. "
    "<i>feed-service.article-published</i>, <i>notification-service.comment-created</i>. This lets multiple "
    "services consume the same event independently and means rebooting one consumer doesn't drop messages "
    "destined for another.",
    BODY,
))

story.append(p("Failure semantics (current)", H3))
story.extend(bullets([
    "RabbitMQ defaults: messages are auto-acked after the @RabbitListener returns successfully.",
    "If a listener throws, the message is requeued. This means a poison message can loop &mdash; "
    "production should add a dead-letter queue (see Section 14).",
    "Idempotency: most consumers check existence before insert (<i>existsBy...</i> / <i>findById</i>) "
    "so replays are safe.",
]))
story.append(PageBreak())


# === 8. Database Schema ===
story.append(p("8. Database Schema", H1))
story.append(p(
    "All tables from the original PDF plan are present, distributed across the 6 per-service databases. "
    "Hibernate creates and migrates schemas automatically via <i>ddl-auto=update</i> &mdash; for production "
    "switch to Flyway (covered in Section 14).",
    BODY,
))

schema_data = [
    ["Original table", "Lives in DB", "Owning service", "Notes"],
    ["users", "medium_auth", "auth-service", "email/username/passwordHash/role/status/verificationToken"],
    ["refresh_tokens", "medium_auth", "auth-service", "Rotated on refresh, revocable per-user"],
    ["profiles", "medium_user", "user-service", "displayName, bio, avatarUrl, coverUrl, location, websiteUrl, follower/followingCount"],
    ["follows", "medium_user", "user-service", "(follower_id, followee_id) unique constraint"],
    ["articles", "medium_article", "article-service", "slug, title, excerpt, content, status, clap/view/commentCount, trendingScore"],
    ["tags", "medium_article", "article-service", "slug, name, useCount"],
    ["article_tags", "medium_article", "article-service", "Many-to-many join table"],
    ["claps", "medium_article", "article-service", "Unique (user, article), count ≤ 50"],
    ["bookmarks", "medium_article", "article-service", "Unique (user, article)"],
    ["article_views", "medium_article", "article-service", "Append-only; userId nullable for anonymous"],
    ["reports", "medium_article", "article-service", "reason, details, status, resolvedBy, resolvedAt"],
    ["comments", "medium_comment", "comment-service", "Threading via parentId; soft delete"],
    ["feed_articles", "medium_feed", "feed-service", "Denormalized cache; fed by article.* events"],
    ["feed_article_tags", "medium_feed", "feed-service", "ElementCollection of tag slugs"],
    ["feed_follows", "medium_feed", "feed-service", "Local copy of follow graph (from user.followed)"],
    ["notifications", "medium_notification", "notification-service", "type, actorId, targetId, message, link, isRead"],
]
story.append(table(schema_data, col_widths=[3.4*cm, 3*cm, 3.2*cm, 6*cm]))

story.append(p("Indexes", H3))
story.extend(bullets([
    "users: unique on email, unique on username",
    "articles: unique on slug, index on author_id, index on status, index on trending_score",
    "comments: index on article_id, parent_id, author_id",
    "claps: unique on (user_id, article_id)",
    "bookmarks: unique on (user_id, article_id)",
    "follows: unique on (follower_id, followee_id) + index on each side",
    "notifications: index on user_id, index on is_read",
    "feed_articles: index on author_id, index on published_at",
]))
story.append(PageBreak())


# === 9. API Reference ===
story.append(p("9. Complete API Reference", H1))
story.append(p("All requests go through the gateway at http://localhost:8080.", BODY))

def api_section(title, rows):
    story.append(p(title, H3))
    data = [["Method", "Path", "Auth", "Description"]] + rows
    story.append(table(data, col_widths=[1.8*cm, 5.6*cm, 1.4*cm, 7.2*cm]))

api_section("Auth (/api/auth/**)", [
    ["POST", "/api/auth/register", "public", "Create account; returns access + refresh tokens"],
    ["POST", "/api/auth/login", "public", "Email/username + password &rarr; tokens"],
    ["POST", "/api/auth/refresh", "public", "Body: refreshToken &rarr; new token pair"],
    ["POST", "/api/auth/logout", "user", "Revoke all refresh tokens for the user"],
    ["GET", "/api/auth/me", "user", "Current user identity from JWT"],
    ["GET", "/api/auth/verify-email", "public", "Query: token. Marks emailVerified=true"],
    ["POST", "/api/auth/forgot-password", "public", "Body: email. Issues reset token"],
    ["POST", "/api/auth/reset-password", "public", "Body: token + newPassword"],
])

api_section("Users (/api/users/**)", [
    ["GET", "/api/users/{username}", "public", "Public profile by username"],
    ["GET", "/api/users/{username}/profile", "public", "Same; alternate path"],
    ["PUT", "/api/users/me", "user", "Update own profile (display name, bio, avatar, etc.)"],
    ["POST", "/api/users/{username}/follow", "user", "Follow another user"],
    ["DELETE", "/api/users/{username}/follow", "user", "Unfollow"],
    ["GET", "/api/users/{username}/followers", "public", "Paginated"],
    ["GET", "/api/users/{username}/following", "public", "Paginated"],
    ["GET", "/api/users/me/following/ids", "user", "List of followee UUIDs (used by clients)"],
])

api_section("Articles (/api/articles/**)", [
    ["POST", "/api/articles", "user", "Create draft"],
    ["PUT", "/api/articles/{slug}", "owner", "Update; only author or admin"],
    ["POST", "/api/articles/{slug}/publish", "owner", "DRAFT &rarr; PUBLISHED"],
    ["DELETE", "/api/articles/{slug}", "owner", "Soft-delete"],
    ["GET", "/api/articles/{slug}", "public", "Single article (drafts visible only to author/admin)"],
    ["GET", "/api/articles", "public", "List, optional ?tag="],
    ["GET", "/api/articles/feed/global", "public", "Latest published"],
    ["GET", "/api/articles/feed/trending", "public", "Sorted by trendingScore"],
    ["POST", "/api/articles/feed/following", "user", "Body: { authorIds: [...] }"],
    ["GET", "/api/articles/search?q=", "public", "LIKE-based search on title/excerpt"],
    ["GET", "/api/articles/me", "user", "My articles, optional ?status=DRAFT|PUBLISHED"],
    ["POST", "/api/articles/{slug}/clap", "user", "Body: { count: 1..50 }"],
    ["POST", "/api/articles/{slug}/bookmark", "user", "Bookmark"],
    ["DELETE", "/api/articles/{slug}/bookmark", "user", "Unbookmark"],
    ["GET", "/api/articles/me/bookmarks", "user", "My bookmarked articles"],
    ["POST", "/api/articles/{slug}/report", "user", "Body: { reason, details }"],
])

api_section("Tags (/api/tags)", [
    ["GET", "/api/tags", "public", "Popular tags, sorted by useCount desc"],
])

api_section("Comments (/api/comments/**)", [
    ["POST", "/api/comments", "user", "Create (top-level if parentId null, otherwise reply)"],
    ["GET", "/api/comments/article/{articleId}", "public", "Top-level comments"],
    ["GET", "/api/comments/{commentId}/replies", "public", "Replies under a comment"],
    ["DELETE", "/api/comments/{commentId}", "owner", "Soft-delete (only author/admin)"],
])

api_section("Feed (/api/feed/**)", [
    ["GET", "/api/feed/following", "user", "Personalized feed (uses local follow graph)"],
    ["GET", "/api/feed/tag/{tag}", "public", "Latest published with tag"],
    ["GET", "/api/feed/discover", "public", "?tags=java&tags=spring-boot; scored discovery"],
])

api_section("Notifications (/api/notifications/**)", [
    ["GET", "/api/notifications", "user", "List my notifications"],
    ["GET", "/api/notifications/unread-count", "user", "Count of unread"],
    ["POST", "/api/notifications/mark-all-read", "user", "Mark all as read"],
])

api_section("Admin (/api/admin/**) &mdash; ROLE_ADMIN", [
    ["GET", "/api/admin/articles", "admin", "List all (including drafts/removed)"],
    ["DELETE", "/api/admin/articles/{slug}", "admin", "Moderate-remove"],
    ["GET", "/api/admin/reports?status=OPEN", "admin", "List reports"],
    ["PUT", "/api/admin/reports/{id}/resolve", "admin", "Body: { status: RESOLVED|DISMISSED }"],
])

story.append(p(
    "To promote a user to admin, register normally and then update the auth DB:",
    BODY,
))
story.append(code("UPDATE users SET role = 'ADMIN' WHERE email = 'you@example.com';"))
story.append(PageBreak())


# === 10. Postman Collection Usage ===
story.append(p("10. Postman Collection Usage", H1))
story.append(p(
    "The <i>postman/</i> folder contains an importable collection plus a matching environment.",
    BODY,
))
story.append(p("Files:", H3))
story.extend(bullets([
    "<b>Medium-Clone.postman_collection.json</b> &mdash; ~50 requests organized into folders: Auth, "
    "Users, Articles, Tags, Comments, Feed, Notifications, Admin.",
    "<b>Medium-Clone.postman_environment.json</b> &mdash; environment with baseUrl, accessToken, "
    "refreshToken, username, articleSlug, articleId, commentId, reportId.",
]))
story.append(p("Import + first run", H3))
story.extend(bullets([
    "Open Postman &rarr; Import &rarr; drag both JSON files in.",
    "Select the <b>Medium Clone - Local</b> environment in the top-right dropdown.",
    "Confirm baseUrl is http://localhost:8080.",
    "Run <b>Auth &rarr; Register</b>. A Postman test script auto-captures accessToken, refreshToken, "
    "and username into the environment.",
    "All other requests use Bearer auth via {{accessToken}} automatically.",
    "Run <b>Articles &rarr; Create draft</b> &mdash; it captures articleSlug + articleId.",
    "Run <b>Comments &rarr; Create comment</b> &mdash; it captures commentId for the reply/delete requests.",
]))
story.append(p("Token rotation", H3))
story.append(p(
    "When the access token expires (1h), call <b>Auth &rarr; Refresh token</b>. Its test script "
    "rewrites both tokens in the environment so you don't have to copy/paste anything.",
    BODY,
))
story.append(PageBreak())


# === 11. Project Layout ===
story.append(p("11. Project Layout", H1))
story.append(code("""medium-clone-backend-springboot/
+-- pom.xml                                Maven multi-module parent
+-- docker-compose.yml                     Full stack
+-- Dockerfile                             Multi-stage build, parameterized by MODULE
+-- mvnw / mvnw.cmd / .mvn/wrapper/        Maven wrapper
+-- .env.example
+-- README.md
+-- docs/
|   +-- build_pdf.py
|   +-- Medium-Clone-Backend-Documentation.pdf      (this file)
+-- postman/
|   +-- Medium-Clone.postman_collection.json
|   +-- Medium-Clone.postman_environment.json
+-- common-lib/                            Shared events, exceptions, JWT, filters, PageResponse
+-- discovery-server/                      Eureka
+-- api-gateway/                           Spring Cloud Gateway + JWT filter
+-- auth-service/
+-- user-service/
+-- article-service/
+-- comment-service/
+-- feed-service/
+-- notification-service/"""))

story.append(p("Per-service internal layout", H3))
story.append(code("""service/
+-- pom.xml
+-- src/main/
    +-- java/io/smartmarine/medium/<svc>/
    |   +-- <Service>Application.java       @SpringBootApplication + @EnableDiscoveryClient
    |   +-- config/SecurityConfig.java      Wiring of GatewayHeaderAuthFilter
    |   +-- domain/                         JPA entities (@Entity)
    |   +-- repository/                     Spring Data JPA repositories
    |   +-- service/                        Business logic (@Service, @Transactional)
    |   +-- controller/                     REST endpoints (@RestController)
    |   +-- dto/                            Request/response records
    |   +-- messaging/                      RabbitMQ publishers (RabbitTemplate)
    |                                         and listeners (@RabbitListener)
    +-- resources/application.yml"""))
story.append(PageBreak())


# === 12. Configuration Reference ===
story.append(p("12. Configuration Reference", H1))
story.append(p("Every business service honors the same set of environment variables.", BODY))
config_data = [
    ["Variable", "Default", "Used by"],
    ["DB_URL", "jdbc:postgresql://localhost:5432/medium_{svc}", "All business services"],
    ["DB_USERNAME", "medium", "All business services"],
    ["DB_PASSWORD", "medium", "All business services"],
    ["RABBITMQ_HOST", "localhost", "All except discovery"],
    ["RABBITMQ_PORT", "5672", "All except discovery"],
    ["RABBITMQ_USERNAME", "guest", "All except discovery"],
    ["RABBITMQ_PASSWORD", "guest", "All except discovery"],
    ["EUREKA_URL", "http://localhost:8761/eureka/", "All except discovery"],
    ["JWT_SECRET", "(dev default; ≥ 32 chars)", "api-gateway, auth-service"],
    ["REDIS_HOST", "localhost", "article-service"],
    ["REDIS_PORT", "6379", "article-service"],
    ["MAIL_ENABLED", "false", "notification-service (true = send via SMTP)"],
    ["MAIL_HOST", "localhost", "notification-service"],
    ["MAIL_PORT", "1025", "notification-service (MailHog default)"],
    ["MAIL_FROM", "no-reply@medium-clone.local", "notification-service"],
    ["SERVER_PORT", "(per-service default)", "Override the listening port"],
]
story.append(table(config_data, col_widths=[4.2*cm, 6.3*cm, 5.5*cm]))

story.append(p("Spring profiles", H3))
story.append(p(
    "No profiles are currently used &mdash; the application.yml files use ${VAR:default} expansion so the same "
    "binary runs both locally and in Docker. If you need profile-specific behavior, add e.g. application-prod.yml.",
    BODY,
))
story.append(PageBreak())


# === 13. Development Phases & Status ===
story.append(p("13. Development Phases & Status", H1))
story.append(p("Mapping to the original PDF Section 9:", BODY))
phases_data = [
    ["Phase", "Status", "Items covered"],
    ["Phase 1: MVP", "Done", "Auth, profiles, articles CRUD, drafts, publishing"],
    ["Phase 2: Social", "Done", "Follows, comments (threaded), claps, bookmarks, in-app notifications"],
    ["Phase 3: Discovery", "Done", "Tags, trending algorithm (15-min scheduler), search, following feed, tag feed, discover feed"],
    ["Phase 4: Production optimization", "Partial", "Docker + OpenAPI + modular structure done; CI/CD, observability, Flyway, Elasticsearch search TODO"],
]
story.append(table(phases_data, col_widths=[3.5*cm, 1.8*cm, 10.5*cm]))

story.append(p("MVP timeline mapping (Section 11)", H3))
mvp_data = [
    ["PDF week", "What it covers", "Service(s)"],
    ["Week 1", "Auth and users", "auth-service + user-service"],
    ["Week 2", "Articles and drafts", "article-service (CRUD + status flow)"],
    ["Week 3", "Feeds and engagement", "article-service (claps/bookmarks) + comment-service + feed-service + notification-service"],
    ["Week 4", "Search and deployment", "article-service (search + admin), Docker Compose, README, this PDF"],
]
story.append(table(mvp_data, col_widths=[2*cm, 5*cm, 9*cm]))
story.append(PageBreak())


# === 14. Production Readiness Checklist ===
story.append(p("14. Production Readiness Checklist", H1))
story.append(p("Mapping to PDF Section 10:", BODY))

prod_data = [
    ["Item", "Status"],
    ["Dockerize backend", "Done &mdash; parameterized multi-stage Dockerfile for every module"],
    ["Configure PostgreSQL", "Done &mdash; one DB per service in docker-compose"],
    ["Configure Redis", "Done &mdash; article-service has spring-data-redis on classpath"],
    ["CI/CD setup", "TODO &mdash; add a GitHub Actions workflow that runs mvn verify and builds images"],
    ["Logging and monitoring", "TODO &mdash; wire Logback JSON encoder; expose /actuator/prometheus; add Grafana"],
    ["Database backups", "TODO &mdash; schedule pg_dump per service DB, or use cloud snapshots"],
    ["Swagger documentation", "Done &mdash; springdoc-openapi on every service"],
]
story.append(table(prod_data, col_widths=[5*cm, 11*cm]))

story.append(p("Additional production tasks", H3))
story.extend(bullets([
    "Replace <i>ddl-auto=update</i> with <b>Flyway</b> migrations checked into VCS.",
    "Move secrets (JWT_SECRET, DB passwords) into Vault / AWS SSM / GCP Secret Manager.",
    "Add <b>rate limiting</b> at the gateway (Spring Cloud Gateway RequestRateLimiter + Redis).",
    "Add <b>dead-letter queues</b> to every consumer so poison messages don't loop.",
    "Add <b>Resilience4j</b> circuit breakers if you introduce any cross-service synchronous calls.",
    "Turn on <b>HTTPS</b> at the gateway, with HSTS and secure cookies if you adopt cookie-based refresh tokens.",
    "Replace LIKE-based search in article-service with <b>Elasticsearch</b> or <b>OpenSearch</b>.",
    "Add <b>S3 / Cloudinary</b> integration for image uploads (cover images currently take an external URL).",
    "Configure <b>actuator endpoints</b> with role-based access for /env, /heapdump, /threaddump.",
    "Add <b>distributed tracing</b> (Spring Cloud Sleuth + Zipkin or OpenTelemetry).",
]))
story.append(PageBreak())


# === 15. Known Limitations ===
story.append(p("15. Known Limitations", H1))
story.append(p("Honest list of things that are intentionally simplified or not yet built:", BODY))
story.extend(bullets([
    "<b>Search</b> is SQL LIKE on title/excerpt &mdash; not actual full-text. Documented upgrade to Elasticsearch.",
    "<b>Image uploads</b> are not implemented; clients send a coverImageUrl string. S3 integration is a TODO.",
    "<b>Email</b> is templated inline in EmailService rather than via Thymeleaf or a templating library. Easy to upgrade.",
    "<b>Weekly digest</b> has the cron wired but no per-user content computation &mdash; it just logs a tick.",
    "<b>Rate limiting</b> at the gateway is not configured. Recommended: add Redis-backed RequestRateLimiter.",
    "<b>Schema migrations</b> use Hibernate ddl-auto=update. Fine for dev; replace with Flyway before prod.",
    "<b>No automated tests</b> ship with the scaffold beyond the Spring Boot test starter dependency. "
    "Recommended next step: add Testcontainers-based integration tests per service.",
    "<b>Hibernate «HHH000104» warning</b> for EAGER ManyToMany on Article.tags + pagination is benign but noisy. "
    "Resolve by switching to an entity graph or LAZY + initialization.",
    "<b>Followers/following</b> endpoints can return null entries in extremely rare race conditions "
    "(profile lookup miss during pagination).",
    "<b>CreateCommentRequest.articleId</b> is annotated @NotBlank where it should be @NotNull "
    "(UUID is not a String). Cosmetic &mdash; validation just won't fire for that field.",
]))
story.append(PageBreak())


# === 16. Glossary ===
story.append(p("16. Glossary", H1))
gloss_data = [
    ["Term", "Meaning"],
    ["API Gateway", "Single ingress point that validates JWT and routes to backend services via Eureka lookup."],
    ["Eureka", "Service registry. Services register on startup; the gateway uses it for client-side load balancing."],
    ["Topic exchange", "RabbitMQ exchange type that routes by routing-key pattern. Used here as <i>medium.events</i>."],
    ["Routing key", "The dot-separated key (e.g. article.published) used to match published messages to queue bindings."],
    ["Denormalized cache", "feed-service's local copy of article + follow data, kept in sync via events. Avoids cross-service calls on read paths."],
    ["Access token", "Short-lived JWT (1h) presented as Bearer Authorization header."],
    ["Refresh token", "Long-lived JWT (14d), single-use, stored server-side and revocable. Exchanged for a new pair."],
    ["GatewayHeaderAuthFilter", "Servlet filter (in common-lib) that reads identity headers injected by the gateway and populates Spring SecurityContext."],
    ["Soft delete", "Status flag flip (e.g. REMOVED) instead of DELETE FROM. Row stays for audit/admin recovery."],
    ["Trending score", "Hacker News-style decay formula: (claps + 2*comments + 0.5*views) / (hours+2)^1.5. Recomputed every 15 minutes."],
    ["MailHog", "Local SMTP test server with a web UI. Used in Docker so verification/reset emails are visible without a real mail provider."],
]
story.append(table(gloss_data, col_widths=[4*cm, 12*cm]))

story.append(Spacer(1, 1.5*cm))
story.append(p(
    "&mdash; End of documentation &mdash;",
    ParagraphStyle("EndMark", parent=BODY, alignment=TA_CENTER,
                   textColor=colors.HexColor("#888888"), spaceBefore=20),
))


# ---------- write ----------
def main():
    OUT.parent.mkdir(parents=True, exist_ok=True)
    doc = make_doc(OUT)
    doc.build(story)
    print(f"PDF written to: {OUT}")


if __name__ == "__main__":
    main()
