package com.persiki84.shared.client.ui;

public final class UiGlassPress {
    private static final float CONTACT_SECONDS = 0.105f;
    private static final float FIRST_FRAME = 1.0f / 60.0f;
    private static final float PRESS_RATE = 37.0f;
    private static final float RELEASE_RATE = 23.0f;

    private float value;
    private float velocity;
    private float contact;
    private boolean fresh;

    public void begin() {
        contact = CONTACT_SECONDS;
        fresh = true;
    }

    public float get() {
        return value;
    }

    public void reset() {
        value = velocity = contact = 0.0f;
        fresh = false;
    }

    public void take(UiGlassPress previous) {
        value = previous.value;
        velocity = previous.velocity;
        contact = previous.contact;
        fresh = previous.fresh;
    }

    public float advance(boolean held, float seconds) {
        if (seconds <= 0.0f || !Float.isFinite(seconds)) return value;
        // WHY: дельта первого кадра включает время до клика. При просадке FPS линза сразу становилась прозрачной.
        float dt = fresh ? Math.min(seconds, FIRST_FRAME) : seconds;
        fresh = false;
        float down = held ? dt : Math.min(contact, dt);
        contact = Math.max(0.0f, contact - dt);
        if (down > 0.0f) approach(1.0f, PRESS_RATE, down);
        if (dt > down) approach(0.0f, RELEASE_RATE, dt - down);
        return value;
    }

    // WHY: точное решение критически затухающей пружины сохраняет скорость при обратном клике.
    private void approach(float target, float rate, float seconds) {
        if (target == value && velocity == 0.0f) return;
        float offset = value - target;
        float slope = velocity + rate * offset;
        float decay = (float) Math.exp(-rate * seconds);
        value = target + (offset + slope * seconds) * decay;
        velocity = (velocity - rate * slope * seconds) * decay;
        if (Math.abs(value - target) < 0.0005f && Math.abs(velocity) < 0.005f) {
            value = target;
            velocity = 0.0f;
        }
    }
}
