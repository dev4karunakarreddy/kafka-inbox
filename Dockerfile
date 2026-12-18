FROM docker.io/library/maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build
COPY pom.xml .
RUN mvn -B dependency:go-offline
COPY src src
RUN mvn -B package

FROM docker.io/library/eclipse-temurin:21-jre
COPY --from=build /build/target/inbox.jar /inbox.jar
USER 10001
ENTRYPOINT ["java", "-jar", "/inbox.jar"]
