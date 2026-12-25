package com.persiki84.battlecraft.client.island;

import com.persiki84.battlecraft.client.lyrics.Lyrics;
import com.persiki84.battlecraft.client.media.MediaTrack;

final class LyricTimeline {
    private static final long SEEK_MS = 650L;
    private static final long MAX_LEAD_MS = 260L;
    private static final long FINISH_MARGIN_MS = 40L;
    private MediaTrack previous = MediaTrack.NONE;
    private long frame;
    private double position;
    private boolean running;
    private boolean jumped;

    long time(MediaTrack track, long now, boolean stalled) {
        boolean advancing = track.playing() && !stalled && !track.loading();
        long elapsed = Math.max(0L, now - frame);
        long sample = advancing ? track.elapsedMs(now) : track.positionMs();
        double expected = position + (running ? elapsed : 0L);
        double drift = sample - expected;
        boolean frozen = track.playing() && !advancing && track.sameTrack(previous);
        jumped = !track.sameTrack(previous) || !frozen && Math.abs(drift) > SEEK_MS || now < frame;
        if (jumped || !track.playing()) {
            position = sample;
        } else if (advancing) {
            // Correct small SMTC updates without rewinding a sung syllable.
            double limit = 0.35 * elapsed;
            double correction = drift * -Math.expm1(-elapsed / 125.0);
            position = expected + Math.max(-limit, Math.min(limit, correction));
        }
        if (track.durationMs() > 0) position = Math.min(position, track.durationMs());
        frame = now;
        running = advancing;
        previous = track;
        return Math.round(position);
    }

    boolean jumped() {
        return jumped;
    }

    // Only the immediate successor can be anticipated. A fixed lookahead skipped short lines.
    static int lineAt(Lyrics lyrics, long at) {
        int current = lyrics.lineAt(at);
        int next = current + 1;
        return next < lyrics.lines().size() && at >= enters(lyrics, next) ? next : current;
    }

    static long finishBy(Lyrics lyrics, int index) {
        if (index + 1 >= lyrics.lines().size()) return Long.MAX_VALUE;
        long exit = enters(lyrics, index + 1);
        long span = Math.max(0L, exit - lyrics.lines().get(index).startMs());
        return exit - Math.min(FINISH_MARGIN_MS, span / 8);
    }

    private static long enters(Lyrics lyrics, int index) {
        long start = lyrics.lines().get(index).startMs();
        if (index == 0) return start - MAX_LEAD_MS;
        long gap = start - lyrics.lines().get(index - 1).startMs();
        return start - Math.min(MAX_LEAD_MS, Math.max(0L, gap / 4));
    }
}
