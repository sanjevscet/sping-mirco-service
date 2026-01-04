FROM eclipse-temurin:17-jre

WORKDIR /app

COPY target/eureka-service-1.0.0.jar app.jar

EXPOSE 14000

ENTRYPOINT ["java", "-jar", "app.jar"]
