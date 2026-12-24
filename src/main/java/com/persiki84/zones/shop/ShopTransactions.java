package com.persiki84.zones.shop;

import com.persiki84.knockdown.cap.KnockdownCapability;
import com.persiki84.knockdown.cap.KnockdownProvider;
import com.persiki84.sellmod.SellManager;
import com.persiki84.shared.economy.Wallet;
import com.persiki84.shared.economy.WalletEntryKind;
import com.persiki84.shared.ActionGate;
import com.persiki84.battlecraft.bases.BaseNetwork;
import com.persiki84.battlecraft.vehicles.VehicleClass;
import com.persiki84.battlecraft.vehicles.VehicleQuota;
import com.persiki84.capturepoints.capture.BaseRules;
import com.persiki84.zones.Zone;
import com.persiki84.zones.ZonesMod;
import com.persiki84.zones.ZoneLookup;
import com.persiki84.zones.ZoneType;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import com.persiki84.battlecraft.modules.ModuleId;
import com.persiki84.battlecraft.modules.ModuleSwitches;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.scores.Team;
import net.minecraft.world.item.ItemStack;


public final class ShopTransactions {
    private static final int MAX_ITEMS_PER_PURCHASE = 64;
    private static final String DEAL_KEY = "shopDealTick";
    private static final int DEAL_INTERVAL_TICKS = 5;

    private ShopTransactions() {}

    private static void denyModule(ServerPlayer player, ModuleId module) {
        player.sendSystemMessage(Component.translatable("battlecraft.module.disabled",
                Component.translatable(module.label())).copy().withStyle(ChatFormatting.RED));
    }

    // WHY: торговать можно в своём или ничейном магазине и на своей точке-базе. Магазин чужой базы
    // WHY: игрок не видит, но сервер раньше пускал в него по одной клавише
    public static boolean canShopHere(ServerPlayer player) {
        Zone zone = ZoneLookup.smallestOfTypeAt(ZoneLookup.dimensionOf(player), ZoneType.SHOP,
                player.getX(), player.getY(), player.getZ());
        if (zone != null && (zone.ownerTeam() == null || zone.belongsTo(ZoneLookup.teamNameOf(player)))) return true;
        return BaseRules.shop() && BaseNetwork.onPointBase(player);
    }

    // WHY: казна команды открывается там же, где команда торгует, и с теми же условиями, что у покупки
    public static boolean treasuryReady(ServerPlayer player) {
        return ready(player, ModuleId.ZONES);
    }

    private static boolean ready(ServerPlayer player, ModuleId module) {
        if (!ModuleSwitches.allows(module)) {
            denyModule(player, module);
            return false;
        }
        if (!player.isAlive() || !canShopHere(player)) {
            deny(player, "zones.shop.error.not_in_shop");
            return false;
        }
        if (player.isSpectator() || knocked(player)) {
            deny(player, "zones.shop.error.downed");
            return false;
        }
        return ActionGate.allow(player, DEAL_KEY, DEAL_INTERVAL_TICKS);
    }

    // WHY: сбитый открывал магазин клавишей зоны, покупал шприц и поднимал себя сам, а зритель
    // WHY: закупался впрок, пролетая через зону: торговля только стоящему на ногах игроку
    private static boolean knocked(ServerPlayer player) {
        KnockdownCapability state = player.getCapability(KnockdownProvider.KNOCKDOWN_CAP).orElse(null);
        return state != null && state.isKnocked();
    }

    public static void purchase(ServerPlayer player, String sectionId, String childId, String entryId, int amount) {
        if (!ready(player, ModuleId.ZONES)) return;

        ShopSection section = ShopCatalog.resolve(sectionId, childId);
        ShopEntry entry = section == null ? null : section.entry(entryId);
        if (entry == null) {
            deny(player, "zones.shop.error.no_entry");
            return;
        }

        String pool = ShopViewer.of(player).key(entry.scope());
        String refusal = refusal(player, ShopCatalog.section(sectionId), section, entry, pool);
        if (refusal != null) {
            deny(player, refusal);
            return;
        }

        long balance = Wallet.balance(player);
        int units = Math.min(affordableUnits(entry, pool, amount, balance), vehicleUnits(player, entry));
        if (units <= 0) {
            deny(player, "zones.shop.error.not_enough", Wallet.amountText(entry.price() - balance));
            return;
        }

        checkout(player, entry, pool, units);
    }

    // WHY: окно продажи сверяется по часам сервера: закрытая на клиенте плитка это лишь вид, а пакет
    // WHY: покупки можно прислать и мимо неё
    private static String refusal(ServerPlayer player, ShopSection parent, ShopSection section, ShopEntry entry,
                                  String pool) {
        if (!allowed(player, parent, section, entry)) return "zones.shop.error.not_for_team";
        ShopSchedule.State window = ShopSchedule.server(entry);
        if (window == ShopSchedule.State.WAITING) return "zones.shop.error.locked";
        if (window == ShopSchedule.State.CLOSED) return "zones.shop.error.closed";
        if (vehicleUnits(player, entry) == 0) {
            return "zones.shop.error.vehicle_limit";
        }
        return entry.soldOutIn(pool) ? "zones.shop.error.sold_out" : null;
    }

