# syntax=docker/dockerfile:1
# Back-end image (OPS-01). Build from this folder:  docker build -t assofin-backend .
# The front-end image comes with stage B7; publishing images with OPS-03/OPS-04.
#
# Images pinned to a digest, as in CI: a tag can be moved by its owner. Both are Java 21.0.13.1+2
# (Eclipse Temurin, Alpine). To update: docker pull the tag, then copy its digest here.

# ---- 1. Build: the Maven wrapper, so the image uses the same Maven as everyone else ----------------
FROM eclipse-temurin:21-jdk-alpine@sha256:c07bb82e004a166b5d3d63b84ad70e2e822f228505e2e0c0b8dfdc2890d22f13 AS build
WORKDIR /workspace

# The build definition first: dependencies are downloaded again only when pom.xml changes.
COPY .mvn .mvn
COPY mvnw pom.xml ./
COPY config config
COPY src src

# Tests are not run here: they need Docker (Testcontainers) and CI runs them on every push. The
# cache mount keeps the downloaded dependencies between builds without putting them in the image.
RUN --mount=type=cache,target=/root/.m2 \
    ./mvnw -B -ntp -DskipTests package \
 && java -Djarmode=tools -jar target/assofin-*.jar extract --layers --launcher --destination extracted

# ---- 2. Run: a JRE only, as a user without privileges -------------------------------------------------
FROM eclipse-temurin:21-jre-alpine@sha256:5d7689f47d670aca766b9503a70bccc2d73b4eb9221ae8f714ae958313c4ce70

RUN addgroup -S -g 10001 assofin \
 && adduser -S -D -H -u 10001 -G assofin -s /sbin/nologin assofin
WORKDIR /app

# Spring Boot's layers, the least often changed first: a code change rebuilds only the last one.
COPY --from=build /workspace/extracted/dependencies/ ./
COPY --from=build /workspace/extracted/spring-boot-loader/ ./
COPY --from=build /workspace/extracted/snapshot-dependencies/ ./
COPY --from=build /workspace/extracted/application/ ./

USER 10001:10001

# 8080: the API (publish it, behind the reverse proxy). 8081: Actuator (internal network only).
EXPOSE 8080 8081

# Ready means "can serve": the database answers (application.yml, management.endpoint.health).
# start-period covers Flyway migrations at startup.
HEALTHCHECK --interval=15s --timeout=3s --start-period=90s --retries=3 \
    CMD wget -q -O /dev/null "http://127.0.0.1:${MANAGEMENT_PORT:-8081}/actuator/health/readiness" || exit 1

# Every setting comes from the environment (README, "Production environment variables"); nothing
# is baked in, not even the profile. Exec form: Java is PID 1 and receives SIGTERM, which starts the
# graceful shutdown. Give it time: docker stop -t 30 (the default 10s is shorter than the 20s
# shutdown phase). MaxRAMPercentage sizes the heap from the container's memory limit.
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-XX:+ExitOnOutOfMemoryError", \
            "org.springframework.boot.loader.launch.JarLauncher"]
