package org.xaltar.xaloptimizer.feature;

/**
 * Détection pure des caractères imposant le réordonnancement bidi (ICU).
 * Conservateur : tout caractère de droite à gauche, de contrôle bidi ou d'une
 * paire de substitution (plans astraux) renvoie au chemin vanilla.
 */
public final class BidiFastPath {
    private BidiFastPath() {
    }

    /** {@code true} si le texte contient un caractère nécessitant le chemin bidi vanilla. */
    public static boolean requiresBidi(CharSequence text) {
        if (text == null) {
            return false;
        }
        for (int i = 0, length = text.length(); i < length; i++) {
            if (requiresBidi(text.charAt(i))) {
                return true;
            }
        }
        return false;
    }

    /** {@code true} si le caractère impose le chemin bidi vanilla. */
    public static boolean requiresBidi(char c) {
        if (c < 0x0590) {
            return false;
        }
        if (c <= 0x08FF) {
            return true;
        }
        if (c >= 0x200E && c <= 0x200F) {
            return true;
        }
        if (c >= 0x202A && c <= 0x202E) {
            return true;
        }
        if (c >= 0x2066 && c <= 0x2069) {
            return true;
        }
        if (c >= 0xD800 && c <= 0xDFFF) {
            return true;
        }
        if (c >= 0xFB1D && c <= 0xFDFF) {
            return true;
        }
        return c >= 0xFE70 && c <= 0xFEFF;
    }
}
