package org.xaltar.xaloptimizer.feature;

/**
 * Cache des chaînes de comptage d'items (0 → 256). Vanilla appelle
 * {@code String.valueOf(stack.getCount())} pour chaque item affiché et à chaque
 * frame ; les petits compteurs reviennent sans cesse, on garde leurs chaînes.
 */
public final class CountStrings {
    private static final int MAX = 256;
    private static final String[] CACHE = new String[MAX + 1];

    private CountStrings() {
    }

    /** Équivalent de {@code String.valueOf(count)} avec cache pour les petites valeurs. */
    public static String of(int count) {
        if (count < 0 || count > MAX) {
            return Integer.toString(count);
        }
        String cached = CACHE[count];
        if (cached == null) {
            cached = Integer.toString(count);
            CACHE[count] = cached;
        }
        return cached;
    }
}
