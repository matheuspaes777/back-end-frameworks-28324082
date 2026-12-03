# syntax=docker/dockerfile:1

# ---- Estágio 1: build (Maven + JDK 17) ----
FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
# Os testes rodam no CI; aqui só geramos o JAR.
RUN mvn -B -q package -DskipTests

# ---- Estágio 2: runtime enxuto (JRE 17, usuário não-root) ----
FROM eclipse-temurin:17-jre-alpine
RUN addgroup -S app && adduser -S app -G app
WORKDIR /app
COPY --from=build /app/target/chamados-api-28324082-0.0.1-SNAPSHOT.jar app.jar

ENV SPRING_PROFILES_ACTIVE=prod \
    JAVA_OPTS="-XX:MaxRAMPercentage=75.0"

USER app
EXPOSE 8080
HEALTHCHECK --interval=30s --timeout=3s --start-period=40s --retries=3 \
  CMD wget -qO- "http://localhost:${PORT:-8080}/actuator/health" || exit 1

# shortcut: JVM sem tuning de GC, basta para a carga de uma aula; revisar se houver tráfego real.
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar app.jar"]
