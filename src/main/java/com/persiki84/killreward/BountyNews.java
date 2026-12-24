package com.persiki84.killreward;

import com.persiki84.shared.economy.Wallet;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

// WHY: награда за голову видимая: все знают, кто в серии и сколько за него платят, иначе двойная
// WHY: сумма выглядела бы случайной щедростью
final class BountyNews {
    private BountyNews() {}

    static void placed(ServerPlayer killer, int streak) {
        broadcast(killer, Component.translatable("killreward.bounty.placed", killer.getDisplayName(), streak,
                prize(KillRewardMod.bountyAmount)).withStyle(ChatFormatting.GOLD));
    }

    static void collected(ServerPlayer killer, Player victim, int amount) {
        broadcast(killer, Component.translatable("killreward.bounty.collected", killer.getDisplayName(),
                victim.getDisplayName(), prize(amount)).withStyle(ChatFormatting.GOLD));
    }

    private static Component prize(int amount) {
        if (KillRewardMod.getRewardItem() == null) return Component.literal(String.valueOf(amount));
        return Wallet.prize(new ItemStack(KillRewardMod.getRewardItem(), amount));
    }

    private static void broadcast(ServerPlayer source, Component message) {
        if (source.getServer() == null) return;
        source.getServer().getPlayerList().broadcastSystemMessage(message, false);
    }
}
