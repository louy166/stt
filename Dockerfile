# ============================================================
#  Étape 1 : construction du .jar (image avec Maven + JDK 17)
# ============================================================
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
# Dépendances d'abord (mises en cache tant que pom.xml ne change pas)
COPY pom.xml .
RUN mvn -q -e -B dependency:go-offline
# Puis le code source
COPY src ./src
RUN mvn -q -e -B clean package -DskipTests

# ============================================================
#  Étape 2 : image d'exécution légère (JRE 17 seulement)
# ============================================================
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
