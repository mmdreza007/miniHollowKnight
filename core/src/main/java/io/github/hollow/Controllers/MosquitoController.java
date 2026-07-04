package io.github.hollow.Controllers;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import io.github.hollow.models.MosquitoModel;
import io.github.hollow.models.PlayerModel;
import io.github.hollow.models.enums.Music;

import java.util.ArrayList;
import java.util.List;

public class MosquitoController {
    private static final float DETECTION_RADIUS = 600;
    private static final float CHARGE_SPEED = 800;
    private static final float HOVER_SPEED = 80;

    public static float getChargeSpeed() {
        return CHARGE_SPEED;
    }

    public static void update(float delta, MosquitoModel mosquito, PlayerModel player,
                              PlayerPhysicsController physicsController, List<Rectangle> solidBlocks,
                              List<Rectangle> spikes, float mapWidth) {
        mosquito.updateStateTime(delta);
        mosquito.setInvulnerabilityTimer(mosquito.getInvulnerabilityTimer() - delta);
        mosquito.setKnockbackTimer(mosquito.getKnockbackTimer() - delta);

        Vector2 mPos = mosquito.getPosition();
        Vector2 pPos = player.getCharPos();
        float distance = mPos.dst(pPos);

        if (mosquito.getCurrentState() == MosquitoModel.State.DEATH_LAND) {
            mosquito.getVelocity().set(0, 0);
            return;
        }

        if (mosquito.getCurrentState() == MosquitoModel.State.DEATH_AIR) {
            mosquito.getVelocity().set(0, -600f);
        }
        else if (mosquito.getKnockbackTimer() > 0 && mosquito.getCurrentState() != MosquitoModel.State.ATTACK) {
            mosquito.getVelocity().set(mosquito.getKnockbackVelocity());
        }
        else {
            int desiredDir = (pPos.x > mPos.x) ? 1 : -1;

            switch (mosquito.getCurrentState()) {
                case IDLE:
                    Music.MOSQUITO_FLY_LOOP.getPlayer().run();

                    mosquito.getVelocity().y = (float) Math.sin(mosquito.getStateTime() * 3) * HOVER_SPEED;
                    mosquito.getVelocity().x = 0;

                    if (desiredDir != mosquito.getFacingDirection()) {
                        mosquito.changeState(MosquitoModel.State.TURN);
                    } else if (distance < DETECTION_RADIUS) {
                        Music.MOSQUITO_FLY_LOOP.getPlayer().stop();
                        Music.MOSQUITO_CHARGE_PREPARE.getPlayer().run();
                        mosquito.changeState(MosquitoModel.State.ANTICIPATE);
                    }
                    break;

                case TURN:
                    mosquito.getVelocity().set(0, 0);
                    if (mosquito.getStateTime() > 0.15f) {
                        mosquito.setFacingDirection(desiredDir);
                        mosquito.changeState(MosquitoModel.State.IDLE);
                    }
                    break;

                case ANTICIPATE:
                    mosquito.getVelocity().set(0, 0);
                    mosquito.setFacingDirection(desiredDir);

                    if (mosquito.getStateTime() > 0.8f) {
                        Vector2 attackTarget = new Vector2(pPos).sub(mPos).nor().scl(CHARGE_SPEED);
                        mosquito.getVelocity().set(attackTarget);

                        float angle = (float) Math.toDegrees(Math.atan2(attackTarget.y, attackTarget.x));

                        if (mosquito.getFacingDirection() < 0) {
                            angle = angle + 180f;
                        }

                        mosquito.setRotation(angle);

                        Music.MOSQUITO_CHARGE_CHARGE.getPlayer().run();

                        mosquito.changeState(MosquitoModel.State.ATTACK);
                    }
                    break;

                case ATTACK:
                    if (mosquito.getStateTime() > 1.2f || distance > DETECTION_RADIUS * 2.5f) {
                        mosquito.setRotation(0);
                        mosquito.changeState(MosquitoModel.State.IDLE);
                    }
                    break;
            }
        }

        float paddingX = mosquito.getBounds().width * 0.3f;
        float paddingY = mosquito.getBounds().height * 0.3f;

        mPos.x += mosquito.getVelocity().x * delta;
        mosquito.getBounds().setPosition(mPos);

        Rectangle hitbox = new Rectangle(
            mosquito.getBounds().x + paddingX, mosquito.getBounds().y + paddingY,
            mosquito.getBounds().width - 2 * paddingX, mosquito.getBounds().height - 2 * paddingY);

        if (mPos.x < 0) {
            mPos.x = 0;
            mosquito.getVelocity().x = 0;
            mosquito.getBounds().setPosition(mPos);
            hitbox.setX(mPos.x + paddingX);

            Music.MOSQUITO_WALL_HIT.getPlayer().run();

            if (mosquito.getCurrentState() == MosquitoModel.State.ATTACK) {
                mosquito.setRotation(0);
                mosquito.changeState(MosquitoModel.State.IDLE);
            }
        }
        else if (mPos.x > mapWidth - mosquito.getBounds().width) {
            mPos.x = mapWidth - mosquito.getBounds().width;
            mosquito.getVelocity().x = 0;
            mosquito.getBounds().setPosition(mPos);
            hitbox.setX(mPos.x + paddingX);

            Music.MOSQUITO_WALL_HIT.getPlayer().run();

            if (mosquito.getCurrentState() == MosquitoModel.State.ATTACK) {
                mosquito.setRotation(0);
                mosquito.changeState(MosquitoModel.State.IDLE);
            }
        }

        for (Rectangle rectangle : solidBlocks) {
            if (hitbox.overlaps(rectangle)) {
                if (mosquito.getCurrentState() == MosquitoModel.State.DEATH_AIR) {
                    boolean isSpike = false;
                    for (Rectangle spike : spikes) {
                        if (rectangle.overlaps(spike)) {
                            isSpike = true;
                            break;
                        }
                    }
                    if (isSpike) continue;
                }

                mPos.x -= mosquito.getVelocity().x * delta;
                mosquito.getBounds().setPosition(mPos);
                hitbox.setX(mosquito.getBounds().x + paddingX);

                Music.MOSQUITO_WALL_HIT.getPlayer().run();

                if (mosquito.getCurrentState() == MosquitoModel.State.ATTACK) {
                    mosquito.setRotation(0);
                    mosquito.changeState(MosquitoModel.State.IDLE);
                }
                break;
            }
        }

        mPos.y += mosquito.getVelocity().y * delta;
        mosquito.getBounds().setPosition(mPos);
        hitbox.setY(mosquito.getBounds().y + paddingY);

        for (Rectangle rectangle : solidBlocks) {
            boolean isSpike = false;
            for (Rectangle spike : spikes) {
                if (rectangle.equals(spike)) {
                    isSpike = true;
                    break;
                }
            }

            float currentBottomCenterX = hitbox.x + hitbox.width / 2f;
            float currentBottomCenterY = hitbox.y;

            if (mosquito.getCurrentState() == MosquitoModel.State.DEATH_AIR) {
                if (!isSpike && currentBottomCenterX >= rectangle.x &&
                    currentBottomCenterX <= rectangle.x + rectangle.width) {

                    if (currentBottomCenterY <= rectangle.y + rectangle.height && currentBottomCenterY >= rectangle.y) {
                        mPos.y = rectangle.y + rectangle.height - paddingY;
                        mosquito.getBounds().setPosition(mPos);

                        Music.MOSQUITO_WALL_HIT.getPlayer().run();
                        mosquito.changeState(MosquitoModel.State.DEATH_LAND);
                        break;
                    }
                }
            }

            if(hitbox.overlaps(rectangle)) {
                if(mosquito.getCurrentState() == MosquitoModel.State.DEATH_AIR)
                    continue;

                mPos.y -= mosquito.getVelocity().y * delta;
                mosquito.getBounds().setPosition(mPos);
                hitbox.setY(mosquito.getBounds().y + paddingY);

                Music.MOSQUITO_WALL_HIT.getPlayer().run();

                if (mosquito.getCurrentState() == MosquitoModel.State.DEATH_AIR) {
                    mosquito.changeState(MosquitoModel.State.DEATH_LAND);
                }
                else if (mosquito.getCurrentState() == MosquitoModel.State.ATTACK) {
                    mosquito.setRotation(0);
                    mosquito.changeState(MosquitoModel.State.IDLE);
                }
                break;
            }
        }

        if (mosquito.getCurrentState() != MosquitoModel.State.DEATH_AIR &&
            mosquito.getCurrentState() != MosquitoModel.State.DEATH_LAND) {

            for (Rectangle spike : spikes) {
                if (hitbox.overlaps(spike)) {
                    Music.MOSQUITO_FLY_LOOP.getPlayer().stop();
                    Music.ENEMY_DAMAGE.getPlayer().run();

                    mosquito.setRotation(0);
                    mosquito.getVelocity().set(0, -300f);
                    mosquito.changeState(MosquitoModel.State.DEATH_AIR);
                    break;
                }
            }
        }

        if (mosquito.getCurrentState() != MosquitoModel.State.DEATH_AIR &&
            mosquito.getCurrentState() != MosquitoModel.State.DEATH_LAND) {

            if (hitbox.overlaps(player.getBounds())) {
                physicsController.takeDamage(1, mosquito.getBounds().x + mosquito.getBounds().width / 2f);
            }
        }
    }
}
