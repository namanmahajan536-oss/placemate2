package util;

import java.util.UUID;

/** Generates readable IDs with a UUID suffix to avoid counter collisions after restart. */
public final class IdGenerator {
    private IdGenerator() { }
    public static String nextId(String prefix) {
        if (prefix == null || !prefix.matches("[A-Z]{2,5}")) throw new IllegalArgumentException("Invalid ID prefix.");
        return prefix + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
