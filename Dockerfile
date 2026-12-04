# Build the Java code
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app
COPY src ./src
RUN javac -encoding UTF-8 -d out src/site/*.java

# Run the website as a normal user, not root
FROM eclipse-temurin:21-jre
WORKDIR /app
RUN useradd --system --no-create-home app && mkdir data && chown app data
COPY --from=build /app/out ./out
COPY public ./public
USER app
CMD ["java", "-Xmx256m", "-cp", "out", "site.Main"]
