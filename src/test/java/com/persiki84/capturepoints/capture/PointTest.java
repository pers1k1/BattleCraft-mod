package com.persiki84.capturepoints.capture;

import com.persiki84.capturepoints.event.BlockProtectionHandler;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;

import static org.junit.Assert.*;

public class PointTest {
    @Test
    public void templatesPreserveNbtAndLegacyIds() throws Exception {
        for (String kind : new String[]{"reward", "income"}) {
            CompoundTag stack = new CompoundTag();
            stack.putString("id", "minecraft:potion");
            stack.putByte("Count", (byte) 1);
            CompoundTag properties = new CompoundTag();
            properties.putString("Potion", "minecraft:healing");
            stack.put("tag", properties);
            stack.put("ForgeCaps", properties.copy());
            CompoundTag point = new CompoundTag();
            PointTemplates.put(point, kind, stack);
            ByteArrayOutputStream data = new ByteArrayOutputStream();
            NbtIo.writeCompressed(point, data);
            CompoundTag restored = NbtIo.readCompressed(new ByteArrayInputStream(data.toByteArray()));
            assertEquals(stack, PointTemplates.get(restored, kind));
            restored.remove(kind + "Stack");
            assertEquals("minecraft:potion", PointTemplates.get(restored, kind).getString("id"));
            assertEquals(1, PointTemplates.get(restored, kind).getByte("Count"));
            restored.putString(kind + "Item", "invalid item");
            assertNull(PointTemplates.get(restored, kind));
            restored.putString(kind + "Item", "minecraft:air");
            assertEquals("minecraft:air", PointTemplates.get(restored, kind).getString("id"));
        }
    }

    @Test
    public void worldDefaults() {
        BaseRules.travel(false);
        BlockProtectionHandler.restore(true, true, true);
        CapturePointManager.resetWorld();
        assertTrue(BaseRules.travel());
        assertFalse(BlockProtectionHandler.isProtectionEnabled());
        assertFalse(BlockProtectionHandler.isPlacementDenied());
        assertFalse(BlockProtectionHandler.isPlayerPlacedBreakable());
        assertTrue(CapturePointManager.isGlobalFinalMarkers());
        assertTrue(CapturePointManager.isGlobalCaptureMarkers());
    }
}
