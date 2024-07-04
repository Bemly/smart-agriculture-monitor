FROM eclipse-temurin:8-jre

WORKDIR /app
COPY backend/iot-service-parent/iot-web-server/target/iot-web-server-1.0-SNAPSHOT.jar /app/iot-web.jar
COPY backend/iot-service-parent/message-center-server/target/message-center-server-1.0-SNAPSHOT.jar /app/message-center.jar
COPY backend/iot-service-parent/greenhouse-system/target/greenhouse-system-1.0-SNAPSHOT.jar /app/greenhouse.jar
ENTRYPOINT ["java", "-jar"]
