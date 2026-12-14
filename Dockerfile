# Stage 1: 
# Create the build image
FROM eclipse-temurin:21-jdk AS build 
WORKDIR /app

# Copy and install all dependencies
COPY pom.xml .
COPY mvnw .
COPY .mvn .mvn
RUN ./mvnw dependency:go-offline

# Build the application 
COPY src src
RUN ./mvnw package -DskipTests

# Stage 2: 
# Start new lighter image
FROM eclipse-temurin:21-jre
WORKDIR /app

# Copy only the executable .jar file from stage 1
COPY --from=build /app/target/*.jar app.jar

EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]

