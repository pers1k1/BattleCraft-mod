package com.persiki84.battlecraft.vehicles;

import net.minecraft.world.entity.Entity;

import java.lang.reflect.Method;

// WHY: SuperbWarfare в сборке не подключён, проект ходит в него миксинами и рефлексией. Машина это
// WHY: наследник VehicleEntity, обломок отличается флагом isWreck; сверено javap по 0.8.9
final class VehicleBridge {
    private static Class<?> vehicleClass;
    private static Method wreckOf;
    private static boolean bound;
    private static boolean broken;

    private VehicleBridge() {}

    static boolean vehicle(Entity entity) {
        return bind() && vehicleClass.isInstance(entity);
    }

    static boolean wrecked(Entity entity) {
        if (!vehicle(entity)) return false;
        try {
            return (boolean) wreckOf.invoke(entity);
        } catch (Throwable error) {
            return false;
        }
    }

    private static boolean bind() {
        if (bound || broken) return bound;
        try {
            vehicleClass = Class.forName("com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity");
            wreckOf = vehicleClass.getMethod("isWreck");
            bound = true;
        } catch (Throwable error) {
            broken = true;
        }
        return bound;
    }
}
