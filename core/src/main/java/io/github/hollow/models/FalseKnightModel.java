package io.github.hollow.models;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import io.github.hollow.Controllers.AchievementManager;
import io.github.hollow.models.enums.Achievement;

public class FalseKnightModel extends EnemyModel {
    public enum Move { MACE_SLAM, CHARGE_RUN, OFFENSIVE_LEAP, DEFENSIVE_LEAP, JUMP_SLAM }

    public enum State {
        IDLE, TURN,
        RUN_ANTIC, RUN,
        ATTACK_ANTIC, ATTACK, ATTACK_RECOVER,
        JUMP_ANTIC, JUMP, LAND, JUMP_ATTACK,
        STUN_FALL, BODY, DEATH_HIT, STUN_RECOVER,
        DEATH_FALL, DEATH_LAND, DEAD
    }

    private State state = State.IDLE;
    private float stateTimer = 0f;

    private int phase = 1;
    private boolean phaseTransitionDone = false;

    private Move lastMove = null;
    private int lastMoveRepeatCount = 0;

    private Move pendingMove = null;

    private float actionCooldown = 0.6f;

    private float recentDamage = 0f;
    private float damageWindowTimer = 0f;
    private static final float DAMAGE_WINDOW = 1.5f;

    private int grubHitsTaken = 0;
    private static final int GRUB_HITS_REQUIRED = 3;

    private Vector2 chargeTarget;
    private float moveSpeed = 220f;

    private static final int BASE_ATTACK_DAMAGE = 1;

    private boolean waveActive = false;
    private float waveX;
    private float waveY;
    private int waveDirection = 1;
    private float waveSpeed;
    private float waveLifetime;
    private static final float WAVE_START_SPEED = 260f;
    private static final float WAVE_MAX_SPEED = 780f;
    private static final float WAVE_ACCEL = 420f;

    private static final float WAVE_WIDTH = 60f;
    private static final float WAVE_HEIGHT = 180f;

    private static final float WAVE_MAX_LIFETIME = 1.6f;

    public FalseKnightModel(float x, float y) {
        super(x, y, 280, 200, 500);
    }

    @Override
    public boolean isDead() {
        return state == State.DEAD;
    }

    @Override
    public void onNailHit(int damage, int attackDirection, float sourceCenterX, boolean hasHeavyBlow,
                          float playerFacingDir, Save save) {
        if (invulnerabilityTimer > 0 || state == State.DEAD || state == State.DEATH_FALL)
            return;

        if (state == State.BODY) {
            grubHitsTaken++;
            invulnerabilityTimer = 0.25f;
            if (grubHitsTaken >= GRUB_HITS_REQUIRED) {
                state = State.STUN_RECOVER;
                stateTimer = 0f;
            }
            else {
                state = State.DEATH_HIT;
                stateTimer = 0f;
            }
            return;
        }

        health -= damage;
        invulnerabilityTimer = 0.15f;

        recentDamage += damage;
        damageWindowTimer = DAMAGE_WINDOW;

        if (health <= 0) {
            health = 0;
            state = State.DEATH_FALL;
            stateTimer = 0f;
            waveActive = false;

            save.setKillCount(save.getKillCount() + 1);
            AchievementManager.onBossDefeated(Achievement.DEFEAT_FALSE_KNIGHT);
            AppModel.getInstance().save();

            return;
        }

        if (!phaseTransitionDone && health <= maxHealth * 0.5f) {
            phaseTransitionDone = true;
            state = State.STUN_FALL;
            stateTimer = 0f;
            grubHitsTaken = 0;
            velocity.set(0, 0);
            waveActive = false;
        }
    }

    @Override
    public void onDashHit(int damage, Save save) {
        onNailHit(damage, facingDirection, position.x, false, facingDirection, save);
    }

    @Override
    public void onFireballHit(int damage, float facingDirection, float fireballCenterX, Save save) {
        onNailHit(damage, this.facingDirection, fireballCenterX, false, facingDirection, save);
    }

    @Override
    public void onScreamHit(int damage, float playerCenterX, Save save) {
        onNailHit(damage, facingDirection, playerCenterX, false, facingDirection, save);
    }

