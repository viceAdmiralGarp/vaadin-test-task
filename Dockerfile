FROM gradle:8.10.2-jdk21 AS build

USER root
RUN apt-get update -qq \
    && apt-get install -y --no-install-recommends curl ca-certificates gnupg \
    && curl -fsSL https://deb.nodesource.com/setup_20.x | bash - \
    && apt-get install -y --no-install-recommends nodejs \
    && rm -rf /var/lib/apt/lists/*

WORKDIR /app

COPY settings.gradle.kts build.gradle.kts ./
RUN gradle dependencies --no-daemon --quiet || true

COPY src ./src

RUN gradle build \
        -Pvaadin.productionMode=true \
        -x test \
        --no-daemon \
        --info

FROM eclipse-temurin:21-jre-jammy

LABEL maintainer="user-manager-app"
LABEL description="User Manager — Kotlin + Vaadin + PostgreSQL"

RUN groupadd --system app && useradd --system --gid app app
WORKDIR /app
RUN chown app:app /app

COPY --from=build --chown=app:app /app/build/libs/*.jar app.jar

USER app

EXPOSE 8080

ENV JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0 -Djava.security.egd=file:/dev/./urandom"

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar app.jar"]