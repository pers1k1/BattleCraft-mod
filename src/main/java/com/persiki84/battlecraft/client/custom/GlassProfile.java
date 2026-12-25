package com.persiki84.battlecraft.client.custom;

import com.persiki84.shared.client.ui.UiQuality;

import java.util.Map;

public record GlassProfile(CustomPreset base, UiQuality.Mode mode, boolean liquid, boolean followsTheme,
                           Map<GlassKey, Float> tuning) {
    public GlassProfile {
        tuning = Map.copyOf(tuning);
    }

    public static GlassProfile builtin(CustomPreset preset) {
        return new GlassProfile(preset, preset.mode(), preset.liquid(), Customization.glassFollowsTheme(), preset.tuning());
    }

    public static GlassProfile preview(ConfigDoc doc) {
        if (doc != null && doc.has(ConfigSection.GLASS)) {
            return ConfigCodec.glassProfile(doc.section(ConfigSection.GLASS));
        }
        // A preset with only HUD, colours or fonts leaves the current material intact.
        return new GlassProfile(Customization.preset(), Customization.mode(), Customization.liquid(),
                Customization.glassFollowsTheme(), Customization.glassValues());
    }

    public float value(GlassKey key) {
        Float stored = tuning.get(key);
        return stored == null ? key.fallback() : key.clamp(stored);
    }
}
