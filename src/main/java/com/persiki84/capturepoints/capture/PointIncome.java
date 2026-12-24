package com.persiki84.capturepoints.capture;

import com.persiki84.battlecraft.mode.MatchEconomy;
import net.minecraft.world.item.ItemStack;

// WHY: доход точки «по режиму» платит валютой раз в минуту по числу идущего режима, своё число у точки
// WHY: режим перебивает. Начисление, голограмма, окно точки на карте и список команд читают одно правило
public final class PointIncome {
    public static final int MODE_INTERVAL_SECONDS = 60;

    private PointIncome() {}

    public static int amount(CapturePoint point) {
        return point.isIncomeByMode() ? MatchEconomy.pointIncome(point.isBase()) : point.getPassiveIncomeAmount();
    }

    public static int intervalSeconds(CapturePoint point) {
        return point.isIncomeByMode() ? MODE_INTERVAL_SECONDS : point.getIncomeIntervalSeconds();
    }

    public static ItemStack item(CapturePoint point) {
        return point.isIncomeByMode() ? ItemStack.EMPTY : point.getIncomeItem();
    }

    public static boolean pays(CapturePoint point) {
        return amount(point) > 0;
    }
}
