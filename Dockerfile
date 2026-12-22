# сборка приложения
from maven:3.9-eclipse-temurin-21 as build
workdir /build
copy pom.xml .
copy src ./src
run mvn -B package -DskipTests

# запуск
from eclipse-temurin:21-jre
workdir /app
copy --from=build /build/target/*.jar app.jar
expose 8080
entrypoint ["java", "-jar", "app.jar"]