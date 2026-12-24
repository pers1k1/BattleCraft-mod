package com.persiki84.quarrymod.data;

import net.minecraft.resources.ResourceLocation;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.*;

public final class QuarrySaveTest {
    @Rule
    public TemporaryFolder temporary = new TemporaryFolder();

    @Test
    public void failedWriteIsRetriedOnNextSaveTick() throws Exception {
        Path root = temporary.getRoot().toPath().resolve("world");
        QuarryDataManager data = new QuarryDataManager(root);
        assertTrue(data.getBlockManager().setGlobalCooldown(37));
        QuarryBlockRule rule = new QuarryBlockRule(ResourceLocation.fromNamespaceAndPath("minecraft", "coal_ore"));
        rule.multiplier(7);
        data.getBlockManager().loadRules(java.util.List.of(rule));
        data.saveIfDirty();
        assertTrue(data.getBlockManager().dirty());
        Files.createDirectory(root);
        data.saveIfDirty();
        assertFalse(data.getBlockManager().dirty());
        QuarryDataManager reloaded = new QuarryDataManager(root);
        reloaded.load();
        assertEquals(7, reloaded.getBlockManager().storedRules().get(0).multiplier());
        assertEquals(37L, reloaded.getBlockManager().getGlobalCooldown());
    }
}
