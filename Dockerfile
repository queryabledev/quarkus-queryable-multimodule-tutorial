# Multi-stage image: build the Maven reactor, then run the Quarkus app.
# docker build -t quarkus-queryable-multimodule-tutorial .
# docker run --rm -p 8080:8080 quarkus-queryable-multimodule-tutorial

FROM maven:3.9.16-eclipse-temurin-25 AS build
WORKDIR /workspace
COPY pom.xml mvnw mvnw.cmd ./
COPY .mvn .mvn
COPY team team
COPY developer developer
COPY project project
COPY app app
RUN mvn -B -pl app -am package -DskipTests

FROM registry.access.redhat.com/ubi9/openjdk-25-runtime:1.24
ENV LANGUAGE='en_US:en'
COPY --from=build --chown=185 /workspace/app/target/quarkus-app/lib/ /deployments/lib/
COPY --from=build --chown=185 /workspace/app/target/quarkus-app/*.jar /deployments/
COPY --from=build --chown=185 /workspace/app/target/quarkus-app/app/ /deployments/app/
COPY --from=build --chown=185 /workspace/app/target/quarkus-app/quarkus/ /deployments/quarkus/
EXPOSE 8080
USER 185
ENV JAVA_OPTS_APPEND="-Dquarkus.http.host=0.0.0.0 -Djava.util.logging.manager=org.jboss.logmanager.LogManager"
ENV JAVA_APP_JAR="/deployments/quarkus-run.jar"
ENTRYPOINT [ "/opt/jboss/container/java/run/run-java.sh" ]
