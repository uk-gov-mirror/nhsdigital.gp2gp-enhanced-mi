FROM eclipse-temurin:25-jdk-noble

RUN apt-get update && apt-get upgrade -y && \
    rm -rf /var/lib/apt/lists/*

RUN mkdir /home/spring

USER ubuntu
COPY build/libs/*.jar app.jar
ENTRYPOINT ["java","-jar","/app.jar"]
