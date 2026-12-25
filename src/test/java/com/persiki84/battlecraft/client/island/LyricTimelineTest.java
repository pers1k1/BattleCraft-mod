package com.persiki84.battlecraft.client.island;

import com.persiki84.battlecraft.client.lyrics.LyricLine;
import com.persiki84.battlecraft.client.lyrics.LyricWord;
import com.persiki84.battlecraft.client.lyrics.Lyrics;
import com.persiki84.battlecraft.client.media.MediaSource;
import com.persiki84.battlecraft.client.media.MediaTrack;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class LyricTimelineTest {
    private static MediaTrack sample(String label, boolean playing, long position, long now) {
        return new MediaTrack(MediaSource.GENERIC, MediaSource.GENERIC, "fixture", label, "", "test",
                playing, false, position, 120000, now, 0, 0);
    }

    @Test
    public void correctSmallClockErrorsWithoutRewinding() {
        for (int fps : new int[]{30, 60, 144, 240}) {
            LyricTimeline clock = new LyricTimeline();
            long last = clock.time(sample("A", true, 5000, 0), 0, false);
            for (int frame = 1; frame <= fps * 2; frame++) {
                long t = Math.round(frame * 1000.0 / fps);
                long pos = clock.time(sample("A", true, 5000 + t - (t >= 500 ? 160 : 0), t), t, false);
                assertTrue(pos >= last);
                assertFalse(clock.jumped());
                last = pos;
            }
            assertEquals(6840L, last, 2.0);
        }
    }

    @Test
    public void pauseBufferSeekAndChangeTrack() {
        LyricTimeline clock = new LyricTimeline();
        assertEquals(4100, clock.time(sample("A", true, 4000, 100), 200, false));
        assertEquals(4100, clock.time(sample("A", false, 4100, 200), 3500, false));
        assertEquals(4100, clock.time(sample("A", true, 4100, 3500), 4200, true));
        assertEquals(4100, clock.time(sample("A", true, 4100, 3500), 8200, true));
        assertEquals(24000, clock.time(sample("A", true, 24000, 8300), 8300, false));
        assertTrue(clock.jumped());
        assertEquals(3000, clock.time(sample("A", true, 3000, 8400), 8400, false));
        assertTrue(clock.jumped());
        assertEquals(2990, clock.time(sample("B", true, 2990, 8500), 8500, false));
        assertTrue(clock.jumped());
    }

    @Test
    public void shortAdjacentLinesHaveTimeToFinish() {
        Lyrics lyrics = new Lyrics(List.of(
                new LyricLine(1000, 1180, "One", List.of()),
                new LyricLine(1180, 1290, "Two", List.of()),
                new LyricLine(1290, 4200, "Three", List.of())));
        assertEquals(-1, LyricTimeline.lineAt(lyrics, 700));
        for (int index = 0; index < 2; index++) {
            LyricLine line = lyrics.lines().get(index);
            long last = LyricTimeline.finishBy(lyrics, index);
            assertTrue(last > line.startMs());
            assertEquals(index, LyricTimeline.lineAt(lyrics, line.startMs()));
            assertEquals(index, LyricTimeline.lineAt(lyrics, last));
            LineSweep sweep = new LineSweep();
            sweep.load(line, last);
            sweep.time(last);
            assertEquals(1.0f, sweep.lit(line.text().length() - 1), 0.0001f);
        }
        assertEquals(Long.MAX_VALUE, LyricTimeline.finishBy(lyrics, 2));
        assertEquals(-1, LyricTimeline.lineAt(Lyrics.NONE, 3400));
    }

    @Test
    public void wordBoundariesAndHeldGlyphsAreReversible() {
        LineSweep sweep = new LineSweep();
        sweep.load(new LyricLine(1000, 3500, "ABC XY", List.of(
                new LyricWord(1000, 2600, 0, 3), new LyricWord(2900, 3500, 4, 2))), 3500);
        sweep.time(1850);
        assertTrue(sweep.held(0) > 0.0f);
        assertEquals(0.0f, sweep.lit(4), 0.0f);
        float head = sweep.head();
        sweep.time(3600);
        assertEquals(1.0f, sweep.lit(5), 0.0f);
        assertEquals(0.0f, sweep.held(0), 0.0f);
        sweep.time(1850);
        assertEquals(head, sweep.head(), 0.0f);
    }
}
