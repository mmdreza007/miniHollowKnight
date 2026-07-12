package io.github.hollow.models;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

public abstract class EnemyModel {
    protected Vector2 position;
    protected Vector2 velocity;
    protected Rectangle bounds;

    protected float stateTime;
    protected int facingDirection;
    protected int health;
    protected int maxHealth;

    protected float invulnerabilityTimer = 0;
    protected float spellInvulnerabilityTimer = 0;
    protected float knockbackTimer = 0;
    protected final Vector2 knockbackVelocity = new Vector2();

    public EnemyModel(float x, float y, float width, float height, int maxHealth) {
        this.position = new Vector2(x, y);
        this.velocity = new Vector2(0, 0);
        this.bounds = new Rectangle(x, y, width, height);
        this.stateTime = 0;
        this.facingDirection = -1;
        this.health = maxHealth;
        this.maxHealth = maxHealth;
    }

    public abstract boolean isDead();

    public abstract void onNailHit(int damage, int attackDirection, float sourceCenterX, boolean hasHeavyBlow,
                                   float playerFacingDir, Save save);

    public abstract void onDashHit(int damage, Save save);

    public abstract void onFireballHit(int damage, float facingDirection, float fireballCenterX, Save save);

    public abstract void onScreamHit(int damage, float playerCenterX, Save save);

    public Rectangle getHitbox() {
        return bounds;
    }

    public void update(float delta) {
        stateTime += delta;
        invulnerabilityTimer -= delta;
        knockbackTimer -= delta;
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

    public float getStateTime() {
        return stateTime;
    }

    public void setStateTime(float stateTime) {
        this.stateTime = stateTime;
    }

    public int getFacingDirection() {
        return facingDirection;
    }

    public void setFacingDirection(int facingDirection) {
        this.facingDirection = facingDirection;
    }

    public int getHealth() {
        return health;
    }

    public void setHealth(int health) {
        this.health = health;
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

    public float getSpellInvulnerabilityTimer() {
        return spellInvulnerabilityTimer;
    }

    public void setSpellInvulnerabilityTimer(float spellInvulnerabilityTimer) {
        this.spellInvulnerabilityTimer = spellInvulnerabilityTimer;
    }
}
