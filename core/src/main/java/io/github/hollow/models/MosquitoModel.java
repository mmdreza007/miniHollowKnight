package io.github.hollow.models;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import io.github.hollow.Controllers.AchievementManager;
import io.github.hollow.models.enums.EnemyType;
import io.github.hollow.models.enums.Music;

public class MosquitoModel extends EnemyModel {
    public enum State { IDLE, TURN, ANTICIPATE, ATTACK, DEATH_AIR, DEATH_LAND }

    private State currentState;

    private static final float WIDTH = 240f;
    private static final float HEIGHT = 180f;
    private static final int MAX_HEALTH = 11;

    private float rotation = 0;

    public MosquitoModel(float x, float y) {
        super(x, y, WIDTH, HEIGHT, MAX_HEALTH);
        this.currentState = State.IDLE;
    }

    @Override
    public boolean isDead() {
        return currentState == State.DEATH_AIR || currentState == State.DEATH_LAND;
    }

    @Override
    public void onNailHit(int damage, int attackDirection, float sourceCenterX, boolean hasHeavyBlow,
                          float playerFacingDir, Save save) {
        health -= damage;
        invulnerabilityTimer = 0.25f;
        if (health <= 0) {
            Music.MOSQUITO_FLY_LOOP.getPlayer().stop();
            rotation = 0;
            velocity.set(0, -600f);
            changeState(State.DEATH_AIR);

            save.setKillCount(save.getKillCount() + 1);
            AchievementManager.onEnemyKilled(save, EnemyType.MOSQUITO);
            AppModel.getInstance().save();
        }
        else {
            float knockbackX = 0, knockbackY = 0;
            float heavyBlowMul = hasHeavyBlow ? 1.5f : 1f;

            if (attackDirection == 0) {
                knockbackY = 800f * heavyBlowMul;
            }
            else if (attackDirection == 1) {
                knockbackY = -800f * heavyBlowMul;
            }
            else {
                knockbackX = 800f * heavyBlowMul * (playerFacingDir > 0 ? 1 : -1);
            }

            if (currentState == State.ATTACK) {
                velocity.set(knockbackX, knockbackY);

                if (knockbackX != 0)
                    facingDirection = knockbackX > 0 ? 1 : -1;

                float angle = (float) Math.toDegrees(Math.atan2(velocity.y, velocity.x));
                if (facingDirection < 0)
                    angle += 180f;

                rotation = angle;
            }
            else {
                knockbackVelocity.set(knockbackX, knockbackY);
                knockbackTimer = 0.15f * heavyBlowMul;
            }
        }
    }

    @Override
    public void onDashHit(int damage, Save save) {
        health -= damage;
        if (health <= 0) {
            Music.MOSQUITO_FLY_LOOP.getPlayer().stop();
            changeState(State.DEATH_AIR);

            save.setKillCount(save.getKillCount() + 1);
            AchievementManager.onEnemyKilled(save, EnemyType.MOSQUITO);
            AppModel.getInstance().save();
        }

        invulnerabilityTimer = 0.25f;
    }

    @Override
    public void onFireballHit(int damage, float facingDirection, float fireballCenterX, Save save) {
        spellInvulnerabilityTimer = 0.35f;
        health -= damage;

        if (health <= 0) {
            Music.MOSQUITO_FLY_LOOP.getPlayer().stop();
            rotation = 0;
            velocity.set(facingDirection * 300f, -600f);
            changeState(State.DEATH_AIR);

            save.setKillCount(save.getKillCount() + 1);
            AchievementManager.onEnemyKilled(save, EnemyType.MOSQUITO);
            AppModel.getInstance().save();
        }
        else {
            velocity.set(facingDirection * 500f, 0);
            knockbackTimer = 0.18f;
        }
    }

    @Override
    public void onScreamHit(int damage, float playerCenterX, Save save) {
        spellInvulnerabilityTimer = 0.35f;
        health -= damage;
        if (health <= 0) {
            Music.MOSQUITO_FLY_LOOP.getPlayer().stop();
            rotation = 0;
            velocity.set(0, 500f);
            changeState(State.DEATH_AIR);

            save.setKillCount(save.getKillCount() + 1);
            AchievementManager.onEnemyKilled(save, EnemyType.MOSQUITO);
            AppModel.getInstance().save();
        }
        else {
            velocity.set(0, 400f);
            knockbackTimer = 0.2f;
        }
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

    public State getCurrentState() {
        return currentState;
    }

    public float getRotation() {
        return rotation;
    }

    public void setRotation(float rotation) {
        this.rotation = rotation;
    }

    @Override
    public Rectangle getHitbox() {
        float paddingX = bounds.width * 0.3f;
        float paddingY = bounds.height * 0.3f;
        Rectangle hitbox = new Rectangle(
            bounds.x + paddingX, bounds.y + paddingY, bounds.width - 2 * paddingX,
            bounds.height - 2 * paddingY);
        return hitbox;
    }
}
