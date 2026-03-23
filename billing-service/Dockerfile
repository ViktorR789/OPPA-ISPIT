FROM maven:3.9-eclipse-temurin-17 AS build

WORKDIR /workspace

COPY pom.xml .
COPY inventory-service/pom.xml ./inventory-service/pom.xml
COPY orders-service/pom.xml ./orders-service/pom.xml
COPY billing-service/pom.xml ./billing-service/pom.xml

COPY billing-service ./billing-service

RUN mvn clean package -pl billing-service -am -DskipTests

FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

COPY --from=build /workspace/billing-service/target/*.jar app.jar

EXPOSE 8083

ENTRYPOINT ["java", "-jar", "app.jar"]