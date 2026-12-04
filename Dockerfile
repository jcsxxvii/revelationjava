# Build the Java code
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app
COPY src ./src
RUN javac -encoding UTF-8 -d out src/site/*.java

# Run the website
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/out ./out
COPY public ./public
CMD ["java", "-Xmx256m", "-cp", "out", "site.Main"]
