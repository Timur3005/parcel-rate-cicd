FROM maven:3.9.13-eclipse-temurin-21-noble AS build
WORKDIR /workspace
COPY pom.xml ./
COPY src ./src
RUN mvn -B --no-transfer-progress verify

FROM eclipse-temurin:21-jre-noble
WORKDIR /app
COPY --from=build /workspace/target/parcel-rate.jar ./parcel-rate.jar
USER 10001:10001
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/parcel-rate.jar"]
