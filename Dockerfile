FROM eclipse-temurin:17-jdk
WORKDIR /app
COPY src/main/java ./src
RUN mkdir -p out && find src -name "*.java" > sources.txt && javac -encoding UTF-8 -d out @sources.txt
CMD ["java", "-cp", "out", "io.github.yizhao19.agent.example.Demo"]
