# Multi-stage Dockerfile for WildFly 31+ Jakarta EE 10 Core (D-09)
FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY . .
RUN --mount=type=cache,target=/root/.m2 mvn -pl foodexpress-core -am -DskipTests clean package && \
    mvn -q org.apache.maven.plugins:maven-dependency-plugin:3.7.1:copy -Dartifact=org.postgresql:postgresql:42.7.4 -DoutputDirectory=/workspace -Dmdep.stripVersion=true

FROM quay.io/wildfly/wildfly:35.0.1.Final-jdk21
USER root
RUN mkdir -p /var/foodexpress/uploads && chown -R jboss:jboss /var/foodexpress/uploads
COPY --chown=jboss:jboss --from=build /workspace/postgresql.jar /tmp/postgresql.jar
COPY --chown=jboss:jboss foodexpress-core/wildfly-setup.cli /tmp/wildfly-setup.cli
USER jboss
RUN /opt/jboss/wildfly/bin/jboss-cli.sh --file=/tmp/wildfly-setup.cli && rm -f /tmp/wildfly-setup.cli /tmp/postgresql.jar
COPY --chown=jboss:jboss --from=build /workspace/foodexpress-core/target/foodexpress-core.war /opt/jboss/wildfly/standalone/deployments/
EXPOSE 8080 9990
HEALTHCHECK --interval=20s --timeout=5s --start-period=300s --retries=10 \
  CMD curl -sf http://127.0.0.1:8080/foodexpress-core/index > /dev/null || exit 1
CMD ["/opt/jboss/wildfly/bin/standalone.sh", "-c", "standalone-full.xml", "-b", "0.0.0.0", "-bmanagement", "0.0.0.0"]
