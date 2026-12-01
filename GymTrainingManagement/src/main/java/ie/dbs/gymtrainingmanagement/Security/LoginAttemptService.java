package ie.dbs.gymtrainingmanagement.Security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Brute-force protection. Counts failed sign-ins in memory and blocks further
 * attempts for a while:
 *  - 5 failures for the same user name from the same IP address, or
 *  - 30 failures from one IP address (any user name).
 * The counters live in memory, so they reset when the application restarts.
 */
@Service
public class LoginAttemptService {

    private static final Logger log = LoggerFactory.getLogger(LoginAttemptService.class);

    static final int MAX_FAILURES_PER_ACCOUNT = 5;
    static final int MAX_FAILURES_PER_IP = 30;
    static final Duration WINDOW = Duration.ofMinutes(15);

    private record Window(int count, Instant start) {
        boolean expired(Instant now) {
            return start.plus(WINDOW).isBefore(now);
        }
    }

    private final ConcurrentMap<String, Window> failures = new ConcurrentHashMap<>();

    public boolean isBlocked(String ip, String username) {
        return count(ipKey(ip)) >= MAX_FAILURES_PER_IP
                || count(accountKey(ip, username)) >= MAX_FAILURES_PER_ACCOUNT;
    }

    public void recordFailure(String ip, String username) {
        Instant now = Instant.now();
        failures.values().removeIf(w -> w.expired(now));
        increment(ipKey(ip), now);
        increment(accountKey(ip, username), now);
        log.warn("Failed sign-in from {} for user '{}'", ip, printable(username));
    }

    public void recordSuccess(String ip, String username) {
        failures.remove(accountKey(ip, username));
        log.info("Successful sign-in from {} for user '{}'", ip, printable(username));
    }

    private int count(String key) {
        Window w = failures.get(key);
        return (w == null || w.expired(Instant.now())) ? 0 : w.count();
    }

    private void increment(String key, Instant now) {
        failures.compute(key, (k, w) ->
                (w == null || w.expired(now)) ? new Window(1, now) : new Window(w.count() + 1, w.start()));
    }

    private static String ipKey(String ip) {
        return "ip:" + ip;
    }

    private static String accountKey(String ip, String username) {
        return "acc:" + ip + "|" + normalise(username);
    }

    private static String normalise(String username) {
        String n = username == null ? "" : username.trim().toLowerCase(Locale.ROOT);
        return n.length() > 100 ? n.substring(0, 100) : n;
    }

    /** Keeps log lines readable and stops a typed user name from forging log entries. */
    private static String printable(String username) {
        return normalise(username).replaceAll("[^\\p{L}\\p{N}._@+-]", "?");
    }
}
