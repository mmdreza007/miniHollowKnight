package io.github.hollow.models;

import com.badlogic.gdx.math.Rectangle;
import io.github.hollow.Controllers.AchievementManager;
import io.github.hollow.models.enums.EnemyType;

public class CrystalGuardianModel extends EnemyModel {

    public enum State {
        IDLE,
        ATTACKING,
        ENRAGED,
        HIT,
        DEATH_AIR,
        DEATH_LAND
    }

    private State currentState;

    private static final float WIDTH = 160;
    private static final float HEIGHT = 200;
    private static final int MAX_HEALTH = 24;

    private static final float ENRAGE_SPEED = 380;
    private static final float ENRAGE_DURATION = 1.6f;

    private static final float HIT_DURATION = 0.35f;

    private CrystalLaserModel activeLaser;

    public CrystalGuardianModel(float x, float y) {
        super(x, y, WIDTH, HEIGHT, MAX_HEALTH);
        currentState = State.IDLE;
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
            setCurrentState(State.DEATH_AIR);
            save.setKillCount(save.getKillCount() + 1);
            AchievementManager.onEnemyKilled(save, EnemyType.CRYSTAL_GUARDIAN);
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

    public State getCurrentState() {
        return currentState;
    }

    public void setCurrentState(State currentState) {
        if (this.currentState != currentState) {
            this.currentState = currentState;
            stateTime = 0;
        }
    }

    public static float getEnrageSpeed() {
        return ENRAGE_SPEED;
    }

    public static float getEnrageDuration() {
        return ENRAGE_DURATION;
    }

    public static float getHitDuration() {
        return HIT_DURATION;
    }

    public CrystalLaserModel getActiveLaser() {
        return activeLaser;
    }

    public void setActiveLaser(CrystalLaserModel activeLaser) {
        this.activeLaser = activeLaser;
    }

    @Override
    public Rectangle getHitbox() {
        float paddingX = bounds.width * 0.3f;
        float paddingY = bounds.height * 0.2f;
        return new Rectangle(
            bounds.x + paddingX, bounds.y + 10,
            bounds.width - 2 * paddingX, bounds.height - paddingY);
    }

    public void takeDamage(int damage, float sourceCenterX, boolean hasHeavyBlow, Save save) {
        if (currentState == State.DEATH_AIR || currentState == State.DEATH_LAND) {
            return;
        }

        this.health -= damage;

        if (this.health <= 0) {
            setCurrentState(State.DEATH_AIR);
            this.velocity.set(0, -600f);

            save.setKillCount(save.getKillCount() + 1);
            AchievementManager.onEnemyKilled(save, EnemyType.CRYSTAL_GUARDIAN);
            AppModel.getInstance().save();

            return;
        }

        float heavyBlowMul = hasHeavyBlow ? 1.5f : 1f;
        float enemyCenterX = this.getHitbox().x + this.getHitbox().width / 2f;
        float knockDir = (enemyCenterX > sourceCenterX) ? 1f : -1f;

        if (currentState != State.HIT) {
            setCurrentState(State.HIT);
            this.velocity.x = 0;
        }

        velocity.x = knockDir * 260 * heavyBlowMul;
    }
}
