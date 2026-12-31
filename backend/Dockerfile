# 1단계: Gradle로 Spring Boot JAR 빌드
FROM eclipse-temurin:21-jdk AS builder
WORKDIR /build
COPY gradlew settings.gradle build.gradle ./
COPY gradle ./gradle
COPY src ./src
RUN chmod +x gradlew && ./gradlew bootJar --no-daemon

# 2단계: JAR 실행 (Tomcat은 JAR 안에 들어 있음)
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=builder /build/build/libs/*.jar app.jar

ENV TZ=Asia/Seoul
EXPOSE 8080
CMD ["java", "-jar", "app.jar"]
