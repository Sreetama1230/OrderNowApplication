FROM maven:3.9-eclipse-temurin-17
WORKDIR /build
COPY CoreEntities CoreEntities
COPY AuthService AuthService
RUN mvn -q -f CoreEntities/pom.xml install -DskipTests
RUN mvn -q -f AuthService/pom.xml package -DskipTests
RUN cp AuthService/target/*.jar /authapp.jar
ENTRYPOINT ["java", "-jar", "/authapp.jar"]
