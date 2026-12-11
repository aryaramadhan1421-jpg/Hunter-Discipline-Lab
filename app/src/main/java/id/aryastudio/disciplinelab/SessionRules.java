package id.aryastudio.disciplinelab;

import java.util.Set;

final class SessionRules {
    static long durationMs(int minutes) {
        if (minutes != 1 && minutes != 5 && minutes != 25) throw new IllegalArgumentException("Unsupported duration");
        return minutes * 60_000L;
    }
    static boolean shouldSeal(boolean active, boolean unlocked, boolean authorized,
                              String foreground, Set<String> selected, Set<String> protectedApps) {
        return active && unlocked && authorized && foreground != null
            && selected.contains(foreground) && !protectedApps.contains(foreground);
    }
    static long remaining(long deadline, long now) { return Math.max(0, deadline - now); }
}
