package io.github.hollow.Controllers;

import com.badlogic.gdx.math.MathUtils;

public class ScreenShake {
    private static float duration = 0f;
    private static float timer = 0f;
    private static float magnitude = 0f;

    public static void trigger(float magnitude, float duration) {
        magnitude *= 2;
        if (timer <= 0 || magnitude >= ScreenShake.magnitude) {
            ScreenShake.magnitude = magnitude;
            ScreenShake.duration = duration;
            ScreenShake.timer = duration;
        }
    }

    public static void update(float delta) {
        if (timer > 0) {
            timer -= delta;
            if (timer < 0)
                timer = 0;
        }
    }

    public static float getOffsetX() {
        if (timer <= 0f)
            return 0f;

        float pct = timer / duration;

        return MathUtils.random(-1f, 1f) * magnitude * pct;
    }

    public static float getOffsetY() {
        if (timer <= 0)
            return 0;

        float pct = timer / duration;

        return MathUtils.random(-1f, 1f) * magnitude * pct;
    }
}
