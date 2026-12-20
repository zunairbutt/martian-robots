FROM eclipse-temurin:25-jdk AS build
WORKDIR /app
COPY . .
RUN ./gradlew --no-daemon build installDist

FROM eclipse-temurin:25-jre
COPY --from=build /app/build/install/martian-robots /opt/martian-robots
ENTRYPOINT ["/opt/martian-robots/bin/martian-robots"]
