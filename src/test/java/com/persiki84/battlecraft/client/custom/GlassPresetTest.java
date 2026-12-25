package com.persiki84.battlecraft.client.custom;

import com.persiki84.shared.client.ui.UiGlassStyle;
import com.persiki84.shared.client.ui.UiQuality;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public final class GlassPresetTest {
    @Test
    public void clearProfilesShareLensAndKeepBlurOff() {
        var base = CustomPreset.DEW_DIM.tuning();
        assertTrue(CustomPreset.DEW_DIM.polished());
        assertTrue(base.get(GlassKey.BLUR_LEVELS) > 1.0f);
        assertEquals(0.0f, base.get(GlassKey.BLUR_POLISH), 0.0f);
        for (var preset : List.of(CustomPreset.CLEAR, CustomPreset.CLEAR_DIM)) {
            var values = preset.tuning();
            assertTrue(preset.polished());
            for (var key : List.of(GlassKey.BEND_REACH, GlassKey.PULL, GlassKey.BAND, GlassKey.ZOOM,
                    GlassKey.DISPERSION, GlassKey.FRESNEL_GLOW, GlassKey.HUSH)) {
                assertEquals(key.name(), base.get(key), values.get(key));
            }
            for (var key : List.of(GlassKey.BLUR_DOWN, GlassKey.BLUR_UP, GlassKey.BLUR_POLISH)) {
                assertEquals(0.0f, values.get(key), 0.0f);
            }
        }
        assertTrue(CustomPreset.CLEAR_DIM.tuning().get(GlassKey.BRIGHTNESS) < 1.0f);
        assertFalse(CustomPreset.PLAIN.polished());
    }

    @Test
    public void lowQualityAndNonLiquidModesDisableLens() {
        try {
            UiGlassStyle.polished(true);
            UiGlassStyle.liquid(true);
            for (var mode : UiQuality.Mode.values()) {
                UiQuality.use(mode);
                assertEquals(mode == UiQuality.Mode.LIQUID, UiGlassStyle.polished());
            }
            UiQuality.use(UiQuality.Mode.LIQUID);
            UiGlassStyle.liquid(false);
            assertFalse(UiGlassStyle.polished());
        } finally {
            UiGlassStyle.polished(false);
            UiGlassStyle.liquid(true);
            UiQuality.use(UiQuality.Mode.LIQUID);
        }
    }
}
