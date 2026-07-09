package io.github.hollow.models;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

public class ZoteModel {
    public enum State { IDLE, TALKING, ATTACK, FALL, GET_UP, ROLL, TURN }

    private Vector2 position;
    private Vector2 velocity;
    private State currentState;
    private float stateTime;

    private Rectangle bounds;
    private Rectangle hitbox;
    private Rectangle swordHitbox;

    private int facingDirection;
    private boolean isAggro;
    private float aggroTimer;
    private float actionTimer;

    private float invulnerabilityTimer;

    private float recoilTimer = 0f;

    public ZoteModel(float x, float y) {
        position = new Vector2(x, y);
        velocity = new Vector2(0, 0);
        currentState = State.IDLE;
        facingDirection = -1;

        bounds = new Rectangle(x, y, 300, 200);
        hitbox = new Rectangle(x + 110, y, 80, 100);
        swordHitbox = new Rectangle(0, 0, 70, 100);
    }

    public void takeHitFromPlayer() {
        isAggro = true;
        aggroTimer = 10.0f;
        currentState = State.ROLL;
        stateTime = 0f;
        velocity.y = 450f;
    }

    public void knockbackFromSwordCollision() {
        isAggro = true;
        aggroTimer = 10;
        currentState = State.ROLL;
        stateTime = 0;
        velocity.y = 450;
        invulnerabilityTimer = 0.5f;
    }

    public Vector2 getPosition() {
        return position;
    }

    public Vector2 getVelocity() {
        return velocity;
    }

    public State getCurrentState() {
        return currentState;
    }

    public void setCurrentState(State state) {
        if (this.currentState != state) {
            this.currentState = state;
            this.stateTime = 0f;
        }
    }

    public float getStateTime() {
        return stateTime;
    }

    public void addStateTime(float delta) {
        this.stateTime += delta;
    }

    public Rectangle getBounds() {
        return bounds;
    }

    public Rectangle getHitbox() {
        return hitbox;
    }

    public Rectangle getSwordHitbox() {
        return swordHitbox;
    }

    public int getFacingDirection() {
        return facingDirection;
    }

    public void setFacingDirection(int dir) {
        this.facingDirection = dir;
    }

    public boolean isAggro() {
        return isAggro;
    }

    public void setAggro(boolean aggro) {
        isAggro = aggro;
    }

    public float getAggroTimer() {
        return aggroTimer;
    }

    public void decreaseAggroTimer(float delta) {
        this.aggroTimer -= delta;
    }

    public float getActionTimer() {
        return actionTimer;
    }

    public void setActionTimer(float t) {
        actionTimer = t;
    }

    public void decreaseActionTimer(float delta) {
        actionTimer -= delta;
    }

    public float getInvulnerabilityTimer() {
        return invulnerabilityTimer;
    }

    public void setInvulnerabilityTimer(float invulnerabilityTimer) {
        this.invulnerabilityTimer = invulnerabilityTimer;
    }

    public float getRecoilTimer() {
        return recoilTimer;
    }

    public void setRecoilTimer(float recoilTimer) {
        this.recoilTimer = recoilTimer;
    }

    public void decreaseRecoilTimer(float delta) {
        recoilTimer -= delta;
    }
}
