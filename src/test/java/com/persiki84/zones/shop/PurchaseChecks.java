package com.persiki84.zones.shop;

import static com.persiki84.battlecraft.mode.RegressionChecks.check;

public final class PurchaseChecks {
    public static void run() {
        for (int bundle = 1; bundle <= ShopEntry.BUNDLE_LIMIT; ++bundle) {
            for (int room = 0; room <= 100; ++room) {
                int units = ShopTransactions.bundlesIn(room, bundle);
                check(units * bundle <= room && (units + 1) * bundle > room, "whole bundles");
            }
        }
    }
}
