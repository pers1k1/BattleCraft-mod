package com.persiki84.battlecraft.parcool;

import com.mojang.logging.LogUtils;
import com.persiki84.battlecraft.rules.GameRule;
import com.persiki84.battlecraft.rules.GameRules;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.fml.ModList;

import java.lang.reflect.Method;
import java.util.function.Predicate;

public final class ParkourFire {
    private ParkourFire() {}

    public static boolean blocked(ServerPlayer player) {
        return player != null && ParkourActions.blocksFire(player, GameRules.allows(GameRule.PARKOUR_HIDES_WEAPON),
                GameRules.allows(GameRule.DODGE_BLOCKS_FIRE));
    }

    // TaCZ 1.1.8: GunShootEvent precedes the trigger, GunFireEvent also covers a burst in progress.
    public static void listen(Predicate<Player> blocked) {
        if (!ModList.get().isLoaded("parcool") || !ModList.get().isLoaded("tacz")) return;
        register("GunShootEvent", blocked);
        register("GunFireEvent", blocked);
    }

    private static void register(String name, Predicate<Player> blocked) {
        try {
            Class<? extends Event> type = Class.forName("com.tacz.guns.api.event.common." + name).asSubclass(Event.class);
            Method shooter = type.getMethod("getShooter");
            MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGHEST, false, type, event -> {
                try {
                    if (event.isCancelable() && shooter.invoke(event) instanceof Player player && blocked.test(player)) {
                        event.setCanceled(true);
                    }
                } catch (ReflectiveOperationException error) {
                    LogUtils.getLogger().warn("[battlecraft] Cannot read TaCZ shooter", error);
                }
            });
        } catch (ReflectiveOperationException | LinkageError error) {
            LogUtils.getLogger().warn("[battlecraft] TaCZ {} unavailable", name, error);
        }
    }
}
