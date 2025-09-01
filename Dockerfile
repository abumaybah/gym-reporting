FROM public.ecr.aws/docker/library/openjdk:17-slim
WORKDIR /app
COPY target/gym-reporting-app-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]