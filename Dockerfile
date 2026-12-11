# syntax=docker/dockerfile:1
FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
RUN mvn -B -q clean package -DskipTests
FROM tomcat:10.1-jdk17-temurin
RUN rm -rf /usr/local/tomcat/webapps/* && mkdir -p /opt/projecthub/gestion-projets-files
COPY --from=build /app/target/gestion-projets.war /usr/local/tomcat/webapps/gestion-projets.war
EXPOSE 8080
ENV CATALINA_OPTS="-Dfile.encoding=UTF-8 -Duser.timezone=UTC -Duser.home=/opt/projecthub"
CMD ["catalina.sh", "run"]
