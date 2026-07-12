package io.github.hollow.models;

import com.badlogic.gdx.math.Rectangle;
import io.github.hollow.Controllers.AchievementManager;
import io.github.hollow.models.enums.EnemyType;

public class TiktikModel extends EnemyModel {
    public enum State {
        WALK,
        TURN,
        DEATH_AIR,
        DEATH_LAND
    }

    private State currentState;
    private static final float WIDTH = 120;
    private static final float HEIGHT = 96;
    private static final int MAX_HEALTH = 6;

    private static final float WALK_SPEED = 120;
    private final float turnDuration = 0.2f;

    private boolean isKnockbackActive = false;

    public TiktikModel(float x, float y) {
        super(x, y, WIDTH, HEIGHT, MAX_HEALTH);
        currentState = State.WALK;
        velocity.x = -WALK_SPEED;
        facingDirection = -1;
    }

    @Override
    public boolean isDead() {
        return currentState == State.DEATH_AIR || currentState == State.DEATH_LAND;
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
            changeState(State.DEATH_AIR);

            save.setKillCount(save.getKillCount() + 1);
            AchievementManager.onEnemyKilled(save, EnemyType.TIKTIK);
            AppModel.getInstance().save();
        }

        invulnerabilityTimer = 0.25f;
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

    public State getCurrentState() {
        return currentState;
    }

    public void changeState(State currentState) {
        if (this.currentState != currentState) {
            this.currentState = currentState;
            stateTime = 0;
        }
    }

    public float getTurnDuration() {
        return turnDuration;
    }

    public static float getWalkSpeed() {
        return WALK_SPEED;
    }

    public boolean isKnockbackActive() {
        return isKnockbackActive;
    }

    public void setKnockbackActive(boolean knockbackActive) {
        isKnockbackActive = knockbackActive;
    }

    @Override
    public Rectangle getHitbox() {
        float paddingX = bounds.width * 0.2f;
        float paddingY = bounds.height * 0.25f;
        return new Rectangle(
            bounds.x + paddingX, bounds.y + paddingY,
            bounds.width - 2 * paddingX, bounds.height - 2 * paddingY
        );
    }

    public void takeDamage(int damage, float sourceCenterX, boolean hasHeavyBlow, Save save) {
        if(currentState == State.DEATH_LAND || currentState == State.DEATH_AIR)
            return;

        this.health -= damage;

        if (this.health <= 0) {
            changeState(State.DEATH_AIR);
            save.setKillCount(save.getKillCount() + 1);
            AchievementManager.onEnemyKilled(save, EnemyType.TIKTIK);
            AppModel.getInstance().save();
            return;
        }

        float heavyBlowMul = hasHeavyBlow ? 1.5f : 1f;
        float direction = (this.bounds.x + this.bounds.width / 2f > sourceCenterX) ? 1 : -1;

        this.knockbackVelocity.set(direction * 400f * heavyBlowMul, 200f * heavyBlowMul);
        this.knockbackTimer = 0.2f * heavyBlowMul;
        this.isKnockbackActive = true;
    }

    public void setCurrentState(State currentState) {
        this.currentState = currentState;
    }
}
