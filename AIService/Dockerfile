FROM maven-3.9-eclipse-temurin-17
WORKDIR /build
COPY CoreEntities CoreEntities
COPY AIService AIService
RUN mvn -q -f CoreEntities/pom.xml install -DskipTests
RUN mvn -q -f AIService/pom.xml package -DskipTests
RUN cp AIService/target/*.jar /aiapp.jar
ENTRYPOINT ["java","-jar","/aiapp.jar"]