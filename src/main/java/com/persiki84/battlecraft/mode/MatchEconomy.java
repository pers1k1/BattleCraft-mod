package com.persiki84.battlecraft.mode;

import com.persiki84.battlecraft.LobbyRoster;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

// WHY: денежные правила идущего матча живут в одном месте: доход точки по режиму, догонялка отстающим
// WHY: и доля меньшей команды. Множители пересчитываются раз в секунду, а начисление, перелёт и HUD
// WHY: читают готовое. Множитель меньшей команды идёт на доход каждой точки, поэтому команда с большим
// WHY: числом точек всё равно зарабатывает больше: выравнивается только разница в людях
public final class MatchEconomy {
    private static final float PERCENT = 100.0f;

    private static final Set<String> trailing = new HashSet<>();
    private static final Map<String, Float> crowd = new HashMap<>();

    private MatchEconomy() {}

    // WHY: в лобби доход «по режиму» показывается по режиму по умолчанию: его увидит игрок, если голос
    // WHY: ничего не сдвинет
    public static int pointIncome(boolean base) {
        MatchMode running = MatchScore.mode();
        MatchMode mode = running != null ? running : ModeBook.mode(ModeBook.active());
        return base ? mode.baseIncome() : mode.pointIncome();
    }

    public static int scaledIncome(@Nullable String team, int amount) {
        return Math.round(amount * incomeFactor(team));
    }

    public static float incomeFactor(@Nullable String team) {
        MatchMode mode = MatchScore.mode();
        if (mode == null || team == null) return 1.0f;
        float catchUp = trailing.contains(team) ? 1.0f + mode.catchUpBonus() / PERCENT : 1.0f;
        return crowdFactor(team) * catchUp;
    }

    public static int bonusPercent(@Nullable String team) {
        return Math.round((incomeFactor(team) - 1.0f) * PERCENT);
    }

    public static boolean trailing(@Nullable String team) {
        return team != null && trailing.contains(team);
    }

    public static float crowdFactor(@Nullable String team) {
        return team == null ? 1.0f : crowd.getOrDefault(team, 1.0f);
    }

    // WHY: меньшая команда перебрасывается между базами быстрее в той же доле, в какой больше получает
    public static int travelCooldown(@Nullable String team, int seconds) {
        return Math.round(seconds / crowdFactor(team));
    }

    public static int armedLimit() {
        MatchMode mode = MatchScore.mode();
        return mode == null ? ModeLimits.NO_LIMIT : mode.armedLimit();
    }

    public static int airLimit() {
        MatchMode mode = MatchScore.mode();
        return mode == null ? ModeLimits.NO_LIMIT : mode.airLimit();
    }

    static void clear() {
        trailing.clear();
        crowd.clear();
    }

    // WHY: отстающей команда считается, только когда лидер набрал порог: иначе счёт 1:0 на первой
    // WHY: минуте уже давал бонус, и метка мигала бы весь первый обмен
    static Set<String> trailingNow(MatchMode mode, List<String> teams) {
        Set<String> behind = new HashSet<>();
        if (mode.catchUpGap() <= 0 || mode.catchUpBonus() <= 0) return behind;
        int leader = 0;
        for (String team : teams) leader = Math.max(leader, MatchScore.scoreOf(team));
        if (leader <= 0 || leader < mode.catchUpFloor()) return behind;
        long line = (long) leader * (100 - mode.catchUpGap());
        for (String team : teams) {
            if (100L * MatchScore.scoreOf(team) < line) behind.add(team);
        }
        return behind;
    }

    static Map<String, Float> crowdNow(MatchMode mode, Map<String, List<ServerPlayer>> roster) {
        Map<String, Float> factors = new HashMap<>();
        int biggest = 0;
        for (List<ServerPlayer> members : roster.values()) biggest = Math.max(biggest, members.size());
        float share = mode.smallTeamShare() / PERCENT;
        for (Map.Entry<String, List<ServerPlayer>> entry : roster.entrySet()) {
            int size = entry.getValue().size();
            if (size <= 0 || size >= biggest || share <= 0.0f) continue;
            factors.put(entry.getKey(), 1.0f + share * ((float) biggest / size - 1.0f));
        }
        return factors;
    }

    static boolean apply(Set<String> behind, Map<String, Float> factors) {
        if (trailing.equals(behind) && crowd.equals(factors)) return false;
        trailing.clear();
        trailing.addAll(behind);
        crowd.clear();
        crowd.putAll(factors);
        return true;
    }

    static Map<String, List<ServerPlayer>> roster(MinecraftServer server) {
        Map<String, List<ServerPlayer>> roster = LobbyRoster.byTeam(server, LobbyRoster.pool(server));
        roster.values().removeIf(List::isEmpty);
        return roster;
    }
}
