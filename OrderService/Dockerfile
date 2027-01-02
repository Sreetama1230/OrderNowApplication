FROM maven:3.9-eclipse-temurin-17
WORKDIR /build
COPY CoreEntities CoreEntities
COPY OrderService OrderService
RUN mvn -q -f CoreEntities/pom.xml install -DskipTests
RUN mvn -q -f OrderService/pom.xml package -DskipTests
RUN cp OrderService/target/*.jar /orderapp.jar
ENTRYPOINT ["java","-jar","/orderapp.jar"]
