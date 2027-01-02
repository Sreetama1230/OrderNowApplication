FROM maven:3.9-eclipse-temurin-17
WORKDIR /build
COPY CoreEntities CoreEntities
COPY APIGateway APIGateway
RUN mvn -q -f CoreEntities/pom.xml install -DskipTests
RUN mvn -q -f APIGateway/pom.xml package -DskipTests
RUN cp APIGateway/target/*.jar /apigatewayapp.jar
ENTRYPOINT ["java","-jar","/apigatewayapp.jar"]