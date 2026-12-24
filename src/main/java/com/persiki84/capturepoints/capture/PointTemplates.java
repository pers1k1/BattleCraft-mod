package com.persiki84.capturepoints.capture;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;

import javax.annotation.Nullable;

final class PointTemplates {
    private PointTemplates() {}

    static void put(CompoundTag point, String kind, CompoundTag stack) {
        point.putString(kind + "Item", stack.getString("id"));
        point.put(kind + "Stack", stack);
    }

    @Nullable
    static CompoundTag get(CompoundTag point, String kind) {
        if (point.contains(kind + "Stack", Tag.TAG_COMPOUND)) {
            return point.getCompound(kind + "Stack");
        }
        String id = point.getString(kind + "Item");
        if (id.isEmpty() || ResourceLocation.tryParse(id) == null) return null;
        CompoundTag legacy = new CompoundTag();
        legacy.putString("id", id);
        legacy.putByte("Count", (byte) 1);
        return legacy;
    }
}
