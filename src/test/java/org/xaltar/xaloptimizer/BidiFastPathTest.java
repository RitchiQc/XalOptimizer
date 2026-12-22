package org.xaltar.xaloptimizer;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.xaltar.xaloptimizer.feature.BidiFastPath;

class BidiFastPathTest {
    @Test
    void acceptsLeftToRightText() {
        assertFalse(BidiFastPath.requiresBidi("Hello world"));
        assertFalse(BidiFastPath.requiresBidi("FPS: 240 | XYZ: 12 64 -30"));
        assertFalse(BidiFastPath.requiresBidi("éàüöç ñ"));
        assertFalse(BidiFastPath.requiresBidi("日本語のテキスト"));
        assertFalse(BidiFastPath.requiresBidi(""));
        assertFalse(BidiFastPath.requiresBidi(null));
    }

    @Test
    void rejectsRightToLeftAndBidiControls() {
        assertTrue(BidiFastPath.requiresBidi("\u0645\u0631\u062d\u0628\u0627"));
        assertTrue(BidiFastPath.requiresBidi("\u05e9\u05dc\u05d5\u05dd"));
        assertTrue(BidiFastPath.requiresBidi("abc\u200fdef"));
        assertTrue(BidiFastPath.requiresBidi("abc\u202edef"));
        assertTrue(BidiFastPath.requiresBidi("abc\u2066def"));
        assertTrue(BidiFastPath.requiresBidi("\ud83d\ude00"));
        assertTrue(BidiFastPath.requiresBidi("\ufb1d"));
        assertTrue(BidiFastPath.requiresBidi("\ufe70"));
    }
}
