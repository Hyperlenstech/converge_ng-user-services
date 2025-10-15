# Backend Dockerfile (multi-stage)
# Build with Maven using Java 21 to match modern projects
FROM maven:3.9.4-eclipse-temurin-21 AS build
WORKDIR /app

# copy only pom first to cache deps
COPY pom.xml .
# if you have multi-module adjust accordingly
COPY src ./src

# Build the jar (skip tests to speed CI; pipeline can run tests separately if you want)
RUN mvn -B clean package -DskipTests

# Runtime image
FROM eclipse-temurin:21-jdk-jammy
WORKDIR /app
# Copy jar from build stage
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
