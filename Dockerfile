FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
COPY deploy/db.properties ./src/main/resources/db.properties
RUN mvn -B -ntp package -DskipTests

FROM tomcat:9.0-jre17-temurin
COPY --from=build /app/target/campus-card.war /usr/local/tomcat/webapps/campus-card.war
