FROM maven:3.9-eclipse-temurin-17
WORKDIR /build
COPY CoreEntities CoreEntities
COPY NotificationService NotificationService
RUN mvn -q -f CoreEntities/pom.xml install -DskipTests
RUN mvn -q -f NotificationService/pom.xml package -DskipTests
RUN cp -q NotificationService/target/*.jar /notificationapp.jar
ENTRYPOINT ["java","-jar","/notificationapp.jar"]