package io.github.hollow.models;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

public class FireballModel {
    private final Vector2 position;
    private final Vector2 velocity;
    private final Rectangle bounds;
    private final float facingDirection;
    private float stateTime;
    private final int damage;
    private final boolean isShadow;

    private static final float WIDTH = 360;
    private static final float HEIGHT = 180;
    private static final float SPEED = 2000;

    public FireballModel(float x, float y, float facingDirection, int damage, boolean isShadow) {
        position = new Vector2(x, y);
        velocity = new Vector2(facingDirection * SPEED, 0);
        bounds = new Rectangle(x, y, WIDTH, HEIGHT);
        this.facingDirection = facingDirection;
        stateTime = 0;
        this.damage = damage;
        this.isShadow = isShadow;
    }

    public void update(float delta) {
        stateTime += delta;
        position.add(velocity.x * delta, velocity.y * delta);
        bounds.setPosition(position);
    }

    public Vector2 getPosition() {
        return position;
    }

    public Vector2 getVelocity() {
        return velocity;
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

    public boolean isShadow() {
        return isShadow;
    }
}
