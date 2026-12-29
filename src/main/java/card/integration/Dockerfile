FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build
COPY pom.xml .
COPY src/main/ src/main/
RUN --mount=type=cache,target=/root/.m2 \
    mvn -B -ntp -pl :integration,:processor -am -DskipTests package \
    org.apache.maven.plugins:maven-dependency-plugin:3.7.0:copy-dependencies -DincludeScope=runtime

FROM eclipse-temurin:21-jre-jammy
WORKDIR /app
COPY --from=build /build/target/integration/dependency/ lib/
COPY --from=build /build/target/integration/integration-*.jar app.jar
USER 10001:10001
EXPOSE 8081
ENTRYPOINT ["java", "-cp", "app.jar:lib/*", "card.integration.Main"]
