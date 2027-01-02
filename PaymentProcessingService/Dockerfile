FROM maven:3.9-eclipse-temurin-17
WORKDIR /build
COPY CoreEntities CoreEntities
COPY PaymentProcessingService PaymentProcessingService
RUN mvn -q -f CoreEntities/pom.xml install -DskipTests
RUN mvn -q -f PaymentProcessingService/pom.xml package -DskipTests
RUN cp PaymentProcessingService/target/*.jar /paymentprocessingapp.jar
ENTRYPOINT ["java","-jar","/paymentprocessingapp.jar"]