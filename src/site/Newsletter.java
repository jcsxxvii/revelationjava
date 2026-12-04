package site;

import java.time.DayOfWeek;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.IsoFields;
import java.util.List;

// Weekly newsletter: subscribe with email confirmation, send every Monday, unsubscribe link in each email.
final class Newsletter {
    private record Word(String reference, String text, String question) {}

    // One entry is sent per week, in order.
    private static final List<Word> WORDS = List.of(
            new Word("Romans 1:20",
                    "Ever since the creation of the world, his invisible attributes of eternal power and divinity have been able to be understood and perceived in what he has made.",
                    "Where did you notice the world pointing beyond itself this week?"),
            new Word("Hebrews 1:1-2",
                    "In times past, God spoke in partial and various ways to our ancestors through the prophets; in these last days, he spoke to us through a son.",
                    "Who has spoken God's word to you in a way you could hear?"),
            new Word("John 1:14",
                    "And the Word became flesh and made his dwelling among us.",
                    "What does it mean that God made himself known in a person?"),
            new Word("2 Timothy 3:16",
                    "All scripture is inspired by God and is useful for teaching, for refutation, for correction, and for training in righteousness.",
                    "Which passage has corrected or taught you recently?"),
            new Word("Genesis 1:27",
                    "God created mankind in his image; in the image of God he created them; male and female he created them.",
                    "Whose dignity are you tempted to overlook?"),
            new Word("Acts 2:44-45",
                    "All who believed were together and had all things in common; they would sell their property and possessions and divide them among all according to each one's need.",
                    "What can you share this week, and with whom?"),
            new Word("Matthew 25:40",
                    "Amen, I say to you, whatever you did for one of these least brothers of mine, you did for me.",
                    "Who is the least brother or sister near you right now?"));

    private static final ZoneId ZONE = ZoneId.of("Asia/Manila");
    private static final RateLimiter PER_IP = new RateLimiter(5, 3_600_000L);
    private static final RateLimiter PER_EMAIL = new RateLimiter(3, 86_400_000L);

    private Newsletter() {}

    // Sends a confirmation link. Returns false when limited or when the email could not be sent.
    static boolean subscribe(String email, String ip) {
        if (!PER_IP.allow(ip) || !PER_EMAIL.allow(email)) {
            return false;
        }
        Store.Subscriber existing = Store.findSubscriber(email);
        if (existing != null && existing.confirmed()) {
            return true;
        }
        Store.Subscriber s = existing != null ? existing : Store.addSubscriber(email);
        String link = SiteConfig.SITE_URL + "/newsletter/confirm?token=" + s.token();
        String text = "Confirm your subscription to the Weekly Word:\n" + link
                + "\n\nIf you did not ask for this, ignore this email and nothing will be sent.";
        String html = "<p>Confirm your subscription to the Weekly Word:</p><p><a href=\"" + link + "\">Confirm subscription</a></p>"
                + "<p>If you did not ask for this, ignore this email and nothing will be sent.</p>";
        return Mailer.send(email, "Confirm your subscription", text, html);
    }

    static boolean confirm(String token) {
        return Store.confirmSubscriber(token);
    }

    static boolean unsubscribe(String token) {
        return Store.removeSubscriber(token);
    }

    // Runs on a timer. Sends once per week, on Monday from 8:00 Manila time.
    static void sendIfDue() {
        try {
            ZonedDateTime now = ZonedDateTime.now(ZONE);
            if (now.getDayOfWeek() != DayOfWeek.MONDAY || now.getHour() < 8) {
                return;
            }
            int week = now.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR);
            String key = now.get(IsoFields.WEEK_BASED_YEAR) + "-W" + week;
            if (key.equals(Store.lastSentWeek())) {
                return;
            }
            Store.saveSentWeek(key);

            Word word = WORDS.get(week % WORDS.size());
            for (Store.Subscriber s : Store.confirmedSubscribers()) {
                String stop = SiteConfig.SITE_URL + "/newsletter/unsubscribe?token=" + s.token();
                String text = word.reference() + "\n\n" + word.text() + "\n\n" + word.question()
                        + "\n\nRead more: " + SiteConfig.SITE_URL + "/scripture\nUnsubscribe: " + stop;
                String html = "<p><strong>" + Layout.escape(word.reference()) + "</strong></p>"
                        + "<blockquote>" + Layout.escape(word.text()) + "</blockquote>"
                        + "<p>" + Layout.escape(word.question()) + "</p>"
                        + "<p><a href=\"" + SiteConfig.SITE_URL + "/scripture\">Read more on the site</a></p>"
                        + "<p><a href=\"" + stop + "\">Unsubscribe</a></p>";
                Mailer.send(s.email(), "Weekly Word: " + word.reference(), text, html);
            }
        } catch (RuntimeException e) {
            System.err.println("Weekly send failed: " + e);
        }
    }
}
