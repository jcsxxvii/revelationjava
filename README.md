# God's Revelation

A course website written in Java. It uses only the standard Java library.

## Files
- src/site/SiteConfig.java: project name and video
- src/site/*Page.java: one file per page
- public/: styles and the reflection form script
- Dockerfile: used by the hosting service

## Run on your computer (Java 21)
    javac -encoding UTF-8 -d out src/site/*.java
    java -cp out site.Main

Then open http://localhost:8080

## Publish
1. Upload everything in this folder to a GitHub repository, keeping the folders.
2. Sign in to render.com with GitHub.
3. Choose New, then Web Service, and select the repository.
4. Set Language to Docker and Instance Type to Free.
5. Select Deploy Web Service.
