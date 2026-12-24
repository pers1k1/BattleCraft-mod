package com.persiki84.capturepoints.menu;

import com.persiki84.capturepoints.capture.BaseRules;
import com.persiki84.capturepoints.capture.CapturePoint;
import com.persiki84.capturepoints.capture.CapturePointManager;
import com.persiki84.capturepoints.event.BlockProtectionHandler;
import com.persiki84.shared.menu.MenuStates;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.registries.ForgeRegistries;
import com.persiki84.battlecraft.mode.MatchEconomy;

public final class CapturePointMenuState {
    public static final String MENU_ID = "capturepoints";
    public static final String POINTS = "points";
    public static final String PROTECTION = "protection";
    public static final String BREAK_PLACED = "breakPlaced";
    public static final String DENY_PLACE = "denyPlace";
    public static final String CAPTURE_MARKERS = "captureMarkers";
    public static final String FINAL_MARKERS = "finalMarkers";
    public static final String FINAL_OPENER_ONLY = "finalOpenerOnly";
    public static final String INCOME_PAYOUT = "incomePayout";
    public static final String BASE_RESPAWN = "baseRespawn";
    public static final String BASE_TRAVEL = "baseTravel";
    public static final String BASE_SHOP = "baseShop";
    public static final String BASE_SELL = "baseSell";
    public static final String BASE_CHANNEL = "baseChannel";
    public static final String BASE_COOLDOWN = "baseCooldown";
    public static final String FINAL_FLAG = "final";

    private static final int TICKS_PER_SECOND = 20;

    private CapturePointMenuState() {}

    public static void register() {
        MenuStates.register(MENU_ID, 2, CapturePointMenuState::snapshot);
    }

    private static CompoundTag snapshot(ServerPlayer player) {
        CompoundTag tag = new CompoundTag();
        ListTag points = new ListTag();

        for (CapturePoint point : CapturePointManager.getAllPoints()) {
            points.add(describe(point, false));
        }
        for (CapturePoint point : CapturePointManager.getAllFinalPoints()) {
            points.add(describe(point, true));
        }

        tag.put(POINTS, points);
        tag.putBoolean(PROTECTION, BlockProtectionHandler.isProtectionEnabled());
        tag.putBoolean(BREAK_PLACED, BlockProtectionHandler.isPlayerPlacedBreakable());
        tag.putBoolean(DENY_PLACE, BlockProtectionHandler.isPlacementDenied());
        tag.putBoolean(CAPTURE_MARKERS, CapturePointManager.isGlobalCaptureMarkers());
        tag.putBoolean(FINAL_MARKERS, CapturePointManager.isGlobalFinalMarkers());
        tag.putBoolean(FINAL_OPENER_ONLY, CapturePointManager.isFinalForOpenerOnly());
        tag.putString(INCOME_PAYOUT, CapturePointManager.incomePayout().id());
        tag.putBoolean(BASE_RESPAWN, BaseRules.respawn());
        tag.putBoolean(BASE_TRAVEL, BaseRules.travel());
        tag.putBoolean(BASE_SHOP, BaseRules.shop());
        tag.putBoolean(BASE_SELL, BaseRules.sellAtBases());
        tag.putInt(BASE_CHANNEL, BaseRules.channelSeconds());
        tag.putInt(BASE_COOLDOWN, BaseRules.cooldownSeconds());
        return tag;
    }

    private static CompoundTag describe(CapturePoint point, boolean last) {
        CompoundTag tag = new CompoundTag();
        tag.putString("name", point.getName());
        tag.putBoolean(FINAL_FLAG, last);
        tag.putInt("x", point.getPosition().getX());
        tag.putInt("y", point.getPosition().getY());
        tag.putInt("z", point.getPosition().getZ());
        tag.putString("dimension", point.getDimension().location().toString());
        tag.putString("shape", point.getShape().id());
        tag.putInt("size", (int) Math.round(point.getSize()));
        tag.putInt("heightUp", (int) Math.round(point.getHeightUp()));
        tag.putInt("heightDown", (int) Math.round(point.getHeightDown()));
        tag.putInt("captureTime", point.getCaptureTime() / TICKS_PER_SECOND);
        tag.putInt("cooldown", point.getCooldown() / TICKS_PER_SECOND);
        tag.putString("owner", point.getOwnerTeam() == null ? "" : point.getOwnerTeam());
        tag.putBoolean("required", point.isRequired());
        tag.putBoolean("shownInHud", point.isShownInHud());
        tag.putBoolean("hiddenInside", point.isHiddenInside());
        tag.putInt("markerRange", point.getMarkerRange());
        putRewards(tag, point);
        putTuning(tag, point);
        return tag;
    }

    private static void putTuning(CompoundTag tag, CapturePoint point) {
        tag.putString("mode", point.getMode().id());
        tag.putString("split", point.getRewardSplit().id());
        tag.putInt("captureSpeed", point.getCaptureSpeed());
        tag.putInt("rollbackSpeed", point.getRollbackSpeed());
        tag.putInt("pressuredRollbackSpeed", point.getPressuredRollbackSpeed());
        tag.putInt("ownedRollbackSpeed", point.getOwnedRollbackSpeed());
        tag.putInt("teamCooldown", point.getTeamCooldown());
        tag.putString("cooldownScope", point.getTeamCooldownScope().id());
        tag.putInt("scorePerMinute", point.getScorePerMinute());
        tag.putBoolean("base", point.isBase());
    }

    private static void putRewards(CompoundTag tag, CapturePoint point) {
        tag.putString("rewardItem", itemId(point.getReward()));
        tag.putInt("rewardAmount", point.getRewardAmount());
        tag.putString("incomeItem", itemId(point.getIncomeItem()));
        putStack(tag, "rewardStack", point.getReward());
        putStack(tag, "incomeStack", point.getIncomeItem());
        tag.putInt("incomeAmount", point.getPassiveIncomeAmount());
        tag.putInt("incomeInterval", point.getIncomeIntervalSeconds());
        tag.putBoolean("incomeByMode", point.isIncomeByMode());
        tag.putInt("modeIncome", MatchEconomy.pointIncome(point.isBase()));
        tag.putString("buff", point.getBuffEffect() == null ? "" : point.getBuffEffect());
        tag.putInt("buffAmplifier", point.getBuffAmplifier());
        ListTag commands = new ListTag();
        for (String command : point.getCaptureCommands()) {
            commands.add(StringTag.valueOf(command));
        }
        tag.put("commands", commands);
    }

    // WHY: студия рисует награду самим предметом, а ствол TACZ без тега это безымянная заглушка
    private static void putStack(CompoundTag tag, String key, net.minecraft.world.item.ItemStack stack) {
        if (stack != null && !stack.isEmpty()) tag.put(key, stack.save(new CompoundTag()));
    }

    private static String itemId(net.minecraft.world.item.ItemStack stack) {
        if (stack == null || stack.isEmpty()) return "";

        net.minecraft.resources.ResourceLocation id = ForgeRegistries.ITEMS.getKey(stack.getItem());
        return id == null ? "" : id.toString();
    }
}
