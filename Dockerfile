FROM maven:3.9.4-eclipse-temurin-17 as builder
WORKDIR /build

COPY pom.xml .
COPY settings.xml .  # optionnel
RUN mvn -B -DskipTests dependency:go-offline


COPY src ./src

RUN mvn -B -DskipTests package

FROM eclipse-temurin:17-jdk-jammy
ARG JAR_FILE=target/*.jar
WORKDIR /app

COPY --from=builder /build/target/*.jar ./app.jar

# Port exposé
EXPOSE 8080

ENV SPRING_PROFILES_ACTIVE=docker
ENV JAVA_OPTS="-Xms256m -Xmx512m"

ENTRYPOINT ["sh","-c","exec java $JAVA_OPTS -jar /app/app.jar"]
