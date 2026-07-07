package io.github.hollow.models;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

public class ScreamModel {
    private final Vector2 position;
    private final Rectangle bounds;
    private final float facingDirection;
    private float stateTime;
    private final int damage;

    private static final float WIDTH = 600;
    private static final float HEIGHT = 700;
    private static final float MAX_SCREAM_DURATION = 0.5f;

    public ScreamModel(float x, float y, float facingDirection, int damage) {
        position = new Vector2(x, y);
        bounds = new Rectangle(x, y, WIDTH, HEIGHT);
        this.facingDirection = facingDirection;
        stateTime = 0;
        this.damage = damage;
    }

    public void update(float delta) {
        stateTime += delta;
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

    public int getDamage() {
        return damage;
    }

    public static float getMaxScreamDuration() {
        return MAX_SCREAM_DURATION;
    }
}
