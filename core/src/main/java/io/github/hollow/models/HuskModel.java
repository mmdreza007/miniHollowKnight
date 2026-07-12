package io.github.hollow.models;

import com.badlogic.gdx.math.Rectangle;
import io.github.hollow.Controllers.AchievementManager;
import io.github.hollow.models.enums.EnemyType;

import java.lang.ref.PhantomReference;
import java.util.function.BinaryOperator;

public class HuskModel extends EnemyModel {

    public enum State {
        WALKING,
        IDLE,
        CHARGING,
        TURN,
        DEATH
    }

    private State currentState;
    private static final float WIDTH = 200;
    private static final float HEIGHT = 200;
    private static final int MAX_HEALTH = 16;

    private static final float PATROL_SPEED = 160;
    private static final float CHARGE_SPEED = 500;

    private final float patrolDuration = 6;
    private final float restDuration = 1.5f;

    private boolean isKnockbackActive = false;
    private float knockbackTimer = 0;
    private float knockbackVelX = 0;
    private static final float KNOCKBACK_DURATION = 0.2f;

    public HuskModel(float x, float y) {
        super(x, y, WIDTH, HEIGHT, MAX_HEALTH);
        currentState = State.WALKING;
        velocity.x = -PATROL_SPEED;
        facingDirection = -1;
    }

    public State getCurrentState() {
        return currentState;
    }

    public void setCurrentState(State currentState) {
        if (this.currentState != currentState) {
            this.currentState = currentState;
            stateTime = 0;
        }
    }

    public float getPatrolDuration() {
        return patrolDuration;
    }

    public float getRestDuration() {
        return restDuration;
    }

    public static float getPatrolSpeed() {
        return PATROL_SPEED;
    }

    public static float getChargeSpeed() {
        return CHARGE_SPEED;
    }

    @Override
    public Rectangle getHitbox() {
        float paddingX = bounds.width * 0.3f;
        float paddingY = bounds.height * 0.5f;
        Rectangle hitbox = new Rectangle(
            bounds.x + paddingX, bounds.y + 15 , bounds.width - 2 * paddingX,
            bounds.height - paddingY);
        return hitbox;
    }

    @Override
    public boolean isDead() {
        return currentState == State.DEATH;
    }

    @Override
    public void onNailHit(int damage, int attackDirection, float sourceCenterX, boolean hasHeavyBlow,
                          float playerFacingDir, Save save) {
        takeDamage(damage, sourceCenterX, hasHeavyBlow, save);
        invulnerabilityTimer = 0.25f;
    }

    @Override
    public void onDashHit(int damage, Save save) {
        health -= damage;
        if(health <= 0) {
            setCurrentState(State.DEATH);
            save.setKillCount(save.getKillCount() + 1);
            AchievementManager.onEnemyKilled(save, EnemyType.HUSK);
            AppModel.getInstance().save();
        }

        this.invulnerabilityTimer = 0.25f;
    }

    @Override
    public void onFireballHit(int damage, float facingDirection, float fireballCenterX, Save save) {
        takeDamage(damage, fireballCenterX, false, save);
        spellInvulnerabilityTimer = 0.35f;
    }

    @Override
    public void onScreamHit(int damage, float playerCenterX, Save save) {
        takeDamage(damage, playerCenterX, false, save);
        spellInvulnerabilityTimer = 0.5f;
    }

    public void takeDamage(int damage, float sourceCenterX, boolean hasHeavyBlow, Save save) {
        if(currentState == State.DEATH)
            return;

        this.health -= damage;

        if (this.health <= 0) {
            setCurrentState(State.DEATH);

            save.setKillCount(save.getKillCount() + 1);
            AchievementManager.onEnemyKilled(save, EnemyType.HUSK);
            AppModel.getInstance().save();

            return;
        }

        if (getCurrentState() == State.CHARGING) {
            setCurrentState(State.IDLE);
            this.getVelocity().x = 0;
        }

        float enemyCenterX = this.getHitbox().x + this.getHitbox().width / 2f;
        float knockDir = (enemyCenterX > sourceCenterX) ? 1f : -1f;

        float heavyBlowMul = hasHeavyBlow ? 1.5f : 1f;

        isKnockbackActive = true;
        knockbackTimer = KNOCKBACK_DURATION * heavyBlowMul;
        knockbackVelX = knockDir * 250f * heavyBlowMul;
    }

    public boolean isKnockbackActive() {
        return isKnockbackActive;
    }

    public void setKnockbackActive(boolean knockbackActive) {
        isKnockbackActive = knockbackActive;
    }

    public float getKnockbackVelX() {
        return knockbackVelX;
    }

    public void updateKnockback(float delta) {
        if(isKnockbackActive) {
            knockbackTimer -= delta;
            if(knockbackTimer <= 0) {
                isKnockbackActive = false;
                knockbackTimer = 0;
            }
        }
    }
}
