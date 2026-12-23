FROM --platform=$BUILDPLATFORM eclipse-temurin:25-jdk-noble AS build

WORKDIR /builder

COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN ./mvnw dependency:go-offline -B

COPY src/ src/
RUN ./mvnw package -DskipTests -B

RUN cp target/*.jar application.jar \
    && java -Djarmode=tools -jar application.jar extract --layers --destination extracted


FROM eclipse-temurin:25-jre-noble

RUN groupadd --system app && useradd --system --gid app --no-create-home app
WORKDIR /app

COPY --from=build /builder/extracted/dependencies/ ./
COPY --from=build /builder/extracted/spring-boot-loader/ ./
COPY --from=build /builder/extracted/snapshot-dependencies/ ./
COPY --from=build /builder/extracted/application/ ./

USER app

EXPOSE 8080

ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75.0", "-jar", "application.jar"]