package com.persiki84.battlecraft.client.menu.custom;

import com.persiki84.battlecraft.client.custom.Customization;
import com.persiki84.battlecraft.client.custom.GlassKey;
import com.persiki84.shared.client.ui.UiGlassStyle;
import com.persiki84.shared.client.ui.UiLens;
import com.persiki84.shared.client.ui.UiQuality;
import com.persiki84.shared.client.ui.UiPalette;
import net.minecraft.client.gui.GuiGraphics;

import java.util.EnumSet;

final class PresetStyle {
    private static final GlassKey[] KEYS = GlassKey.values();
    private static final EnumSet<GlassKey.Group> WORN_FULL =
            EnumSet.of(GlassKey.Group.MATERIAL, GlassKey.Group.LENS, GlassKey.Group.SHINE, GlassKey.Group.BLUR);
    private static final EnumSet<GlassKey> KEPT = EnumSet.of(GlassKey.HUD_SCALE, GlassKey.MENU_CORNER);

    private PresetStyle() {
    }

    static void wear(GuiGraphics graphics, PresetCard card) {
        graphics.flush();
        for (GlassKey key : KEYS) {
            if (worn(key)) key.apply(card.value(key));
        }
        UiPalette.preview(card.tint());
        UiGlassStyle.liquid(card.glass().liquid());
        UiGlassStyle.polished(card.glass().base().polished());
        UiQuality.use(card.glass().mode());
        UiLens.useDispersion(UiGlassStyle.dispersion());
        UiLens.useBrightness(UiGlassStyle.brightness());
    }

    static void shed(GuiGraphics graphics) {
        graphics.flush();
        for (GlassKey key : KEYS) {
            if (worn(key)) key.apply(Customization.glass(key));
        }
        UiPalette.preview(null);
        UiGlassStyle.liquid(Customization.liquid());
        UiGlassStyle.polished(Customization.preset().polished());
        UiQuality.use(Customization.mode());
        UiLens.useDispersion(UiGlassStyle.dispersion());
        UiLens.useBrightness(UiGlassStyle.brightness());
    }

    private static boolean worn(GlassKey key) {
        return WORN_FULL.contains(key.group()) && !KEPT.contains(key);
    }
}
