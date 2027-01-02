FROM maven:3.9-eclipse-temurin-17
WORKDIR /build
COPY CoreEntities CoreEntities
COPY ProductService ProductService
RUN mvn -q -f CoreEntitites/pom.xml install -DskipTests
RUN mvn -q -f ProductService/pom.xml package -DskipTests
RUN cp ProductService/target/*.jar /productapp.jar
ENTRYPOINT ["java","-jar","/productapp.jar"]