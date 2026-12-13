FROM maven:3.9.11-eclipse-temurin-21 AS build

WORKDIR /workspace/backend
COPY backend/pom.xml ./pom.xml
RUN mvn --batch-mode --no-transfer-progress dependency:go-offline
COPY backend/src ./src
RUN mvn --batch-mode --no-transfer-progress -DskipTests package

FROM eclipse-temurin:21.0.13_9-jre-jammy

RUN apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/* \
    && mkdir -p /app /data \
    && chown -R 10001:10001 /app /data

WORKDIR /app
COPY --from=build --chown=10001:10001 /workspace/backend/target/budgetbuddy-0.1.0-SNAPSHOT.jar /app/budgetbuddy.jar

ENV SERVER_ADDRESS=0.0.0.0

USER 10001:10001
EXPOSE 8080
HEALTHCHECK --interval=30s --timeout=3s --start-period=20s --retries=3 \
    CMD curl --fail --silent --show-error --output /dev/null http://127.0.0.1:8080/api/opening-balance || exit 1

ENTRYPOINT ["java", "-jar", "/app/budgetbuddy.jar"]
