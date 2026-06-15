FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /workspace

COPY pom.xml .
RUN mvn -B -q -e -DskipTests dependency:go-offline

COPY src ./src
RUN mvn -B -q -e -DskipTests package

FROM eclipse-temurin:17-jre
RUN apt-get update && apt-get install -y --no-install-recommends \
        libxext6 libxrender1 libxtst6 libxi6 libfreetype6 fontconfig \
        libgtk-3-0 libxrandr2 \
    && rm -rf /var/lib/apt/lists/*

WORKDIR /app
COPY --from=build /workspace/target/sistema-biblioteca.jar /app/sistema-biblioteca.jar

ENV DB_HOST=db \
    DB_PORT=5432 \
    DB_NAME=biblioteca \
    DB_USER=biblioteca \
    DB_PASSWORD=biblioteca

ENTRYPOINT ["java", "-jar", "/app/sistema-biblioteca.jar"]
