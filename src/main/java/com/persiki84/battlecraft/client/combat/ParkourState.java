package com.persiki84.battlecraft.client.combat;

import net.minecraft.world.entity.player.Player;
import net.minecraftforge.fml.ModList;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

final class ParkourState {
    private static final String MOD_ID = "parcool";
    private static final String PARKOURABILITY = "com.alrex.parcool.common.capability.Parkourability";
    private static final String ACTION_INFO = "com.alrex.parcool.common.info.ActionInfo";

    private static final Map<String, Class<?>> actionTypes = new HashMap<>();

    private static boolean probed;
    private static boolean available;
    private static Method forPlayer;
    private static Method actionInfoOf;
    private static Method staminaCostOf;

    private ParkourState() {}

    static boolean available() {
        if (!probed) {
            probed = true;
            available = ModList.get().isLoaded(MOD_ID) && bind();
        }
        return available;
    }

    static int staminaCost(Player player, String actionClass) {
        if (!available()) return 0;
        try {
            Class<?> type = actionType(actionClass);
            if (type == null) return 0;

            Object parkourability = forPlayer.invoke(null, player);
            if (parkourability == null) return 0;

            Object actionInfo = actionInfoOf.invoke(parkourability);
            return actionInfo == null ? 0 : (int) staminaCostOf.invoke(actionInfo, type);
        } catch (Throwable error) {
            available = false;
            return 0;
        }
    }

    private static Class<?> actionType(String name) {
        if (actionTypes.containsKey(name)) return actionTypes.get(name);

        Class<?> type = null;
        try {
            type = Class.forName(name);
        } catch (Throwable ignored) {
        }
        actionTypes.put(name, type);
        return type;
    }

    private static boolean bind() {
        try {
            Class<?> parkourability = Class.forName(PARKOURABILITY);

            Class<?> actionInfo = Class.forName(ACTION_INFO);

            forPlayer = parkourability.getMethod("get", Player.class);
            actionInfoOf = parkourability.getMethod("getActionInfo");
            staminaCostOf = actionInfo.getMethod("getStaminaConsumptionOf", Class.class);
            return true;
        } catch (Throwable error) {
            return false;
        }
    }
}
