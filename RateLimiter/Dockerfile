FROM maven:3.9-eclipse-temurin-17
WORKDIR /build
COPY CoreEntities CoreEntities
COPY RateLimiter RateLimiter
RUN mvn -q -f CoreEntities/pom.xml install -DskipTests
RUN mvn -q -f RateLimiter/pom.xml package -DskipTests
RUN cp RateLimiter/target/*.jar /ratelimiterapp.jar
ENTRYPOINT ["java","-jar","/ratelimiterapp.jar"]