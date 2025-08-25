# ====== STAGE 1: Build ======
FROM maven:3.9.8-eclipse-temurin-21 AS build
WORKDIR /workspace

# Copia SOMENTE a pasta 'source' (onde está o pom pai e os módulos)
# Se seu compose usa context: ., isso vai copiar ./source -> /workspace/source
COPY source /workspace/source

# Importante:
# -f aponta pro pom pai em /workspace/source/pom.xml
# -pl usa o nome do módulo RELATIVO ao pom pai (sem "source/")
# -am constrói dependências do módulo
RUN mvn -q -DskipTests -f /workspace/source/pom.xml -pl retail-command -am package

# ====== STAGE 2: Runtime ======
FROM eclipse-temurin:21-jre
WORKDIR /app

# Copia o jar do módulo já buildado
COPY --from=build /workspace/source/retail-command/target/*.jar /app/app.jar

EXPOSE 8081
ENTRYPOINT ["java","-XX:+UseContainerSupport","-XX:MaxRAMPercentage=75.0","-jar","/app/app.jar"]
