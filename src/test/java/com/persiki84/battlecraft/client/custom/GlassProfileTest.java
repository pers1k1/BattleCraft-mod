package com.persiki84.battlecraft.client.custom;

import com.google.gson.JsonObject;
import com.persiki84.shared.client.ui.UiQuality;
import org.junit.Test;

import static org.junit.Assert.*;

public class GlassProfileTest {
    @Test
    public void builtinProfilesRestoreTheirOwnOptics() {
        for (CustomPreset preset : CustomPreset.values()) {
            ConfigDoc doc = ConfigDoc.fresh(ConfigDoc.KIND_PRESET);
            doc.openSection(ConfigSection.GLASS).addProperty("preset", preset.id());
            GlassProfile profile = GlassProfile.preview(doc);
            assertSame(preset, profile.base());
            assertEquals(preset.mode(), profile.mode());
            assertEquals(preset.liquid(), profile.liquid());
            var defaults = preset.tuning();
            for (GlassKey key : GlassKey.values()) {
                assertEquals(key.id(), key.clamp(defaults.getOrDefault(key, key.fallback())), profile.value(key), 0.0001f);
            }
        }
    }

    @Test
    public void hudOnlyProfileKeepsCurrentMaterial() {
        ConfigDoc doc = ConfigDoc.fresh(ConfigDoc.KIND_PRESET);
        doc.openSection(ConfigSection.HUD);
        GlassProfile profile = GlassProfile.preview(doc);
        assertSame(Customization.preset(), profile.base());
        assertSame(Customization.mode(), profile.mode());
        assertEquals(Customization.liquid(), profile.liquid());
        assertEquals(Customization.glassFollowsTheme(), profile.followsTheme());
        for (GlassKey key : GlassKey.values()) {
            assertEquals(key.id(), Customization.glass(key), profile.value(key), 0.0001f);
        }
    }

    @Test
    public void savedProfileHonoursModeAndOnlyRealOverrides() {
        ConfigDoc doc = ConfigDoc.fresh(ConfigDoc.KIND_PRESET);
        JsonObject glass = doc.openSection(ConfigSection.GLASS);
        glass.addProperty("preset", CustomPreset.DEW_DIM.id());
        glass.addProperty("mode", "blur");
        glass.addProperty("liquid", false);
        glass.addProperty("followsTheme", true);
        JsonObject base = new JsonObject();
        base.addProperty(GlassKey.PULL.id(), 3.0f);
        base.addProperty(GlassKey.BAND.id(), 5.0f);
        JsonObject values = base.deepCopy();
        values.addProperty(GlassKey.BAND.id(), 8.0f);
        values.addProperty(GlassKey.ZOOM.id(), 1000);
        glass.add("base", base);
        glass.add("values", values);
        GlassProfile profile = GlassProfile.preview(doc);
        assertEquals(UiQuality.Mode.BLUR, profile.mode());
        assertFalse(profile.liquid());
        assertTrue(profile.followsTheme());
        assertEquals(CustomPreset.DEW_DIM.tuning().get(GlassKey.PULL), profile.value(GlassKey.PULL), 0.001f);
        assertEquals(8.0f, profile.value(GlassKey.BAND), 0.0f);
        assertEquals(GlassKey.ZOOM.clamp(1000), profile.value(GlassKey.ZOOM), 0.0f);
    }
}
