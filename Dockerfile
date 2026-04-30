# ===================== BUILD =====================
FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app

# Copia arquivos de build
COPY pom.xml .
COPY src src

# Faz o build do Quarkus (fast-jar por padrão)
RUN mvn -B package -DskipTests

# ===================== RUNTIME =====================
FROM eclipse-temurin:21-jre
WORKDIR /work

COPY --from=build /app/target/quarkus-app/lib/ /work/lib/
COPY --from=build /app/target/quarkus-app/*.jar /work/
COPY --from=build /app/target/quarkus-app/app/ /work/app/
COPY --from=build /app/target/quarkus-app/quarkus/ /work/quarkus/

EXPOSE 8080
CMD ["java", "-jar", "quarkus-run.jar"]
