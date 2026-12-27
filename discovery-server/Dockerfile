FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY . .
RUN --mount=type=cache,target=/root/.m2 mvn -pl discovery-server -DskipTests clean package

FROM eclipse-temurin:21-jre-alpine
RUN addgroup -S foodexpress && adduser -S foodexpress -G foodexpress
WORKDIR /app
COPY --from=build /workspace/discovery-server/target/discovery-server-1.0.0.jar app.jar
USER foodexpress
EXPOSE 8761
HEALTHCHECK --interval=15s --timeout=5s --retries=6 CMD wget -qO- http://127.0.0.1:8761/actuator/health || exit 1
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
