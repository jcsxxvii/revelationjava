# God's Revelation

A course website written in Java. It uses only the standard Java library.

## Files
- src/site/SiteConfig.java: project name, video, Mailgun settings
- src/site/Main.java: web server, routes, security headers
- src/site/Auth.java: email codes and sign-in sessions
- src/site/Mailer.java: sends email through Mailgun
- src/site/Newsletter.java: subscribe, confirm, weekly send
- src/site/Store.java: saves reflections and subscribers in data/
- src/site/*Page.java: one file per page
- public/: styles and form script
- Dockerfile: used by the hosting service

## Run on your computer (Java 21)
    javac -encoding UTF-8 -d out src/site/*.java
    java -cp out site.Main

Open http://localhost:8080. Without a Mailgun key, sign-in codes and
confirmation links are printed in the terminal instead of emailed.

## Mailgun setup
1. Create a Mailgun account and add your sending domain.
2. Add the DNS records Mailgun shows you (SPF, DKIM and the tracking record) at your domain host, then wait until Mailgun marks the domain as verified.
3. Copy your API key (or a sending key) from Mailgun when it is created. It is shown only once.
4. Copy `.env.example` to a new file named `.env` in the project folder and fill it in:

        MAILGUN_API_KEY=your key
        MAILGUN_DOMAIN=your domain
        SITE_URL=http://localhost:8080

5. Start the site. The terminal says "Mailgun is configured."

The `.env` file is ignored by git, so it is never uploaded. A Mailgun sandbox
domain only sends to addresses listed as authorized recipients.

On Render, add the same names and values under Environment, or upload `.env`
as a Secret File. Set SITE_URL to your Render address.

## How it works
- Sign in: enter an email, receive a six digit code, enter it. Codes expire after 10 minutes, work once and allow 5 guesses. A new code can be requested once a minute, up to 5 an hour per address.
- Reflections are saved on the server under the signed-in email, so each person sees only their own.
- Weekly Word: the footer form sends a confirmation link. Confirmed subscribers get one verse every Monday from 8:00 Manila time. Every email has an unsubscribe link.

## Saved data
Reflections and subscribers are written to the data/ folder. On Render's free
plan the disk is erased on every deploy and restart. Add a persistent disk
mounted at /app/data (paid plan) or the data will reset.

## Publish
1. Upload everything in this folder to a GitHub repository, keeping the folders.
2. Sign in to render.com with GitHub.
3. Choose New, then Web Service, and select the repository.
4. Set Language to Docker.
5. Add the environment variables from the table above.
6. Select Deploy Web Service.
