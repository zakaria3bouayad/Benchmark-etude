FROM maven:3.9.9-eclipse-temurin-23 AS builder
WORKDIR /workspace

COPY pom.xml .
COPY common/pom.xml common/pom.xml
COPY variant-a-jersey/pom.xml variant-a-jersey/pom.xml
COPY variant-c-springmvc/pom.xml variant-c-springmvc/pom.xml
COPY variant-d-datarest/pom.xml variant-d-datarest/pom.xml

RUN mvn -pl variant-c-springmvc -am dependency:go-offline

COPY . .
RUN mvn -pl variant-c-springmvc -am package -DskipTests

FROM eclipse-temurin:23-jre
ENV APP_HOME=/app \
    SPRING_DATASOURCE_URL=jdbc:postgresql://postgres:5432/benchmark_rest \
    SPRING_DATASOURCE_USERNAME=benchuser \
    SPRING_DATASOURCE_PASSWORD=bench123
WORKDIR ${APP_HOME}

COPY --from=builder /workspace/variant-c-springmvc/target/variant-c-springmvc.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]

