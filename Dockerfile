FROM eclipse-temurin:25-jdk AS build
WORKDIR /build
COPY server/*.java .
RUN javac -d classes *.java

FROM eclipse-temurin:25-jre
RUN useradd --system --no-create-home chat
WORKDIR /app
COPY --from=build /build/classes ./classes
USER chat
EXPOSE 6967
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-cp", "classes", "ChatServer", "6967", "students.csv"]
