FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY . .
RUN mvn -pl payment-service -am -DskipTests clean package

FROM eclipse-temurin:21-jre-alpine
RUN addgroup -S foodexpress && adduser -S foodexpress -G foodexpress
WORKDIR /app
COPY --from=build /workspace/payment-service/target/payment-service-1.0.0.jar app.jar
USER foodexpress
EXPOSE 8084
HEALTHCHECK --interval=15s --timeout=5s --retries=6 CMD wget -qO- http://127.0.0.1:8084/actuator/health || exit 1
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
