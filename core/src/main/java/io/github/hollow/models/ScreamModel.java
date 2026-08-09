package io.github.hollow.models;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

public class ScreamModel {
    private final Vector2 position;
    private final Rectangle bounds;
    private final float facingDirection;
    private float stateTime;
    private final boolean isShadow;

    private static final float WIDTH = 600;
    private static final float HEIGHT = 700;
    private static final float MAX_SCREAM_DURATION = 0.5f;

    private static final int TICK_COUNT = 3;
    private static final float TICK_INTERVAL = MAX_SCREAM_DURATION / TICK_COUNT;

    private final int[] tickDamage;
    private final boolean[] tickFired = new boolean[TICK_COUNT];

    public ScreamModel(float x, float y, float facingDirection, int totalDamage, boolean isShadow) {
        position = new Vector2(x, y);
        bounds = new Rectangle(x, y, WIDTH, HEIGHT);
        this.facingDirection = facingDirection;
        stateTime = 0;
        this.tickDamage = splitDamage(totalDamage, TICK_COUNT);
        this.isShadow = isShadow;
    }

    private static int[] splitDamage(int totalDamage, int ticks) {
        int[] result = new int[ticks];
        int base = totalDamage / ticks;
        int remainder = totalDamage % ticks;
        for (int i = 0; i < ticks; i++) {
            result[i] = base + (i < remainder ? 1 : 0);
        }
        return result;
    }

    public void update(float delta) {
        stateTime += delta;
    }

    public int pollNextTickDamage() {
        for (int i = 0; i < TICK_COUNT; i++) {
            if (!tickFired[i] && stateTime >= i * TICK_INTERVAL) {
                tickFired[i] = true;
                return tickDamage[i];
            }
        }
        return 0;
    }

    public Rectangle getBounds() {
        return bounds;
    }

    public float getFacingDirection() {
        return facingDirection;
    }

    public float getStateTime() {
        return stateTime;
    }

    public boolean isShadow() {
        return isShadow;
    }

    public static float getMaxScreamDuration() {
        return MAX_SCREAM_DURATION;
    }
}
