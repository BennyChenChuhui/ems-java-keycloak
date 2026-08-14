FROM registry.access.redhat.com/ubi8/openjdk-17:1.20

COPY target/com.education.1.0-SNAPSHOT.jar /deployments/app.jar

EXPOSE 8080

ENV JAVA_APP_JAR="/deployments/app.jar"
