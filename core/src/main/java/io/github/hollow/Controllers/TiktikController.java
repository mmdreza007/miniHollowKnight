package io.github.hollow.Controllers;

import com.badlogic.gdx.math.Rectangle;
import io.github.hollow.models.TiktikModel;
import io.github.hollow.models.PlayerModel;

import java.util.List;

public class TiktikController {
    private static final float GRAVITY = -2200;

    public static void update(float delta, TiktikModel tiktik, PlayerModel player,
                              PlayerPhysicsController physicsController, List<Rectangle> solidBlocks,
                              List<Rectangle> spikes) {

        tiktik.update(delta);
        tiktik.setInvulnerabilityTimer(tiktik.getInvulnerabilityTimer() - delta);
        tiktik.setSpellInvulnerabilityTimer(tiktik.getSpellInvulnerabilityTimer() - delta);

        if (tiktik.getKnockbackTimer() <= 0) {
            tiktik.setKnockbackActive(false);
        }

        if (tiktik.getCurrentState() == TiktikModel.State.DEATH_LAND) {
            tiktik.getVelocity().set(0, 0);
            return;
        }

        if (checkSpikeCollision(tiktik, spikes) && tiktik.getCurrentState() != TiktikModel.State.DEATH_AIR) {
            tiktik.changeState(TiktikModel.State.DEATH_AIR);
            tiktik.getVelocity().set(0, -600f);
        }

        boolean onGround = checkOnGround(tiktik, solidBlocks);
        if (!onGround) {
            tiktik.getVelocity().y += GRAVITY * delta;
        }
        else {
            if (tiktik.getCurrentState() == TiktikModel.State.DEATH_AIR) {
                tiktik.changeState(TiktikModel.State.DEATH_LAND);
                tiktik.getVelocity().x = 0;
            }
            tiktik.getVelocity().y = 0;
        }

        if (tiktik.getCurrentState() != TiktikModel.State.DEATH_AIR &&
            tiktik.getCurrentState() != TiktikModel.State.DEATH_LAND) {
            if (tiktik.getHitbox().overlaps(player.getBounds())) {
                float enemyCenterX = tiktik.getHitbox().x + tiktik.getHitbox().width / 2f;
                physicsController.takeDamage(1, enemyCenterX);
            }
        }

        if (tiktik.isKnockbackActive()) {
            tiktik.getVelocity().x = tiktik.getKnockbackVelocity().x;
        } else {
            switch (tiktik.getCurrentState()) {
                case WALK:
                    tiktik.getVelocity().x = tiktik.getFacingDirection() * TiktikModel.getWalkSpeed();
                    break;
                case TURN:
                    tiktik.getVelocity().x = 0;
                    if (tiktik.getStateTime() >= tiktik.getTurnDuration()) {
                        tiktik.setFacingDirection(-tiktik.getFacingDirection());
                        tiktik.changeState(TiktikModel.State.WALK);
                    }
                    break;
                case DEATH_AIR:
                    tiktik.getVelocity().x = 0;
                    break;
            }
        }

        tiktik.getPosition().x += tiktik.getVelocity().x * delta;
        tiktik.getBounds().setPosition(tiktik.getPosition());

        boolean hitWall = handleHorizontalCollisions(tiktik, solidBlocks);
        boolean edgeAhead = onGround && checkLedgeAhead(tiktik, solidBlocks);

        if (!tiktik.isKnockbackActive() && tiktik.getCurrentState() == TiktikModel.State.WALK) {
            if (hitWall || edgeAhead) {
                tiktik.changeState(TiktikModel.State.TURN);
            }
        }

        tiktik.getPosition().y += tiktik.getVelocity().y * delta;
        tiktik.getBounds().setPosition(tiktik.getPosition());
        handleVerticalCollisions(tiktik, solidBlocks);
    }

    private static boolean checkSpikeCollision(TiktikModel tiktik, List<Rectangle> spikes) {
        Rectangle hitbox = tiktik.getHitbox();
        for (Rectangle spike : spikes) {
            if (hitbox.overlaps(spike)) {
                return true;
            }
        }
        return false;
    }

    private static boolean handleHorizontalCollisions(TiktikModel tiktik, List<Rectangle> solids) {
        boolean collided = false;
        Rectangle hitbox = tiktik.getHitbox();

        for (Rectangle solid : solids) {
            if (hitbox.overlaps(solid)) {
                collided = true;
                float offsetLeft = hitbox.x - tiktik.getPosition().x;

                if (tiktik.getVelocity().x > 0) {
                    tiktik.getPosition().x = solid.x - hitbox.width - offsetLeft;
                } else if (tiktik.getVelocity().x < 0) {
                    tiktik.getPosition().x = solid.x + solid.width - offsetLeft;
                }

                tiktik.getBounds().setPosition(tiktik.getPosition());
                hitbox = tiktik.getHitbox();
            }
        }
        return collided;
    }

    private static void handleVerticalCollisions(TiktikModel tiktik, List<Rectangle> solids) {
        Rectangle hitbox = tiktik.getHitbox();
        for (Rectangle solid : solids) {
            if (hitbox.overlaps(solid)) {
                if (tiktik.getVelocity().y <= 0) {
                    float offsetToBottom = hitbox.y - tiktik.getPosition().y;
                    tiktik.getPosition().y = solid.y + solid.height - offsetToBottom;
                } else if (tiktik.getVelocity().y > 0) {
                    float offsetToTop = hitbox.y + hitbox.height - tiktik.getPosition().y;
                    tiktik.getPosition().y = solid.y - offsetToTop;
                }
                tiktik.getVelocity().y = 0;
                tiktik.getBounds().setPosition(tiktik.getPosition());
                hitbox = tiktik.getHitbox();
            }
        }
    }

    private static boolean checkOnGround(TiktikModel tiktik, List<Rectangle> solids) {
        Rectangle hitbox = tiktik.getHitbox();
        Rectangle footSensor = new Rectangle(hitbox.x, hitbox.y - 2f, hitbox.width, 2f);
        for (Rectangle solid : solids) {
            if (footSensor.overlaps(solid))
                return true;
        }
        return false;
    }

    private static boolean checkLedgeAhead(TiktikModel tiktik, List<Rectangle> solids) {
        float lookAheadX = tiktik.getFacingDirection() > 0 ?
            tiktik.getPosition().x + tiktik.getBounds().width + 10 :
            tiktik.getPosition().x - 10f;

        Rectangle ledgeSensor = new Rectangle(lookAheadX, tiktik.getPosition().y - 5f, 10f, 5f);

        for (Rectangle solid : solids) {
            if (ledgeSensor.overlaps(solid)) {
                return false;
            }
        }
        return true;
    }
}
