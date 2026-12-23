# Uma imagem só: a tela é construída e servida pelo próprio servidor (ADR-001).

FROM node:22.24.0-alpine AS tela
WORKDIR /tela
COPY tela/package.json tela/package-lock.json ./
RUN npm ci --no-audit --no-fund
COPY tela/ ./
RUN npm run build

FROM maven:3.9.11-eclipse-temurin-21 AS servidor
WORKDIR /servidor
COPY servidor/pom.xml ./
RUN mvn -B -q dependency:go-offline
COPY servidor/src ./src
COPY --from=tela /tela/dist ./src/main/resources/static
# Os testes rodam no GitHub (T-AZ-10), com PostgreSQL em contêiner.
RUN mvn -B -q -DskipTests package

FROM eclipse-temurin:21.0.13.1_2-jre-alpine
ENV LANG=C.UTF-8 \
    JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75 -XX:+ExitOnOutOfMemoryError"
RUN addgroup -S semear && adduser -S semear -G semear
WORKDIR /app
COPY --from=servidor /servidor/target/semear-0.0.1.jar app.jar
USER semear
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
