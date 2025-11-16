# Imagem oficial do JRE 17 (leve)
FROM eclipse-temurin:17-jdk-alpine AS builder

WORKDIR /app

COPY . .

RUN chmod +x gradlew
RUN ./gradlew dependencies

RUN ./gradlew clean build -x test

FROM eclipse-temurin:17-jdk-alpine

WORKDIR /app

COPY --from=builder ./app/build/libs/*.jar ./app.jar

EXPOSE 8080

ENV POSTGRES_HOST=localhost
ENTRYPOINT ["java", "-jar", "app.jar"]