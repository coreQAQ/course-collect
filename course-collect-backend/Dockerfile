FROM openjdk:8-jre

WORKDIR /app

COPY target/*.jar app.jar

ENTRYPOINT ["sh","-c","java -jar app.jar --spring.profiles.active=prod"]