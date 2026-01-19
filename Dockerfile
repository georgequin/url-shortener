# Build stage
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /home/app
COPY app/pom.xml .
COPY app/src ./src
RUN mvn clean package -DskipTests

# Run stage
FROM eclipse-temurin:17-jre
WORKDIR /usr/local/lib
COPY --from=build /home/app/target/url-shortener-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
