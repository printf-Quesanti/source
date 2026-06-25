FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

# 复制打包好的JAR
COPY target/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
