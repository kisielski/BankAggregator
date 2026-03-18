FROM eclipse-temurin:21-jdk-jammy AS build
WORKDIR /app
COPY . .

RUN chmod +x ./gradlew

RUN ./gradlew build --no-daemon -x test

FROM eclipse-temurin:21-jre-jammy
EXPOSE 8080
EXPOSE 5005

RUN useradd -ms /bin/bash springuser
USER springuser

WORKDIR /app
COPY --from=build /app/build/libs/*.jar app.jar

ENV SPRING_DATA_MONGODB_URI=mongodb://admin:password@mongodb:27017/bank_db?authSource=admin

ENTRYPOINT ["java", "-Djava.security.egd=file:/dev/./urandom", "-agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=*:5005", "-jar", "app.jar"]