    public void enterPhaseTwo() {
        phase = 2;
        moveSpeed *= 1.3f;
        actionCooldown *= 0.7f;
        state = State.IDLE;
        stateTimer = 0f;
    }

    public State getState() {
        return state;
    }

    public void setState(State s) {
        this.state = s;
        this.stateTimer = 0f;
    }

    public float getStateTimer() {
        return stateTimer;
    }

    public void addStateTimer(float d) {
        stateTimer += d;
    }

    public int getPhase() {
        return phase;
    }

    public boolean isPhaseTransitionDone() {
        return phaseTransitionDone;
    }

    public Move getLastMove() {
        return lastMove;
    }

    public void setLastMove(Move m) {
        if (m == lastMove) lastMoveRepeatCount++; else lastMoveRepeatCount = 0;
        this.lastMove = m;
    }

    public int getLastMoveRepeatCount() {
        return lastMoveRepeatCount;
    }

    public Move getPendingMove() {
        return pendingMove;
    }

    public void setPendingMove(Move pendingMove) {
        this.pendingMove = pendingMove;
    }

    public float getActionCooldown() {
        return actionCooldown;
    }

    public void setActionCooldown(float c) {
        this.actionCooldown = c;
    }

    public float getRecentDamage() {
        return recentDamage;
    }

    public void clearRecentDamage() {
        recentDamage = 0f;
    }

    public float getDamageWindowTimer() {
        return damageWindowTimer;
    }

    public void tickDamageWindow(float delta) {
        damageWindowTimer -= delta;
        if (damageWindowTimer <= 0) { damageWindowTimer = 0; recentDamage = 0; }
    }

    public int getGrubHitsTaken() {
        return grubHitsTaken;
    }

    public int getGrubHitsRequired() {
        return GRUB_HITS_REQUIRED;
    }

    public Vector2 getChargeTarget() {
        return chargeTarget;
    }

    public void setChargeTarget(Vector2 t) {
        chargeTarget = t;
    }

    public float getMoveSpeed() {
        return moveSpeed;
    }

    public float maxHealthFraction(float ratio) {
        return maxHealth * ratio;
    }

    public int getAttackDamage() {
        return BASE_ATTACK_DAMAGE;
    }

    public int getWaveDamage() {
        return BASE_ATTACK_DAMAGE * 2;
    }

    public Rectangle getMaceSlamHitbox() {
        float w = 200;
        float h = 300;

        float x = facingDirection > 0 ? bounds.x + bounds.width - 40 : bounds.x - w + 40;
        return new Rectangle(x, bounds.y - 10, w, h);
    }

    public void spawnWave(float originX, float originY, int direction) {
        waveActive = true;
        waveX = originX;
        waveY = originY;
        waveDirection = direction == 0 ? facingDirection : direction;
        waveSpeed = WAVE_START_SPEED;
        waveLifetime = 0f;
    }

    public void updateWave(float delta, Rectangle bossRoom) {
        if (!waveActive) return;

        waveSpeed = Math.min(WAVE_MAX_SPEED, waveSpeed + WAVE_ACCEL * delta);
        waveX += waveDirection * waveSpeed * delta;
        waveLifetime += delta;

        boolean outOfRoom = bossRoom != null &&
            (waveX < bossRoom.x - WAVE_WIDTH || waveX > bossRoom.x + bossRoom.width + WAVE_WIDTH);

        if (waveLifetime >= WAVE_MAX_LIFETIME || outOfRoom) {
            waveActive = false;
        }
    }

    public boolean isWaveActive() {
        return waveActive;
    }

    public float getWaveLifetime() {
        return waveLifetime;
    }

    public int getWaveDirection() {
        return waveDirection;
    }

    public Rectangle getWaveHitbox() {
        return new Rectangle(waveX - WAVE_WIDTH / 2f, waveY, WAVE_WIDTH, WAVE_HEIGHT);
    }

    @Override
    public Rectangle getHitbox() {
        float insetSide = 24;
        float insetTop = 40;
        return new Rectangle(bounds.x + insetSide, bounds.y + insetTop,
            bounds.width - insetSide * 2, bounds.height * 2 - insetTop);
    }
}
