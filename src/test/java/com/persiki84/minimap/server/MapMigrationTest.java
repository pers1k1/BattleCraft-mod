package com.persiki84.minimap.server;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.DataOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.*;

public final class MapMigrationTest {
    @Rule
    public TemporaryFolder temporary = new TemporaryFolder();

    private Path old(String dir, String owner, int count) throws Exception {
        Path file = temporary.newFolder(dir).toPath().resolve("overworld.dat");
        try (DataOutputStream out = new DataOutputStream(Files.newOutputStream(file))) {
            out.writeUTF(owner);
            out.writeInt(count);
        }
        return file;
    }

    @Test
    public void honoursOwnerAndNeverReplacesNewerData() throws Exception {
        Path source = old("red_one", "red.one", 0);
        Path dest = source.getParent().resolveSibling(ServerMapStorage.teamFolder("red.one"))
                .resolve(source.getFileName());
        byte[] expected = Files.readAllBytes(source);
        ServerMapStorage.readDimension(source);
        assertFalse(Files.exists(source));
        assertArrayEquals(expected, Files.readAllBytes(dest));
        Files.write(source, expected);
        byte[] newer = {1, 2, 3};
        Files.write(dest, newer);
        ServerMapStorage.readDimension(source);
        assertArrayEquals(newer, Files.readAllBytes(dest));
        assertArrayEquals(expected, Files.readAllBytes(source));
    }

    @Test
    public void leavesDamagedAndMismatchedFilesAlone() throws Exception {
        for (Path path : new Path[]{old("___", "Мир", 1), old("blue", "blue", -1), old("red", "green", 0)}) {
            ServerMapStorage.readDimension(path);
            assertTrue(Files.exists(path));
        }
    }
}
