# Generic multi-stage build for any service module.
# Pass MODULE build arg, e.g. `docker build --build-arg MODULE=auth-service -t medium/auth-service .`
FROM maven:3.9.6-eclipse-temurin-17 AS build
ARG MODULE
WORKDIR /workspace

COPY pom.xml .
COPY common-lib/pom.xml common-lib/
COPY discovery-server/pom.xml discovery-server/
COPY api-gateway/pom.xml api-gateway/
COPY auth-service/pom.xml auth-service/
COPY user-service/pom.xml user-service/
COPY article-service/pom.xml article-service/
COPY comment-service/pom.xml comment-service/
COPY feed-service/pom.xml feed-service/
COPY notification-service/pom.xml notification-service/

RUN mvn -B -pl common-lib,${MODULE} -am dependency:go-offline || true

COPY common-lib/src common-lib/src
COPY ${MODULE}/src ${MODULE}/src
RUN mvn -B -pl common-lib,${MODULE} -am package -DskipTests

FROM eclipse-temurin:17-jre-alpine
ARG MODULE
WORKDIR /app
COPY --from=build /workspace/${MODULE}/target/*.jar /app/app.jar
ENV JAVA_OPTS=""
EXPOSE 8080
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar"]
