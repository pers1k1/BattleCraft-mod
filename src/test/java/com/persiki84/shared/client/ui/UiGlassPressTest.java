package com.persiki84.shared.client.ui;

import org.junit.Test;

import static org.junit.Assert.*;

public final class UiGlassPressTest {
    @Test
    public void shortClickStillShowsGlassAndReturnsToWhite() {
        for (int fps : new int[]{15, 30, 60, 120, 144, 240}) {
            UiGlassPress press = new UiGlassPress();
            press.begin();
            float first = press.advance(false, 1.0f / fps);
            assertTrue(first > 0.0f && first < 0.15f);
            float peak = first;
            for (int i = 0; i < fps; i++) {
                float value = press.advance(false, 1.0f / fps);
                assertTrue(value >= 0.0f && value <= 1.0f);
                peak = Math.max(peak, value);
            }
            assertTrue("peak at " + fps, peak > 0.80f);
            assertEquals(0.0f, press.get(), 0.0f);
        }
    }

    @Test
    public void dragAndReleaseHaveConsistentTiming() {
        for (int fps : new int[]{30, 60, 120, 144, 240}) {
            UiGlassPress press = new UiGlassPress();
            press.begin();
            press.advance(true, 0.1f);
            assertTrue(press.get() < 0.15f);
            for (int i = 0; i < fps / 2; i++) {
                float last = press.get();
                assertTrue(press.advance(true, 1.0f / fps) >= last);
            }
            assertEquals(1.0f, press.get(), 0.001f);
            for (int i = 0; i < fps / 10; i++) {
                float last = press.get();
                assertTrue(press.advance(false, 1.0f / fps) <= last);
            }
            assertEquals(0.33f, press.get(), 0.02f);
        }
    }

    @Test
    public void rebuildingAndReversingDoNotResetTheLens() {
        UiGlassPress press = new UiGlassPress();
        press.begin();
        for (int i = 0; i < 10; i++) press.advance(true, 0.016f);
        press.advance(false, 0.048f);
        float halfway = press.get();
        press.begin();
        UiGlassPress copy = new UiGlassPress();
        copy.take(press);
        assertEquals(halfway, copy.advance(false, Float.NaN), 0.0f);
        assertEquals(halfway, copy.advance(true, 0.0f), 0.0f);
        for (int i = 0; i < 50; i++) {
            float last = copy.get();
            assertEquals(press.advance(false, 0.016f), copy.advance(false, 0.016f), 0.0f);
            assertTrue(Math.abs(copy.get() - last) < 0.19f);
        }
        copy.begin();
        copy.reset();
        assertEquals(0.0f, copy.advance(false, 0.016f), 0.0f);
    }
}
