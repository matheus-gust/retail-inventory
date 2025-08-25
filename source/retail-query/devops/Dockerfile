# ====== STAGE 1: Build ======
FROM maven:3.9.8-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY source /workspace/source

RUN mvn -q -DskipTests -f /workspace/source/pom.xml -pl retail-query -am package

# ====== STAGE 2: Runtime ======
FROM eclipse-temurin:21-jre
WORKDIR /app

COPY --from=build /workspace/source/retail-query/target/*.jar /app/app.jar

EXPOSE 8082
ENTRYPOINT ["java","-XX:+UseContainerSupport","-XX:MaxRAMPercentage=75.0","-jar","/app/app.jar"]
