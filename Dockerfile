FROM openjdk:28-ea-oraclelinux10
COPY target/demo-app.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]