    // WHY: клиентский пакет это заявка: ограничение по командам обязано проверяться здесь,
    // WHY: а не тем, что скрытый отдел не доехал до чужого клиента
    private static boolean allowed(ServerPlayer player, ShopSection parent, ShopSection section, ShopEntry entry) {
        Team team = player.getTeam();
        String name = team == null ? null : team.getName();

        if (parent != null && !parent.access().visibleTo(name)) return false;
        if (section != parent && !section.access().visibleTo(name)) return false;
        return entry.access().visibleTo(name);
    }

    // WHY: деньги списываются раньше склада: отказ кошелька не оставляет склад обворованным, а цена
    // WHY: на количество считается в long, потому что цену оператор задаёт без верхней границы
    private static void checkout(ServerPlayer player, ShopEntry entry, String pool, int units) {
        long cost = (long) entry.price() * units;
        int items = units * entry.bundle();
        String name = entry.stack().getHoverName().getString();
        if (!Wallet.charge(player, cost, WalletEntryKind.BUY, name, items)) {
            deny(player, "zones.shop.error.not_enough", Wallet.amountText(cost - Wallet.balance(player)));
            return;
        }
        int taken = entry.take(pool, units, System.currentTimeMillis());
        if (taken < units) {
            Wallet.credit(player, (long) entry.price() * (units - taken), WalletEntryKind.BUY, name, 0);
        }
        for (int given = 0; given < taken; given++) {
            givePurchase(player, entry.stack().copy());
        }

        announce(player, entry, taken, (long) entry.price() * taken);
        if (!entry.limited()) return;

        // WHY: покупка меняет на диске только остаток склада, поэтому у безлимитного товара нечего
        // WHY: писать и нечего рассылать: каталог уходил всем и переписывался файлом на каждый чек
        ShopCatalog.persistSoon();
        ZonesMod.syncShopAfterPurchase(player, entry.scope());
    }

    // WHY: пачкой контейнеров не купить больше, чем осталось мест в лимите техники команды
    private static int vehicleUnits(ServerPlayer player, ShopEntry entry) {
        int room = VehicleQuota.room(ZoneLookup.teamNameOf(player), VehicleClass.ofStack(entry.stack()));
        return bundlesIn(room, entry.bundle());
    }

    static int bundlesIn(int room, int bundle) {
        return room == Integer.MAX_VALUE ? room : Math.max(0, room) / Math.max(1, bundle);
    }

    private static int affordableUnits(ShopEntry entry, String pool, int amount, long balance) {
        int ceiling = Math.max(1, MAX_ITEMS_PER_PURCHASE / entry.bundle());
        int wanted = Math.max(1, Math.min(amount, ceiling));
        if (entry.limited()) wanted = Math.min(wanted, entry.availableIn(pool));
        if (entry.price() <= 0) return wanted;
        return (int) Math.min(wanted, balance / entry.price());
    }

    private static void announce(ServerPlayer player, ShopEntry entry, int units, long cost) {
        int items = units * entry.bundle();
        Component price = Wallet.amountText(cost);
        Component message = items > 1
                ? Component.translatable("zones.shop.bought.many", entry.stack().getHoverName(), items, price)
                : Component.translatable("zones.shop.bought", entry.stack().getHoverName(), price);
        player.sendSystemMessage(message.copy().withStyle(ChatFormatting.GREEN));
    }

    // WHY: руду продают только на своей базе, домашней или точке-базе: несёшь добычу через поле, и
    // WHY: риск живёт на дороге. Магазин в ничейной зоне продаёт, но не скупает
    public static void sell(ServerPlayer player) {
        if (!ready(player, ModuleId.SELL)) return;
        if (BaseRules.sellAtBases() && BaseNetwork.at(player) == null) {
            deny(player, "zones.shop.error.sell_at_base");
            return;
        }

        SellManager.SellResult result = SellManager.sellAllItems(player);
        if (result.totalItemsSold == 0) {
            deny(player, "zones.shop.error.nothing_to_sell");
            return;
        }

        player.sendSystemMessage(Component.translatable("zones.shop.sold",
                result.totalItemsSold, Wallet.amountText(result.totalCurrencyEarned)).withStyle(ChatFormatting.GREEN));
    }

    // WHY: связка бывает больше предела стопки (64 жемчуга при пределе 16), и не влезшее падает под
    // WHY: ноги стопками предельного размера: пакет слота пишет количество байтом
    private static void givePurchase(ServerPlayer player, ItemStack purchase) {
        player.getInventory().add(purchase);
        int perStack = Math.max(1, purchase.getMaxStackSize());
        while (!purchase.isEmpty()) {
            player.drop(purchase.split(perStack), false);
        }
    }

    private static void deny(ServerPlayer player, String key, Object... args) {
        player.sendSystemMessage(Component.translatable(key, args).withStyle(ChatFormatting.RED));
    }
}
