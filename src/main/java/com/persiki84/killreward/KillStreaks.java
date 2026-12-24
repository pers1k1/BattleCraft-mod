package com.persiki84.killreward;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

// WHY: серия копится только из оплаченных убийств: тимкилл и повтор той же жертвы не идут, иначе
// WHY: голову фармили бы со второго аккаунта. Любая смерть серию обрывает, конец и старт матча тоже
public final class KillStreaks {
    private static final Map<UUID, Integer> streaks = new HashMap<>();

    private KillStreaks() {}

    public static int end(UUID player) {
        Integer streak = streaks.remove(player);
        return streak == null ? 0 : streak;
    }

    public static int extend(UUID player) {
        return streaks.merge(player, 1, Integer::sum);
    }

    public static boolean wanted(int streak) {
        return KillRewardMod.bountyStreak > 0 && streak >= KillRewardMod.bountyStreak;
    }

    public static void clear() {
        streaks.clear();
    }
}
