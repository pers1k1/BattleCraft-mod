package com.persiki84.battlecraft.client.combat;

import com.persiki84.battlecraft.parcool.ParkourActions;
import com.persiki84.battlecraft.client.ClientGameRules;
import com.persiki84.battlecraft.rules.GameRule;
import com.persiki84.battlecraft.BattleCraftMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = BattleCraftMod.MOD_ID, value = Dist.CLIENT)
public final class ParkourHands {

    private ParkourHands() {}

    public static boolean busy(Player player) {
        return ClientGameRules.allows(GameRule.PARKOUR_HIDES_WEAPON) && ParkourActions.busy(player);
    }

    public static boolean blocksFire(Player player) {
        return ParkourActions.blocksFire(player, ClientGameRules.allows(GameRule.PARKOUR_HIDES_WEAPON),
                ClientGameRules.allows(GameRule.DODGE_BLOCKS_FIRE));
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onMouseButton(InputEvent.MouseButton.Pre event) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || minecraft.screen != null || event.getAction() == GLFW.GLFW_RELEASE) return;
        if (minecraft.options.keyAttack.matchesMouse(event.getButton()) && blocksFire(player)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onKeyAction(InputEvent.InteractionKeyMappingTriggered event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null && (event.isAttack() && blocksFire(player) || event.isUseItem() && busy(player))) {
            event.setSwingHand(false);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onRenderHand(RenderHandEvent event) {
        if (busy(Minecraft.getInstance().player)) event.setCanceled(true);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null && busy(player)) holster(player);
    }

    private static void holster(LocalPlayer player) {
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.options.keyAttack.setDown(false);
        minecraft.options.keyUse.setDown(false);
        TaczCombat.cancelAim(player);
        SuperbCombat.cancelAim();
    }
}
