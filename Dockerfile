# Étape 1 : compilation avec Maven et le JDK 21
FROM maven:3.9-eclipse-temurin-21 AS compilation
WORKDIR /app
# Les dépendances sont téléchargées à part : elles restent en cache tant que pom.xml ne change pas
COPY pom.xml .
RUN mvn -B dependency:go-offline
COPY src ./src
RUN mvn -B package -DskipTests

# Étape 2 : exécution avec le JRE seul, sous un utilisateur sans privilèges
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN addgroup -S spring && adduser -S spring -G spring
COPY --from=compilation /app/target/gestion-stages-*.jar app.jar
USER spring:spring
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]
