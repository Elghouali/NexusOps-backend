# Step 1: Build the JAR
FROM maven:3.9.6-eclipse-temurin-21 AS build
COPY . /app
WORKDIR /app
RUN mvn clean package -DskipTests

# Step 2: Run the App
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar

# Install Docker CLI inside the container so Terraform can run
RUN apt-get update && apt-get install -y docker.io

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]