package org.xaltar.xaloptimizer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.xaltar.xaloptimizer.feature.QuickPackIndex;

class QuickPackIndexTest {
    private ZipFile createZip(Path dir) throws IOException {
        Path zipPath = dir.resolve("pack.zip");
        List<String> names = List.of(
                "assets/b/textures/x.png",
                "assets/a/models/block.json",
                "assets/a/lang/en_us.json",
                "data/a/recipe.json",
                "assets/a/",
                "pack.mcmeta");
        try (ZipOutputStream out = new ZipOutputStream(Files.newOutputStream(zipPath))) {
            for (String name : names) {
                out.putNextEntry(new ZipEntry(name));
                if (!name.endsWith("/")) {
                    out.write(1);
                }
                out.closeEntry();
            }
        }
        return new ZipFile(zipPath.toFile());
    }

    @Test
    void returnsEntriesWithPrefixInNameOrder(@TempDir Path dir) throws IOException {
        try (ZipFile zip = createZip(dir)) {
            QuickPackIndex index = QuickPackIndex.forZip(zip);
            assertEquals(6, index.size());
            assertEquals(
                    List.of("assets/a/", "assets/a/lang/en_us.json", "assets/a/models/block.json"),
                    index.entriesWithPrefix("assets/a/").stream().map(ZipEntry::getName).toList());
            assertEquals(
                    List.of("data/a/recipe.json"),
                    index.entriesWithPrefix("data/a/").stream().map(ZipEntry::getName).toList());
            assertEquals(1, index.entriesWithPrefix("assets/b/").size());
            assertTrue(index.entriesWithPrefix("assets/c/").isEmpty());
            assertTrue(index.entriesWithPrefix("").size() >= 6);
        }
    }

    @Test
    void cachesIndexPerZipFile(@TempDir Path dir) throws IOException {
        try (ZipFile zip = createZip(dir)) {
            assertSame(QuickPackIndex.forZip(zip), QuickPackIndex.forZip(zip));
        }
    }
}
