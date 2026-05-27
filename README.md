# Medium Clone — Spring Boot Microservices Backend

A full backend implementation of the Medium Clone plan, built as a **Spring Boot microservices** system. Where the original plan called for Node.js + Prisma + BullMQ, this implementation uses **Java 17, Spring Boot 3.2, Hibernate (JPA), Spring Cloud, and RabbitMQ** instead.

---

## Table of contents

1. [Architecture](#architecture)
2. [Services](#services)
3. [Tech stack](#tech-stack)
4. [Running the stack](#running-the-stack)
5. [Postman](#postman)
6. [Authentication flow](#authentication-flow)
7. [Event-driven flows (RabbitMQ)](#event-driven-flows-rabbitmq)
8. [Database schema](#database-schema)
9. [API reference](#api-reference)
10. [Project layout](#project-layout)
11. [Configuration](#configuration)
12. [Production checklist](#production-checklist)

---

## Architecture

```
                              ┌─────────────────────────┐
                              │   Client (web / mobile) │
                              └────────────┬────────────┘
                                           │ HTTPS, JWT in Authorization header
                                ┌──────────▼──────────┐
                                │   API Gateway       │ :8080
                                │ (Spring Cloud GW)   │
                                │ • validates JWT     │
                                │ • injects X-User-*  │
                                └──────────┬──────────┘
                                           │ load-balanced via Eureka
       ┌──────────────┬──────────────┬─────┴────────┬──────────────┬──────────────┐
       ▼              ▼              ▼              ▼              ▼              ▼
 ┌──────────┐  ┌──────────┐   ┌─────────────┐ ┌──────────┐  ┌──────────┐  ┌──────────────┐
 │   Auth   │  │   User   │   │   Article   │ │ Comment  │  │   Feed   │  │ Notification │
 │  :8081   │  │  :8082   │   │   :8083     │ │  :8084   │  │  :8085   │  │   :8086      │
 └────┬─────┘  └────┬─────┘   └──────┬──────┘ └────┬─────┘  └────┬─────┘  └────┬─────────┘
      │             │                │              │             │             │
      │ Postgres    │ Postgres       │ Postgres     │ Postgres    │ Postgres    │ Postgres
      ▼             ▼                ▼              ▼             ▼             ▼
  medium_auth   medium_user     medium_article   medium_comment  medium_feed  medium_notification

                              ┌────────────────────────┐
                              │       RabbitMQ          │  (topic exchange: medium.events)
                              │  user.registered        │
                              │  user.followed          │
                              │  article.published      │
                              │  article.updated        │
                              │  article.clapped        │
                              │  article.deleted        │
                              │  comment.created        │
                              │  notification.email     │
                              └────────────────────────┘

                              ┌────────────────────────┐
                              │  Eureka Discovery       │ :8761
                              └────────────────────────┘
```

Each service:
- has **its own PostgreSQL database** (no cross-service joins),
- registers itself with **Eureka**,
- trusts only the gateway: incoming requests must carry `X-User-Id` / `X-Username` / `X-User-Role` headers, which the gateway injects after validating the JWT,
- communicates asynchronously with peers via **RabbitMQ topic exchange** (`medium.events`).

---

## Services

| # | Service | Port | DB | Responsibilities |
|---|---------|------|----|------------------|
| 1 | `discovery-server` | 8761 | — | Eureka service registry |
| 2 | `api-gateway` | 8080 | — | Spring Cloud Gateway; JWT validation; header injection |
| 3 | `auth-service` | 8081 | medium_auth | Registration, login, JWT (access + refresh), password reset, email verification — emits `user.registered`, `notification.email` |
| 4 | `user-service` | 8082 | medium_user | Profiles, follows, follower/following lists — consumes `user.registered`, emits `user.followed` |
| 5 | `article-service` | 8083 | medium_article | Articles CRUD, drafts/publish, tags, claps, bookmarks, views, reports, admin moderation, trending score scheduler — emits `article.published/updated/deleted/clapped`, consumes `comment.created` |
| 6 | `comment-service` | 8084 | medium_comment | Threaded comments — emits `comment.created` |
| 7 | `feed-service` | 8085 | medium_feed | Following / tag / discover feeds backed by a denormalized local view — consumes `article.published/updated/deleted/clapped` and `user.followed` |
| 8 | `notification-service` | 8086 | medium_notification | In-app notifications + email (MailHog for dev), weekly digest scheduler — consumes `user.followed`, `comment.created`, `article.clapped`, `notification.email` |

Plus `common-lib` — shared events, exceptions, JWT utilities, header-auth filter, page DTO.

---

## Tech stack

| Layer | Technology |
|---|---|
| Language | **Java 17** |
| Framework | **Spring Boot 3.2.5** |
| Microservices | **Spring Cloud 2023.0.1** (Gateway, Netflix Eureka) |
| Persistence | **Hibernate / Spring Data JPA** |
| Database | **PostgreSQL 16** (one schema per service) |
| Messaging | **RabbitMQ 3.13** via **Spring AMQP** (topic exchange: `medium.events`) |
| Caching | **Redis 7** (Spring Data Redis, wired into `article-service`) |
| Security | **Spring Security 6** + **JJWT 0.12** (HS256 access + refresh tokens) |
| Password hashing | **BCryptPasswordEncoder** (strength 10) |
| Validation | **Jakarta Bean Validation** (Hibernate Validator) |
| API documentation | **springdoc-openapi 2.5** (Swagger UI at `/swagger-ui.html` per service) |
| Email (dev) | **Spring Mail** + **MailHog** (local SMTP capture on port 1025) |
| Build | **Maven 3.9** (multi-module, with bundled `mvnw` wrapper) |
| Containerization | **Docker** + **Docker Compose** (8 services + 6 Postgres instances + Rabbit + Redis + MailHog) |
| Logging | **SLF4J + Logback** (Spring Boot defaults) |
| Code generation | **Lombok 1.18** |
| Utilities | **Slugify 3** (article slug generation) |

---

## Running the stack

### Option A — Docker Compose (recommended)

```powershell
# from project root
copy .env.example .env
# edit .env to set a strong JWT_SECRET (>= 32 characters)

docker compose up --build
```

That brings up:
- 6 Postgres instances (ports 5433–5438 on the host)
- RabbitMQ (5672 + management UI on 15672)
- Redis (6379)
- MailHog (SMTP 1025, web UI on 8025)
- Eureka (8761)
- API Gateway (8080)
- All 6 business services

Once everything is up:

| URL | What |
|---|---|
| http://localhost:8080 | API Gateway — point Postman here |
| http://localhost:8761 | Eureka dashboard |
| http://localhost:15672 | RabbitMQ management (guest/guest) |
| http://localhost:8025 | MailHog inbox (sent verification + reset emails) |
| http://localhost:8081/swagger-ui.html | Auth service Swagger (similar per port) |

### Option B — Run locally with Maven

You'll need: Java 17, Maven 3.9+, a local Postgres (or 6 schemas), RabbitMQ, optionally Redis.

```powershell
# build everything once
mvn -q -DskipTests package

# in separate terminals, in this order:
mvn -pl discovery-server spring-boot:run
mvn -pl api-gateway spring-boot:run
mvn -pl auth-service spring-boot:run
mvn -pl user-service spring-boot:run
mvn -pl article-service spring-boot:run
mvn -pl comment-service spring-boot:run
mvn -pl feed-service spring-boot:run
mvn -pl notification-service spring-boot:run
```

Each service reads its DB URL from `DB_URL` (default `jdbc:postgresql://localhost:5432/medium_<service>`). Override per service via env vars — see [Configuration](#configuration).

---

## Postman

Import both files from the [`postman/`](postman/) folder:

- `Medium-Clone.postman_collection.json` — full collection grouped by service
- `Medium-Clone.postman_environment.json` — environment with `baseUrl`, `accessToken`, `refreshToken`, etc.

After import:
1. Select the **Medium Clone - Local** environment.
2. Run **Auth → Register** (or **Auth → Login**). The test script automatically captures `accessToken` and `refreshToken` into the environment.
3. Every subsequent request uses Bearer auth via `{{accessToken}}`.
4. **Articles → Create draft** captures `articleSlug` and `articleId` for downstream comment/clap/bookmark calls.
5. **Comments → Create comment** captures `commentId`.

All requests go through the API Gateway (`{{baseUrl}}` defaults to `http://localhost:8080`).

---

## Authentication flow

```
POST /api/auth/register  ──►  auth-service
                              ├─ saves user (bcrypt password)
                              ├─ publishes  user.registered
                              ├─ publishes  notification.email (verification template)
                              └─ returns access + refresh JWT
                                              │
       user-service consumes user.registered ─┘  → creates Profile row
       notification-service consumes notification.email → logs / sends email

POST /api/auth/login     ──►  returns access + refresh

GET  /api/articles/...   ──►  Gateway validates JWT, injects
                              X-User-Id / X-Username / X-User-Role,
                              forwards to article-service.
                              GatewayHeaderAuthFilter (common-lib) populates
                              SecurityContextHolder downstream.

POST /api/auth/refresh   ──►  rotates refresh token, revokes the old one
```

Tokens:
- **Access** — 1 hour (configurable via `security.jwt.access-token-seconds`)
- **Refresh** — 14 days, single-use, revoked on rotation / logout / password reset

---

## Event-driven flows (RabbitMQ)

All services bind queues to a single topic exchange `medium.events`. Routing keys:

| Routing key | Producer | Consumers | Effect |
|---|---|---|---|
| `user.registered` | auth-service | user-service | create profile |
| `user.followed` | user-service | feed-service, notification-service | feed-cache update; in-app notification |
| `article.published` | article-service | feed-service | add to feed cache |
| `article.updated` | article-service | feed-service | refresh feed cache |
| `article.deleted` | article-service | feed-service | soft-delete from feed cache |
| `article.clapped` | article-service | feed-service, notification-service | bump score; notify author |
| `comment.created` | comment-service | article-service, notification-service | increment article comment count; notify author |
| `notification.email` | auth-service | notification-service | render & send email (via MailHog locally) |

Open the RabbitMQ UI at <http://localhost:15672> to see the queues and inspect messages.

---

## Database schema

Per the PDF, these tables exist (across the per-service databases):

| PDF table | Lives in | Notes |
|---|---|---|
| users | medium_auth (`users`) | email, username, password_hash, role, status, verification_token, … |
| profiles | medium_user (`profiles`) | display_name, bio, avatar_url, follower_count, following_count |
| articles | medium_article (`articles`) | slug, title, excerpt, content, status, reading_time_minutes, clap/view/comment counts, trending_score |
| tags | medium_article (`tags`) | slug, name, use_count |
| article_tags | medium_article (`article_tags`) | many-to-many join |
| comments | medium_comment (`comments`) | threaded via parent_id |
| claps | medium_article (`claps`) | unique (user_id, article_id), count up to 50 |
| bookmarks | medium_article (`bookmarks`) | unique (user_id, article_id) |
| follows | medium_user (`follows`) | (follower_id, followee_id) |
| notifications | medium_notification (`notifications`) | type, actor, target, message, is_read |
| article_views | medium_article (`article_views`) | one row per view |
| refresh_tokens | medium_auth (`refresh_tokens`) | rotated on refresh, revocable |
| reports | medium_article (`reports`) | reason, details, status, resolved_by |

Schemas are created automatically by Hibernate (`ddl-auto=update`). For production switch to Flyway / Liquibase migrations.

---

## API reference

All requests go through `http://localhost:8080`.

### Uniform list-endpoint query parameters

Every `GET` that returns a paginated list accepts the same base parameters:

| Param | Type | Default | Notes |
|---|---|---|---|
| `page` | int | 0 | Zero-based page index |
| `size` | int | 20 | Capped at 100 |
| `sortBy` | string | per-endpoint | Allowed values whitelisted per endpoint (400 if unknown) |
| `sortDir` | string | desc | `asc` or `desc` |

Each endpoint adds its own filter parameters on top — all optional, all do partial match where applicable. Common filters:

- `q` — substring search (title/excerpt for articles, body for comments, username/displayName for follows, tag name for tags)
- `tag` — single tag slug (articles, feed)
- `authorUsername` — exact username (articles, admin)
- `status` — `DRAFT` / `PUBLISHED` / `ARCHIVED` / `REMOVED` (my articles, admin)
- `dateFrom`, `dateTo` — ISO instants, e.g. `2025-01-01T00:00:00Z`
- `minClaps` — minimum clap count (articles list / search)
- `type`, `isRead`, `actorId` — notifications
- `authorId` — comments (filter by commenter)

Examples:
```
GET /api/articles?tag=java&sortBy=clapCount&sortDir=desc&page=0&size=10
GET /api/articles/search?q=spring&authorUsername=alice&dateFrom=2025-01-01T00:00:00Z
GET /api/notifications?type=COMMENT&isRead=false&sortBy=createdAt&sortDir=desc
GET /api/tags?q=java&sortBy=name&sortDir=asc
GET /api/comments/article/{id}?q=great&authorId=<uuid>&sortDir=asc
```

Per-endpoint `sortBy` whitelists:

| Endpoint | Allowed sortBy fields | Default |
|---|---|---|
| `/api/articles`, `/api/articles/feed/global`, `/api/articles/feed/following`, `/api/articles/search` | publishedAt, createdAt, updatedAt, title, clapCount, viewCount, commentCount, trendingScore | publishedAt |
| `/api/articles/feed/trending` | (forced to trendingScore; sortDir respected) | trendingScore |
| `/api/articles/me` | createdAt, updatedAt, publishedAt, title, status, clapCount, viewCount, commentCount | updatedAt |
| `/api/articles/me/bookmarks` | createdAt | createdAt |
| `/api/admin/articles` | createdAt, updatedAt, publishedAt, title, status, authorUsername, clapCount, viewCount | createdAt |
| `/api/admin/reports` | createdAt, status, resolvedAt | createdAt |
| `/api/tags` | useCount, name, slug, createdAt | useCount |
| `/api/comments/article/{id}`, `/api/comments/{id}/replies` | createdAt, updatedAt | createdAt (replies default asc) |
| `/api/feed/following`, `/api/feed/tag/{tag}`, `/api/feed/discover` | publishedAt, score, title | publishedAt (discover: score) |
| `/api/notifications` | createdAt, type | createdAt |
| `/api/users/{u}/followers`, `/api/users/{u}/following` | createdAt | createdAt |



### Auth (`/api/auth/**`) — public except `me`, `logout`
- `POST /register` — create account, returns tokens
- `POST /login` — returns tokens
- `POST /refresh` — rotate refresh token
- `POST /logout` — revoke all refresh tokens
- `GET  /me` — current user from JWT
- `GET  /verify-email?token=…`
- `POST /forgot-password`
- `POST /reset-password`

### Users (`/api/users/**`)
- `GET  /{username}` — public profile
- `PUT  /me` — update own profile
- `POST /{username}/follow` / `DELETE /{username}/follow`
- `GET  /{username}/followers` / `/{username}/following`
- `GET  /me/following/ids` — internal helper for feed callers

### Articles (`/api/articles/**`)
- `POST /` — create draft (auth)
- `PUT  /{slug}` — update (author or admin)
- `POST /{slug}/publish` — flip to PUBLISHED
- `DELETE /{slug}` — soft delete
- `GET  /{slug}` — public if published; otherwise only author/admin
- `GET  /feed/global?tag=…` — paginated global feed
- `GET  /feed/trending` — sorted by trending_score
- `POST /feed/following` — body `{ "authorIds": [...] }` for clients that don't want to call user-service first
- `GET  /search?q=…`
- `GET  /me?status=DRAFT|PUBLISHED` — my articles
- `POST /{slug}/clap` — body `{ "count": 1..50 }`
- `POST /{slug}/bookmark` / `DELETE /{slug}/bookmark`
- `GET  /me/bookmarks`
- `POST /{slug}/report`

### Tags
- `GET /api/tags` — most-used tags

### Comments (`/api/comments/**`)
- `POST /` — create (top-level or reply via `parentId`)
- `GET  /article/{articleId}` — top-level comments
- `GET  /{commentId}/replies`
- `DELETE /{commentId}` — soft delete

### Feed (`/api/feed/**`)
- `GET /following` — personalized feed (auth)
- `GET /tag/{tag}`
- `GET /discover?tags=java&tags=spring-boot`

### Notifications (`/api/notifications/**`)
- `GET /` — list
- `GET /unread-count`
- `POST /mark-all-read`

### Admin (`/api/admin/**`) — `ROLE_ADMIN` required
- `GET    /articles` — all articles
- `DELETE /articles/{slug}` — moderate
- `GET    /reports?status=OPEN`
- `PUT    /reports/{id}/resolve` — body `{ "status": "RESOLVED" }`

To create an admin user, register normally then run on `medium_auth`:
```sql
UPDATE users SET role = 'ADMIN' WHERE email = 'you@example.com';
```

---

## Project layout

```
medium-clone-backend-springboot/
├── pom.xml                       Maven multi-module parent
├── docker-compose.yml            Full stack: services + Postgres-per-service + Rabbit + Redis + MailHog + Eureka
├── Dockerfile                    Multi-stage build, parameterized by MODULE arg
├── .env.example
├── postman/                      Importable Postman collection + environment
│   ├── Medium-Clone.postman_collection.json
│   └── Medium-Clone.postman_environment.json
├── common-lib/                   Shared events, exceptions, JWT, gateway-header auth filter, page DTO
├── discovery-server/             Eureka
├── api-gateway/                  Spring Cloud Gateway + JWT global filter
├── auth-service/
├── user-service/
├── article-service/
├── comment-service/
├── feed-service/
└── notification-service/
```

Inside each service:

```
service/
├── pom.xml
└── src/main/
    ├── java/io/smartmarine/medium/<service>/
    │   ├── <Service>Application.java
    │   ├── config/SecurityConfig.java
    │   ├── domain/         JPA entities
    │   ├── repository/     Spring Data JPA repos
    │   ├── service/        Business logic
    │   ├── controller/     REST endpoints
    │   ├── dto/            Request/response DTOs
    │   └── messaging/      RabbitMQ publishers + listeners
    └── resources/application.yml
```

---

## Configuration

Every service reads these env vars (with sensible defaults for local Maven dev):

| Variable | Default | Used by |
|---|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/medium_<svc>` | All business services |
| `DB_USERNAME` / `DB_PASSWORD` | `medium` / `medium` | All business services |
| `RABBITMQ_HOST` / `RABBITMQ_PORT` | `localhost` / `5672` | Everything except discovery |
| `RABBITMQ_USERNAME` / `RABBITMQ_PASSWORD` | `guest` / `guest` | Same |
| `EUREKA_URL` | `http://localhost:8761/eureka/` | All non-Eureka services |
| `JWT_SECRET` | dev default — **replace** | auth-service, api-gateway |
| `REDIS_HOST` / `REDIS_PORT` | `localhost` / `6379` | article-service |
| `MAIL_ENABLED` | `false` | notification-service (set to `true` to actually send SMTP) |
| `MAIL_HOST` / `MAIL_PORT` | `localhost` / `1025` | notification-service |

JWT secret must be **at least 32 characters** (HS256 minimum key size).

---

## Production checklist

Mapping to the PDF's Section 10:

- [x] Dockerize backend — each service has a Dockerfile (parameterized via `MODULE`)
- [x] Configure PostgreSQL and Redis — see `docker-compose.yml`
- [ ] CI/CD setup — add a GitHub Actions workflow that runs `mvn verify` and builds images
- [ ] Logging and monitoring — wire up Logback JSON encoder + ship to ELK / Loki; expose `/actuator/prometheus`
- [ ] Database backups — schedule `pg_dump` for each per-service DB (or use cloud snapshots)
- [x] Swagger documentation — `springdoc-openapi` enabled on every service at `/swagger-ui.html`

Other things you should do before going live:
- Replace `ddl-auto=update` with **Flyway** migrations.
- Move secrets out of `application.yml` into a secrets manager (Vault / AWS SSM).
- Add rate limiting to the gateway (`spring-cloud-starter-gateway-filter-RequestRateLimiter` + Redis).
- Turn on HTTPS at the gateway; HSTS; secure cookies if you adopt cookie-based refresh tokens.
- Add Resilience4j circuit breakers for cross-service calls (currently none — all coupling is via RabbitMQ).
- Replace simple `LIKE` search in article-service with **Elasticsearch / OpenSearch**.

---

## Development phases (per PDF)

- **Phase 1 — MVP** ✅ auth + profiles + articles + drafts/publish
- **Phase 2 — Social** ✅ follows + comments + claps + bookmarks + notifications
- **Phase 3 — Discovery** ✅ tags + trending score + search + following feed + tag feed + discover
- **Phase 4 — Production optimization** — partially done (Docker, OpenAPI, modular); CI/CD + observability TODO

---

## License

MIT. Adapt freely.
