FROM eclipse-temurin:17-jdk-alpine

# On copie le jar généré par Maven dans l'image
COPY target/*.jar app.jar

EXPOSE 8082

ENTRYPOINT ["java","-jar","/app.jar"]
