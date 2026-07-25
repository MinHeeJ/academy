FROM maven:3.9.9-eclipse-temurin-17-alpine AS build
WORKDIR /workspace
COPY pom.xml .
COPY src ./src
RUN mvn -q -DskipTests package

FROM eclipse-temurin:17.0.13_11-jre-alpine
WORKDIR /app
RUN addgroup -S non-root && adduser -S -G non-root non-root
COPY --chown=non-root:non-root --from=build /workspace/target/cms-common-foundation-0.1.0.jar /app/app.jar
EXPOSE 8080
USER non-root
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
