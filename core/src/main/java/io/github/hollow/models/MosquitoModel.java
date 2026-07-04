package io.github.hollow.models;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

public class MosquitoModel {
    public enum State { IDLE, TURN, ANTICIPATE, ATTACK, DEATH_AIR, DEATH_LAND }

    private Vector2 position;
    private Vector2 velocity;
    private Rectangle bounds;
    private State currentState;

    private float stateTime;
    private int facingDirection;
    private int health;
    private float invulnerabilityTimer = 0;

    private static final float WIDTH = 240f;
    private static final float HEIGHT = 180f;
    private static final int MAX_HEALTH = 11;

    private float rotation = 0;

    private float knockbackTimer = 0;
    private final Vector2 knockbackVelocity = new Vector2();

    public MosquitoModel(float x, float y) {
        this.position = new Vector2(x, y);
        this.velocity = new Vector2(0, 0);
        this.bounds = new Rectangle(x, y, WIDTH, HEIGHT);
        this.currentState = State.IDLE;
        this.facingDirection = -1;
        this.health = MAX_HEALTH;
        this.stateTime = 0f;
    }

    public void updateStateTime(float delta) {
        this.stateTime += delta;
    }

    public void changeState(State newState) {
        if (this.currentState != newState) {
            this.currentState = newState;
            this.stateTime = 0f;
        }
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

    public State getCurrentState() {
        return currentState;
    }

    public float getStateTime() {
        return stateTime;
    }

    public int getFacingDirection() {
        return facingDirection;
    }

    public void setFacingDirection(int dir) {
        this.facingDirection = dir;
    }

    public int getHealth() {
        return health;
    }

    public void setHealth(int health) {
        this.health = health;
    }

    public float getRotation() {
        return rotation;
    }

    public void setRotation(float rotation) {
        this.rotation = rotation;
    }

    public float getInvulnerabilityTimer() {
        return invulnerabilityTimer;
    }

    public void setInvulnerabilityTimer(float invulnerabilityTimer) {
        this.invulnerabilityTimer = invulnerabilityTimer;
    }

    public float getKnockbackTimer() {
        return knockbackTimer;
    }

    public void setKnockbackTimer(float knockbackTimer) {
        this.knockbackTimer = knockbackTimer;
    }

    public Vector2 getKnockbackVelocity() {
        return knockbackVelocity;
    }
}
