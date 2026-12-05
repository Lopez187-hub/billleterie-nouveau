# ---------- Étape 1 : compilation ----------
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -q -DskipTests package

# ---------- Étape 2 : exécution (image légère) ----------
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
# Le port est fourni par l'hébergeur via la variable PORT (voir application.properties)
EXPOSE 8080
# Mémoire limitée pour tenir dans 512 Mo (offre gratuite)
ENTRYPOINT ["java", "-Xmx350m", "-jar", "app.jar"]
