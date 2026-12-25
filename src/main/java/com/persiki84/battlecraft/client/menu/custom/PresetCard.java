package com.persiki84.battlecraft.client.menu.custom;

import com.google.gson.JsonObject;
import com.persiki84.battlecraft.client.custom.ConfigDoc;
import com.persiki84.battlecraft.client.custom.ConfigSection;
import com.persiki84.battlecraft.client.custom.CustomPreset;
import com.persiki84.battlecraft.client.custom.Customization;
import com.persiki84.battlecraft.client.custom.GlassKey;
import com.persiki84.battlecraft.client.custom.GlassProfile;
import com.persiki84.battlecraft.client.custom.UserPreset;
import com.persiki84.shared.JsonRead;
import com.persiki84.shared.client.ui.UiPalette;
import com.persiki84.shared.client.ui.UiTheme;
import net.minecraft.network.chat.Component;

// WHY: плитка пресета знает всё, что нужно её миниатюре, заранее: тюнинг пресета и цвет акцента
// WHY: читаются один раз при сборке карточки, а не в кадре, где их сборка стоила бы аллокаций
record PresetCard(String key, Component name, Component hint, CustomPreset builtin, UserPreset mine,
                  GlassProfile glass, int accent, UiPalette.GlassColors tint) {
    static final String NEW_KEY = "new";
    private static final String VALUES = "values";
    private static final String ACCENT = "accent";

    static String keyOf(CustomPreset preset) {
        return "b:" + preset.id();
    }

    static PresetCard of(CustomPreset preset) {
        return new PresetCard(keyOf(preset), Component.translatable(preset.translationKey()),
                Component.translatable(preset.hintKey()), preset, null, GlassProfile.builtin(preset), 0, null);
    }

    static PresetCard of(UserPreset preset) {
        GlassProfile profile = GlassProfile.preview(preset.doc());
        return new PresetCard("u:" + preset.file(), Component.literal(preset.name()), sectionsOf(preset), null,
                preset, profile, accentOf(preset), tintOf(preset, profile));
    }

    static PresetCard blank() {
        return new PresetCard(NEW_KEY, Component.translatable("battlecraft.custom.mine.new"),
                Component.translatable("battlecraft.custom.mine.new.hint"), null, null, GlassProfile.preview(null), 0, null);
    }

    private static UiPalette.GlassColors tintOf(UserPreset preset, GlassProfile profile) {
        if (!preset.doc().has(ConfigSection.COLORS) && !preset.doc().has(ConfigSection.GLASS)) return null;
        JsonObject values = JsonRead.object(preset.doc().section(ConfigSection.COLORS), VALUES);
        Integer stored = ConfigDoc.parseColor(JsonRead.text(values, "glass"));
        if (!preset.doc().has(ConfigSection.COLORS) && !profile.followsTheme()) return null;
        if (profile.followsTheme() || stored == null) {
            return Customization.previewGlass(profile.followsTheme());
        }
        return UiPalette.glassColors(stored, UiTheme.mix(stored, UiTheme.BLACK, 0.30f));
    }

    private static int accentOf(UserPreset preset) {
        JsonObject values = JsonRead.object(preset.doc().section(ConfigSection.COLORS), VALUES);
        Integer argb = ConfigDoc.parseColor(JsonRead.text(values, ACCENT));
        return argb == null ? 0 : argb;
    }

    private static Component sectionsOf(UserPreset preset) {
        Component joined = Component.empty();
        boolean first = true;
        for (ConfigSection section : ConfigSection.values()) {
            if (!preset.sections().contains(section)) continue;
            if (!first) joined = joined.copy().append(", ");
            joined = joined.copy().append(Component.translatable(section.translationKey()));
            first = false;
        }
        return joined;
    }

    float value(GlassKey key) {
        return glass.value(key);
    }

    boolean fresh() {
        return NEW_KEY.equals(key);
    }

    boolean current() {
        return builtin != null && Customization.preset() == builtin;
    }
}
