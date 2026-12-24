package com.persiki84.battlecraft.vehicles;

import com.persiki84.battlecraft.BattleCraftMod;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

// WHY: класс машины читается из данных SuperbWarfare (VehicleData.getDefault -> getType и weapons), а
// WHY: не списком: датапак переопределяет тип и оружие. Сверено javap по 0.8.9. Самолёт и вертолёт
// WHY: идут в авиацию всегда, наземная техника и катер в бронетехнику только с оружием; стационарные
// WHY: орудия, дроны и машины без оружия лимитом не считаются
public enum VehicleClass {
    NONE, ARMED, AIR;

    public static final String CONTAINER = "superbwarfare:container";
    private static final Map<EntityType<?>, VehicleClass> known = new HashMap<>();
    private static Method defaultOf;
    private static Method typeOf;
    private static Method weaponsOf;
    private static boolean bound;
    private static boolean broken;

    public boolean limited() {
        return this != NONE;
    }

    public String key() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static VehicleClass of(@Nullable EntityType<?> type) {
        if (type == null) return NONE;
        return known.computeIfAbsent(type, VehicleClass::read);
    }

    // WHY: магазин продаёт машину контейнером, а тип машины лежит в его BlockEntityTag
    public static VehicleClass ofStack(ItemStack stack) {
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(stack.getItem());
        if (id == null || !CONTAINER.equals(id.toString()) || !stack.hasTag()) return NONE;
        CompoundTag block = stack.getTag().getCompound("BlockEntityTag");
        return of(EntityType.byString(block.getString("EntityType")).orElse(null));
    }

    private static VehicleClass read(EntityType<?> type) {
        if (!bind()) return NONE;
        try {
            Object data = defaultOf.invoke(null, type);
            if (data == null) return NONE;
            String kind = ((Enum<?>) typeOf.invoke(data)).name();
            if (kind.equals("AIRPLANE") || kind.equals("HELICOPTER")) return AIR;
            boolean ground = kind.equals("TANK") || kind.equals("APC") || kind.equals("AA") || kind.equals("CAR")
                    || kind.equals("BOAT");
            Map<?, ?> weapons = (Map<?, ?>) weaponsOf.invoke(data);
            return ground && weapons != null && !weapons.isEmpty() ? ARMED : NONE;
        } catch (Throwable error) {
            return NONE;
        }
    }

    private static boolean bind() {
        if (bound || broken) return bound;
        try {
            Class<?> data = Class.forName("com.atsuishio.superbwarfare.data.vehicle.VehicleData");
            Class<?> defaults = Class.forName("com.atsuishio.superbwarfare.data.vehicle.DefaultVehicleData");
            defaultOf = data.getMethod("getDefault", EntityType.class);
            typeOf = defaults.getMethod("getType");
            weaponsOf = defaults.getMethod("weapons");
            bound = true;
        } catch (Throwable error) {
            broken = true;
            BattleCraftMod.LOGGER.info("SuperbWarfare vehicle data is unavailable, vehicle limits are off");
        }
        return bound;
    }
}
