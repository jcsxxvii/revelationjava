package site;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

// Saves reflections and newsletter subscribers in plain text files.
// One line per record, fields separated by tabs.
final class Store {
    static final int MAX_REFLECTIONS = 50;

    record Reflection(String id, String email, long time, String author, String passage, String response) {}
    record Subscriber(String email, boolean confirmed, String token) {}

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final List<Reflection> reflections = new ArrayList<>();
    private static final List<Subscriber> subscribers = new ArrayList<>();
    private static Path dir;

    private Store() {}

    static synchronized void init() throws IOException {
        dir = Path.of(SiteConfig.DATA_DIR);
        Files.createDirectories(dir);

        for (String line : readLines("reflections.tsv")) {
            String[] f = line.split("\t", -1);
            if (f.length == 6) {
                reflections.add(new Reflection(f[0], dec(f[1]), Long.parseLong(f[2]), dec(f[3]), dec(f[4]), dec(f[5])));
            }
        }
        for (String line : readLines("subscribers.tsv")) {
            String[] f = line.split("\t", -1);
            if (f.length == 3) {
                subscribers.add(new Subscriber(dec(f[0]), f[1].equals("1"), f[2]));
            }
        }
    }

    // Reflections

    static synchronized List<Reflection> reflectionsFor(String email) {
        List<Reflection> mine = new ArrayList<>();
        for (Reflection r : reflections) {
            if (r.email().equals(email)) {
                mine.add(0, r);
            }
        }
        return mine;
    }

    // Returns false when the person has reached the limit.
    static synchronized boolean addReflection(String email, String author, String passage, String response) {
        if (reflectionsFor(email).size() >= MAX_REFLECTIONS) {
            return false;
        }
        reflections.add(new Reflection(newToken(9), email, System.currentTimeMillis(), author, passage, response));
        saveReflections();
        return true;
    }

    static synchronized void deleteReflection(String email, String id) {
        if (reflections.removeIf(r -> r.id().equals(id) && r.email().equals(email))) {
            saveReflections();
        }
    }

    private static void saveReflections() {
        List<String> lines = new ArrayList<>();
        for (Reflection r : reflections) {
            lines.add(String.join("\t", r.id(), enc(r.email()), String.valueOf(r.time()),
                    enc(r.author()), enc(r.passage()), enc(r.response())));
        }
        writeLines("reflections.tsv", lines);
    }

    // Subscribers

    static synchronized Subscriber findSubscriber(String email) {
        for (Subscriber s : subscribers) {
            if (s.email().equals(email)) {
                return s;
            }
        }
        return null;
    }

    static synchronized Subscriber addSubscriber(String email) {
        Subscriber s = new Subscriber(email, false, newToken(24));
        subscribers.add(s);
        saveSubscribers();
        return s;
    }

    static synchronized boolean confirmSubscriber(String token) {
        for (int i = 0; i < subscribers.size(); i++) {
            Subscriber s = subscribers.get(i);
            if (s.token().equals(token)) {
                subscribers.set(i, new Subscriber(s.email(), true, s.token()));
                saveSubscribers();
                return true;
            }
        }
        return false;
    }

    static synchronized boolean removeSubscriber(String token) {
        boolean removed = subscribers.removeIf(s -> s.token().equals(token));
        if (removed) {
            saveSubscribers();
        }
        return removed;
    }

    static synchronized List<Subscriber> confirmedSubscribers() {
        List<Subscriber> list = new ArrayList<>();
        for (Subscriber s : subscribers) {
            if (s.confirmed()) {
                list.add(s);
            }
        }
        return list;
    }

    private static void saveSubscribers() {
        List<String> lines = new ArrayList<>();
        for (Subscriber s : subscribers) {
            lines.add(String.join("\t", enc(s.email()), s.confirmed() ? "1" : "0", s.token()));
        }
        writeLines("subscribers.tsv", lines);
    }

    // The week of the last newsletter that was sent, for example 2026-W50.
    static synchronized String lastSentWeek() {
        List<String> lines = readLines("newsletter.txt");
        return lines.isEmpty() ? "" : lines.get(0).trim();
    }

    static synchronized void saveSentWeek(String week) {
        writeLines("newsletter.txt", List.of(week));
    }

    // File helpers

    private static List<String> readLines(String name) {
        Path file = dir.resolve(name);
        try {
            return Files.exists(file) ? Files.readAllLines(file, StandardCharsets.UTF_8) : List.of();
        } catch (IOException e) {
            System.err.println("Could not read " + name + ": " + e.getMessage());
            return List.of();
        }
    }

    // Writes to a temporary file first so a crash cannot leave a half-written file.
    private static void writeLines(String name, List<String> lines) {
        try {
            Path temp = dir.resolve(name + ".tmp");
            Files.write(temp, lines, StandardCharsets.UTF_8);
            Files.move(temp, dir.resolve(name), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            System.err.println("Could not save " + name + ": " + e.getMessage());
        }
    }

    private static String newToken(int bytes) {
        byte[] raw = new byte[bytes];
        RANDOM.nextBytes(raw);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(raw);
    }

    // Escapes tabs and line breaks so each record stays on one line.
    private static String enc(String text) {
        StringBuilder out = new StringBuilder();
        for (char c : text.toCharArray()) {
            switch (c) {
                case '\\' -> out.append("\\\\");
                case '\t' -> out.append("\\t");
                case '\n' -> out.append("\\n");
                case '\r' -> { }
                default -> out.append(c);
            }
        }
        return out.toString();
    }

    private static String dec(String text) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '\\' && i + 1 < text.length()) {
                char next = text.charAt(++i);
                out.append(next == 'n' ? '\n' : next == 't' ? '\t' : next);
            } else {
                out.append(c);
            }
        }
        return out.toString();
    }
}
