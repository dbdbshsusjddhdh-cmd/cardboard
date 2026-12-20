package org.cardboardpowered.impl.util;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.bukkit.Bukkit;

/** Prints exception causes as plain log lines (some hosts strip stack traces). Each distinct failure is printed in full only once. */
public final class PlainTrace {
    private static final Set<String> SEEN = ConcurrentHashMap.newKeySet();

    private PlainTrace() {}

    public static void log(String context, Throwable throwable) {
        if (throwable == null) return;
        StackTraceElement[] top = throwable.getStackTrace();
        String key = context + "|" + throwable.getClass().getName() + "|" + (top.length > 0 ? top[0] : "");
        if (!SEEN.add(key)) return;
        Bukkit.getLogger().severe("[Cardboard] " + context);
        int depth = 0;
        for (Throwable t = throwable; t != null && depth < 6; t = t.getCause(), depth++) {
            Bukkit.getLogger().severe((depth == 0 ? "  Cause: " : "  Caused by: ") + t);
            StackTraceElement[] frames = t.getStackTrace();
            for (int i = 0; i < Math.min(frames.length, 25); i++)
                Bukkit.getLogger().severe("    at " + frames[i]);
            if (t.getCause() == t) break;
        }
    }
}
