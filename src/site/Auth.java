package site;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// Email verification codes and sign-in sessions.
final class Auth {
    enum Sent { OK, WAIT, LIMITED, FAILED }

    private static final long CODE_LIFETIME_MS = 10 * 60_000L;
    private static final long RESEND_WAIT_MS = 60_000L;
    private static final long SESSION_LIFETIME_MS = 7 * 24 * 3_600_000L;
    private static final int MAX_GUESSES = 5;

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final byte[] SECRET = new byte[32];

    private static final Map<String, Pending> PENDING = new HashMap<>();
    private static final Map<String, Session> SESSIONS = new ConcurrentHashMap<>();

    // Codes sent per address and per visitor, and wrong guesses per visitor.
    private static final RateLimiter SEND_PER_EMAIL = new RateLimiter(5, 3_600_000L);
    private static final RateLimiter SEND_PER_IP = new RateLimiter(15, 3_600_000L);
    private static final RateLimiter GUESS_PER_IP = new RateLimiter(30, 600_000L);

    private static final class Pending {
        final String hash;
        final long expires;
        final long sentAt;
        int guesses;

        Pending(String hash, long expires, long sentAt) {
            this.hash = hash;
            this.expires = expires;
            this.sentAt = sentAt;
        }
    }

    private record Session(String email, long expires) {}

    static {
        RANDOM.nextBytes(SECRET);
    }

    private Auth() {}

    // Creates a six digit code, keeps only its hash, and emails it.
    static Sent requestCode(String email, String ip) {
        String code;
        synchronized (PENDING) {
            long now = System.currentTimeMillis();
            Pending existing = PENDING.get(email);
            if (existing != null && now - existing.sentAt < RESEND_WAIT_MS) {
                return Sent.WAIT;
            }
            if (!SEND_PER_IP.allow(ip) || !SEND_PER_EMAIL.allow(email)) {
                return Sent.LIMITED;
            }
            code = String.format("%06d", RANDOM.nextInt(1_000_000));
            PENDING.put(email, new Pending(sign(email, code), now + CODE_LIFETIME_MS, now));
        }

        String text = "Your verification code is " + code + ".\n\n"
                + "It expires in 10 minutes. If you did not ask for it, you can ignore this email.";
        String html = "<p>Your verification code is</p><p style=\"font-size:28px;letter-spacing:4px;color:#4d3423\"><strong>"
                + code + "</strong></p><p>It expires in 10 minutes. If you did not ask for it, you can ignore this email.</p>";

        if (!Mailer.send(email, "Your verification code", text, html)) {
            synchronized (PENDING) {
                PENDING.remove(email);
            }
            return Sent.FAILED;
        }
        return Sent.OK;
    }

    // Each code works once, expires, and allows a few guesses only.
    static boolean verify(String email, String code, String ip) {
        if (!GUESS_PER_IP.allow(ip)) {
            return false;
        }
        synchronized (PENDING) {
            Pending p = PENDING.get(email);
            if (p == null || System.currentTimeMillis() > p.expires) {
                PENDING.remove(email);
                return false;
            }
            p.guesses++;
            if (p.guesses > MAX_GUESSES) {
                PENDING.remove(email);
                return false;
            }
            boolean match = code.matches("[0-9]{6}")
                    && MessageDigest.isEqual(p.hash.getBytes(StandardCharsets.UTF_8),
                                             sign(email, code).getBytes(StandardCharsets.UTF_8));
            if (match) {
                PENDING.remove(email);
            }
            return match;
        }
    }

    // Returns the session token to put in the cookie.
    static String startSession(String email) {
        byte[] raw = new byte[32];
        RANDOM.nextBytes(raw);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(raw);
        SESSIONS.put(sha256(token), new Session(email, System.currentTimeMillis() + SESSION_LIFETIME_MS));
        return token;
    }

    // Returns the signed-in email, or null.
    static String userFor(String token) {
        if (token == null || token.isEmpty()) {
            return null;
        }
        String key = sha256(token);
        Session s = SESSIONS.get(key);
        if (s == null) {
            return null;
        }
        if (System.currentTimeMillis() > s.expires()) {
            SESSIONS.remove(key);
            return null;
        }
        return s.email();
    }

    static void endSession(String token) {
        if (token != null) {
            SESSIONS.remove(sha256(token));
        }
    }

    static void sweep() {
        long now = System.currentTimeMillis();
        synchronized (PENDING) {
            PENDING.values().removeIf(p -> now > p.expires);
        }
        SESSIONS.values().removeIf(s -> now > s.expires());
    }

    private static String sign(String email, String code) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(SECRET, "HmacSHA256"));
            return HexFormat.of().formatHex(mac.doFinal((email + ":" + code).getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }

    private static String sha256(String text) {
        try {
            return HexFormat.of().formatHex(
                    MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }
}
