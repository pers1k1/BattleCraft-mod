package com.persiki84.battlecraft.vehicles;

import com.persiki84.battlecraft.BattleCraftMod;
import com.persiki84.zones.ZoneLookup;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.event.server.ServerAboutToStartEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

// WHY: жёсткий барьер стоит на открытии контейнера, а не на покупке: контейнеры приходят и из
// WHY: крафта, и от жителей, и купленные заранее. Отказ оставляет контейнер целым, он откроется,
// WHY: когда у команды освободится место
@Mod.EventBusSubscriber(modid = BattleCraftMod.MOD_ID)
public final class VehicleQuotaEvents {
    private static final TagKey<Item> CROWBAR = TagKey.create(Registries.ITEM,
            ResourceLocation.fromNamespaceAndPath("forge", "tools/crowbar"));
    private static final String OPENED = "opened";

    private VehicleQuotaEvents() {}

    @SubscribeEvent
    public static void onStart(ServerAboutToStartEvent event) {
        VehicleQuota.open(event.getServer().getWorldPath(LevelResource.ROOT)
                .resolve("battlecraft").resolve("vehicles.dat"));
    }

    @SubscribeEvent
    public static void retrySave(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.getServer().getTickCount() % 100 == 0) VehicleQuota.flush();
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onOpen(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (!player.getItemInHand(event.getHand()).is(CROWBAR)) return;
        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        BlockState state = level.getBlockState(pos);
        if (!container(state) || opened(state)) return;
        BlockEntity block = level.getBlockEntity(pos);
        if (block == null) return;
        String stored = block.saveWithoutMetadata().getString("EntityType");
        VehicleClass type = VehicleClass.of(EntityType.byString(stored).orElse(null));
        String team = ZoneLookup.teamNameOf(player);
        if (!type.limited() || team == null) return;
        Component refusal = VehicleQuota.refusal(team, type);
        if (refusal == null) {
            VehicleQuota.reserve(level, pos, team, type);
            return;
        }
        event.setCanceled(true);
        player.displayClientMessage(refusal.copy().withStyle(ChatFormatting.RED), true);
    }

    private static boolean container(BlockState state) {
        ResourceLocation id = ForgeRegistries.BLOCKS.getKey(state.getBlock());
        return id != null && VehicleClass.CONTAINER.equals(id.toString());
    }

    private static boolean opened(BlockState state) {
        Property<?> property = state.getBlock().getStateDefinition().getProperty(OPENED);
        return property instanceof BooleanProperty flag && state.getValue(flag);
    }

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !VehicleBridge.vehicle(event.getEntity())) return;
        if (event.loadedFromDisk()) {
            VehicleQuota.remember(event.getEntity());
        } else {
            VehicleQuota.spawned(event.getEntity());
        }
    }

    // WHY: выгрузка чанка и переход в другой мир машину не уничтожают, слот она держит
    @SubscribeEvent
    public static void onLeave(EntityLeaveLevelEvent event) {
        if (event.getLevel().isClientSide() || !VehicleBridge.vehicle(event.getEntity())) return;
        Entity.RemovalReason reason = event.getEntity().getRemovalReason();
        if (reason != null && reason.shouldDestroy()) VehicleQuota.release(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase == TickEvent.Phase.END && !event.level.isClientSide()) VehicleQuota.expire(event.level);
    }

    @SubscribeEvent
    public static void onStopped(ServerStoppedEvent event) {
        VehicleQuota.flush();
        VehicleQuota.clear();
    }
}
