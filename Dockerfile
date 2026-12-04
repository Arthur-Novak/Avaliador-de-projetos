FROM maven:3.9-eclipse-temurin-17
WORKDIR /app
COPY . .
RUN mvn package -DskipTests
CMD ["java", "-jar", "target/avaliador-de-projetos-0.0.1-SNAPSHOT.jar"]