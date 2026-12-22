package org.xaltar.xaloptimizer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;
import org.xaltar.xaloptimizer.feature.TranslationTemplateCache;

class TranslationTemplateCacheTest {
    @Test
    void hitsOnlyForSameLanguageKeyAndFallback() {
        TranslationTemplateCache cache = new TranslationTemplateCache(64);
        Object language = new Object();
        Object parts = new Object();
        cache.put(language, "item.minecraft.stone", null, parts);
        assertEquals(parts, cache.get(language, "item.minecraft.stone", null));
        assertNull(cache.get(new Object(), "item.minecraft.stone", null));
        assertNull(cache.get(language, "item.minecraft.dirt", null));
        assertNull(cache.get(language, "item.minecraft.stone", "Stone"));
        cache.put(language, "key.with.fallback", "Fallback", parts);
        assertEquals(parts, cache.get(language, "key.with.fallback", "Fallback"));
        assertNull(cache.get(language, "key.with.fallback", null));
    }

    @Test
    void clearEmptiesCache() {
        TranslationTemplateCache cache = new TranslationTemplateCache(16);
        Object language = new Object();
        cache.put(language, "k", null, new Object());
        cache.clear();
        assertNull(cache.get(language, "k", null));
    }
}
