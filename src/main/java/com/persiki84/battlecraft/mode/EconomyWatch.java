package com.persiki84.battlecraft.mode;

import com.persiki84.battlecraft.BattleCraftMod;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

// WHY: догонялка и доля меньшей команды видимые: команда узнаёт о бонусе тостом при входе и выходе,
// WHY: а не по странным цифрам дохода. На каждую выплату не пишется: при пяти точках это пять тостов в минуту
@Mod.EventBusSubscriber(modid = BattleCraftMod.MOD_ID)
public final class EconomyWatch {
    private static final int PERIOD_TICKS = 20;
    private static int clock;

    private EconomyWatch() {}

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || ++clock < PERIOD_TICKS) return;
        clock = 0;
        MatchMode mode = MatchScore.mode();
        if (mode == null) return;
        MinecraftServer server = event.getServer();
        Map<String, List<ServerPlayer>> roster = MatchEconomy.roster(server);
        Set<String> behind = MatchEconomy.trailingNow(mode, List.copyOf(roster.keySet()));
        Map<String, Float> factors = MatchEconomy.crowdNow(mode, roster);
        Set<String> wasBehind = new HashSet<>();
        Map<String, Float> wasCrowd = new HashMap<>();
        for (String team : roster.keySet()) {
            if (MatchEconomy.trailing(team)) wasBehind.add(team);
            if (MatchEconomy.crowdFactor(team) != 1.0f) wasCrowd.put(team, MatchEconomy.crowdFactor(team));
        }
        if (!MatchEconomy.apply(behind, factors)) return;
        announce(roster, wasBehind, wasCrowd, mode.catchUpBonus());
        MatchScore.touch();
        ModeSync.scoreIfChanged();
    }

    private static void announce(Map<String, List<ServerPlayer>> roster, Set<String> wasBehind,
                                 Map<String, Float> wasCrowd, int catchUpBonus) {
        for (Map.Entry<String, List<ServerPlayer>> entry : roster.entrySet()) {
            String team = entry.getKey();
            boolean behind = MatchEconomy.trailing(team);
            if (behind != wasBehind.contains(team)) {
                tell(entry.getValue(), behind ? Component.translatable("battlecraft.economy.catchup.on",
                        catchUpBonus) : Component.translatable("battlecraft.economy.catchup.off"));
            }
            float factor = MatchEconomy.crowdFactor(team);
            if (factor != wasCrowd.getOrDefault(team, 1.0f)) {
                tell(entry.getValue(), factor > 1.0f ? Component.translatable("battlecraft.economy.crowd.on",
                        Math.round((factor - 1.0f) * 100.0f)) : Component.translatable("battlecraft.economy.crowd.off"));
            }
        }
    }

    private static void tell(List<ServerPlayer> members, Component message) {
        Component styled = message.copy().withStyle(ChatFormatting.AQUA);
        for (ServerPlayer player : members) {
            player.sendSystemMessage(styled);
        }
    }
}
