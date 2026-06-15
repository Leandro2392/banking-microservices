FROM amazoncorretto:21-alpine AS build

WORKDIR /app

COPY mvnw .
COPY .mvn .mvn
COPY pom.xml .

RUN chmod +x ./mvnw

COPY src ./src

RUN ./mvnw clean package -DskipTests -B || \
    ./mvnw clean package -DskipTests -B || \
    ./mvnw clean package -DskipTests -B

FROM amazoncorretto:21-alpine

WORKDIR /app

RUN addgroup -S spring && adduser -S spring -G spring

COPY --from=build /app/target/*.jar app.jar

RUN chown spring:spring app.jar

USER spring:spring

EXPOSE 8082

HEALTHCHECK --interval=30s --timeout=3s --start-period=60s --retries=3 \
  CMD wget --no-verbose --tries=1 --spider http://localhost:8082/actuator/health || exit 1

ENV SPRING_PROFILES_ACTIVE=docker \
    JAVA_OPTS="-Xms256m -Xmx512m" \
    TZ=America/Guayaquil

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
