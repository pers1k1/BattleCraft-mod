package com.persiki84.battlecraft.mode;

import com.persiki84.battlecraft.bases.S2CBasesPacket;
import com.persiki84.battlecraft.client.island.IslandMorph;
import com.persiki84.battlecraft.vehicles.QuotaChecks;
import com.persiki84.minimap.MapIdentity;
import com.persiki84.zones.shop.PurchaseChecks;
import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;

import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.TemporaryFolder;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public final class RegressionChecks {
    @Rule
    public TemporaryFolder temporary = new TemporaryFolder();

    public static void check(boolean ok, String name) {
        if (!ok) throw new AssertionError(name);
    }

    @Test
    public void purchases() {
        PurchaseChecks.run();
    }

    @Test
    public void vehicles() throws Exception {
        QuotaChecks.run(temporary.newFolder().toPath());
    }

    @Test
    public void packets() {
        FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
        try {
            for (int mask = 0; mask < 16; ++mask) {
                S2CBasesPacket before = new S2CBasesPacket(List.of(), (mask & 1) != 0, (mask & 2) != 0,
                        (mask & 4) != 0, (mask & 8) != 0);
                S2CBasesPacket.encode(before, buffer);
                S2CBasesPacket after = S2CBasesPacket.decode(buffer);
                check(!buffer.isReadable() && before.respawn == after.respawn && before.travel == after.travel
                        && before.shop == after.shop && before.sellAtBases == after.sellAtBases, "base flags");
                buffer.clear();
            }
            S2CMatchScorePacket.encode(S2CMatchScorePacket.idle(), buffer);
            check(!S2CMatchScorePacket.decode(buffer).running && !buffer.isReadable(), "idle");
            var list = List.of(new S2CMatchScorePacket.Team("Red", 128, 27),
                    new S2CMatchScorePacket.Team("Blue", 45, 0));
            for (int size = 0; size <= list.size(); size++) {
                buffer.clear();
                var teams = list.subList(0, size);
                S2CMatchScorePacket.encode(new S2CMatchScorePacket(true, 1, 150, 35, -1, teams), buffer);
                var decoded = S2CMatchScorePacket.decode(buffer);
                check(!buffer.isReadable() && decoded.teams.equals(teams) && decoded.scoreTarget == 150
                        && decoded.mode == 1 && decoded.running && decoded.capMinutes == 35, "score");
            }
        } finally {
            buffer.release();
        }
    }

    @Test
    public void economy() {
        MatchMode mode = MatchMode.defaults(ModeId.MAIN);
        MatchScore.begin(mode);
        MatchScore.add("large", 100);
        MatchScore.add("small", 79);
        var behind = MatchEconomy.trailingNow(mode, List.of("large", "small"));
        MatchEconomy.apply(behind, MatchEconomy.crowdNow(mode, Map.of(
                "large", Arrays.asList(null, null), "small", Collections.singletonList(null))));
        check(MatchEconomy.scaledIncome("small", 40) == 75, "combined income");
        check(MatchEconomy.travelCooldown("small", 60) == 40, "travel");
        check(MatchEconomy.travelCooldown("large", 60) == 60, "unboosted travel");
        check(MatchEconomy.bonusPercent("small") == 88, "income display");
        MatchEconomy.clear();
        for (int gap = 1; gap <= 100; ++gap) {
            mode.catchUpGap(gap);
            for (int delta = -1; delta <= 1; ++delta) {
                int score = 100 - gap + delta;
                if (score < 0) continue;
                MatchScore.begin(mode);
                MatchScore.add("leader", 100);
                MatchScore.add("other", score);
                boolean result = MatchEconomy.trailingNow(mode, List.of("leader", "other")).contains("other");
                check(result == (delta < 0), "catch-up " + gap + " / " + score);
            }
        }
        MatchScore.end();
    }

    @Test
    public void identities() {
        check(!MapIdentity.directory("world", "Мир1").equals(MapIdentity.directory("world", "Лес1")), "world");
        check(!MapIdentity.directory("team", "red.one").equals(MapIdentity.directory("team", "red_one")), "team");
        check(!MapIdentity.directory("team", "Red").equalsIgnoreCase(MapIdentity.directory("team", "red")), "NTFS");
        check(!MapIdentity.directory("world", "abc").equals(MapIdentity.directory("server", "abc")), "scope");
    }

    @Test
    public void islandLeadDoesNotConsumeAnExtraFrame() {
        for (int fps : new int[]{30, 60, 120, 240}) {
            IslandMorph morph = new IslandMorph();
            for (int i = 0; i < fps / 5; i++) morph.advance(true, 1.0f / fps);
            check(morph.shape() > 0.025f && morph.shape() < 0.055f, "opening after 200 ms at " + fps);
            check(morph.separation() == 0.0f, "satellite joined before expansion");
            check(morph.ink() < 0.05f, "text hidden at crossover");
        }
    }

    @Test
    public void animation() {
        for (int fps : new int[]{30, 60, 144, 240}) {
            IslandMorph morph = new IslandMorph();
            for (int i = 0; i < fps * 5; i++) {
                float t = (float) i / fps;
                morph.advance(t < 0.21f || (t > 0.26f && t < 2.5f), 1.0f / fps);
                check(morph.width(70, 180) > 0 && morph.height(18, 88) > 0 && morph.blur() >= 0
                        && morph.blur() <= 1 && Math.abs(morph.pill() + morph.card() - 1) < 0.001f, "island");
                if (i == fps * 2) check(morph.opened(), "settled open");
            }
            check(morph.separation() == 1.0f, "satellite restored");
            check(morph.resting() && !morph.opened() && morph.blur() == 0, "settled closed");
        }
    }
}
