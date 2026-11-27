FROM maven:3.9.9-eclipse-temurin-17-alpine AS build
WORKDIR /workspace
COPY pom.xml .
RUN mvn -B -DskipTests dependency:go-offline
COPY src ./src
RUN mvn -B -DskipTests package

FROM eclipse-temurin:17-jre-alpine AS runtime
RUN apk add --no-cache curl && addgroup -S tripledger && adduser -S tripledger -G tripledger
WORKDIR /app
COPY --from=build /workspace/target/*.jar app.jar
USER tripledger
EXPOSE 8080
HEALTHCHECK --interval=20s --timeout=5s --start-period=35s --retries=5 \
  CMD curl -fsS http://localhost:8080/actuator/health || exit 1
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75.0", "-jar", "/app/app.jar"]
