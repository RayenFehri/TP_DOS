FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q dependency:go-offline
COPY src ./src
RUN mvn -q package -DskipTests dependency:copy-dependencies -DincludeScope=runtime -DoutputDirectory=target/lib

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/carnet-sante-soap-1.0.0.jar app.jar
COPY --from=build /app/target/lib ./lib
EXPOSE 8003
CMD ["java", "-cp", "app.jar:lib/*", "tn.idl.sante.Main"]
