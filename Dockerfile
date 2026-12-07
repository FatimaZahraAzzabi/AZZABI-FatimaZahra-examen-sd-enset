# Image générique d'un module backend : docker build --build-arg MODULE=transfer-service .
FROM maven:3.9-eclipse-temurin-21 AS build
ARG MODULE
WORKDIR /src
COPY pom.xml .
COPY common-api common-api
COPY discovery-service discovery-service
COPY config-service config-service
COPY gateway-service gateway-service
COPY beneficiary-service beneficiary-service
COPY transfer-service transfer-service
COPY chat-bot-service chat-bot-service
RUN mvn -B -q -pl ${MODULE} -am -Dmaven.test.skip=true package

FROM eclipse-temurin:21-jre
ARG MODULE
RUN apt-get update && apt-get install -y --no-install-recommends curl && rm -rf /var/lib/apt/lists/*
WORKDIR /app
COPY --from=build /src/${MODULE}/target/${MODULE}-1.0.0.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
