package site;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Allows a fixed number of actions per key within a time window.
final class RateLimiter {
    private static final List<RateLimiter> ALL = new ArrayList<>();

    private final int max;
    private final long windowMs;
    private final Map<String, ArrayDeque<Long>> hits = new HashMap<>();

    RateLimiter(int max, long windowMs) {
        this.max = max;
        this.windowMs = windowMs;
        synchronized (ALL) {
            ALL.add(this);
        }
    }

    synchronized boolean allow(String key) {
        long now = System.currentTimeMillis();
        ArrayDeque<Long> times = hits.computeIfAbsent(key, k -> new ArrayDeque<>());
        while (!times.isEmpty() && now - times.peekFirst() > windowMs) {
            times.pollFirst();
        }
        if (times.size() >= max) {
            return false;
        }
        times.addLast(now);
        return true;
    }

    private synchronized void sweep() {
        long now = System.currentTimeMillis();
        hits.values().removeIf(times -> {
            while (!times.isEmpty() && now - times.peekFirst() > windowMs) {
                times.pollFirst();
            }
            return times.isEmpty();
        });
    }

    // Frees memory used by keys that have gone quiet.
    static void sweepAll() {
        synchronized (ALL) {
            ALL.forEach(RateLimiter::sweep);
        }
    }
}
