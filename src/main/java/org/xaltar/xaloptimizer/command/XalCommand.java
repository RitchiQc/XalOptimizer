package org.xaltar.xaloptimizer.command;

import java.io.IOException;
import java.util.Locale;
import java.util.function.Consumer;
import org.xaltar.xallib.config.XalConfig;
import org.xaltar.xallib.feature.FeatureRegistry;

/** Handles the client-side {@code /xaloptimizer} command without touching the network. */
public final class XalCommand {
    public static final String NAME = "xaloptimizer";

    private XalCommand() {
    }

    /** Returns true when the raw command (without leading slash) targets XalOptimizer. */
    public static boolean matches(String command) {
        if (command == null) {
            return false;
        }
        String trimmed = command.trim();
        return trimmed.equals(NAME) || trimmed.startsWith(NAME + " ");
    }

    /**
     * Executes the command and reports feedback lines.
     *
     * @param command raw command without the leading slash
     * @param config configuration to read and toggle
     * @param registry feature registry updated live
     * @param feedback sink for feedback messages
     * @param openScreen callback for {@code /xaloptimizer open}
     */
    public static void execute(
            String command,
            XalConfig config,
            FeatureRegistry registry,
            Consumer<String> feedback,
            Runnable openScreen) {
        if (command == null || config == null || registry == null) {
            return;
        }
        String[] parts = command.trim().split("\\s+");
        String action = parts.length > 1 ? parts[1].toLowerCase(Locale.ROOT) : "list";
        switch (action) {
            case "list", "status" -> feedback.accept(list(config, registry));
            case "open" -> {
                if (openScreen != null) {
                    openScreen.run();
                }
            }
            case "toggle", "on", "off" -> {
                if (parts.length < 3) {
                    feedback.accept("Usage: /xaloptimizer " + action + " <feature>");
                    return;
                }
                set(action, parts[2], config, registry, feedback);
            }
            default -> feedback.accept("Usage: /xaloptimizer <list|open|toggle|on|off> [feature]");
        }
    }

    private static String list(XalConfig config, FeatureRegistry registry) {
        StringBuilder builder = new StringBuilder("XalOptimizer:");
        boolean first = true;
        for (String key : registry.keys()) {
            if (!config.keys().contains(key)) {
                continue;
            }
            builder.append(first ? " " : ", ")
                    .append(key)
                    .append('=')
                    .append(config.getBoolean(key) ? "ON" : "OFF");
            first = false;
        }
        return first ? "XalOptimizer: no features" : builder.toString();
    }

    private static void set(
            String action,
            String rawKey,
            XalConfig config,
            FeatureRegistry registry,
            Consumer<String> feedback) {
        String key = null;
        for (String candidate : registry.keys()) {
            if (candidate.equalsIgnoreCase(rawKey)) {
                key = candidate;
                break;
            }
        }
        if (key == null || !config.keys().contains(key)) {
            feedback.accept("Unknown feature: " + rawKey);
            return;
        }
        boolean current = config.getBoolean(key);
        boolean next = action.equals("toggle") ? !current : action.equals("on");
        if (next == current) {
            feedback.accept(key + " is already " + (next ? "ON" : "OFF"));
            return;
        }
        config.set(key, next);
        try {
            config.save();
        } catch (IOException error) {
            feedback.accept("Saved in memory only: " + error.getMessage());
        }
        if (next) {
            registry.enable(key);
        } else {
            registry.disable(key);
        }
        feedback.accept(key + " -> " + (next ? "ON" : "OFF"));
    }
}
