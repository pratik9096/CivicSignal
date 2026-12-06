FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
RUN mvn -B -q -DskipTests package

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /workspace/target/civicsignal-1.0.0.jar /app/civicsignal.jar
ENV UPLOAD_DIR=/app/uploads
EXPOSE 8080
ENTRYPOINT ["sh", "-c", "exec java -jar /app/civicsignal.jar --server.port=${PORT:-8080}"]
