# ---- build ----
FROM maven:3.9.6-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
# Si generas Avro, ya está dentro de src/main/avro
RUN mvn -q -DskipTests clean package

# ---- runtime ----
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/*-SNAPSHOT.jar app.jar
ENV JAVA_OPTS=""
EXPOSE 8087
ENTRYPOINT ["sh","-c","java $JAVA_OPTS -jar app.jar"]
