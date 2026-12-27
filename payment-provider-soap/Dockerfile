# Multi-stage non-root Dockerfile (D-09)
FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY . .
RUN mvn -pl payment-provider-soap -am -DskipTests clean package

FROM eclipse-temurin:21-jre-alpine
RUN addgroup -S foodexpress && adduser -S foodexpress -G foodexpress
WORKDIR /app
COPY --from=build /workspace/payment-provider-soap/target/payment-provider-soap-1.0.0.jar app.jar
RUN chown -R foodexpress:foodexpress /app
USER foodexpress
EXPOSE 8088
HEALTHCHECK --interval=15s --timeout=5s --retries=5 \
  CMD wget -qO- "http://127.0.0.1:8088/ws/payment?wsdl" > /dev/null || exit 1
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
