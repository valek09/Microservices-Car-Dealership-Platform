FROM gradle:8.12-jdk21 AS build

WORKDIR /workspace

COPY gradle gradle
COPY gradlew build.gradle settings.gradle ./
COPY common-events common-events
COPY storage-service storage-service

RUN gradle :storage-service:bootJar --no-daemon

FROM eclipse-temurin:21-jre

WORKDIR /app

COPY --from=build /workspace/storage-service/build/libs/storage-service-*.jar app.jar

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
