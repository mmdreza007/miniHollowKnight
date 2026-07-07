package io.github.hollow.Controllers;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import io.github.hollow.models.HuskModel;
import io.github.hollow.models.PlayerModel;
import io.github.hollow.models.enums.Music;

import java.util.List;

public class HuskController {
    private static final float GRAVITY = -2200;

    private static final float VISION_WIDTH = 400;
    private static final float VISION_HEIGHT = 200;

    public static void update(float delta, HuskModel husk, PlayerModel player,
                              PlayerPhysicsController physicsController, List<Rectangle> solidBlocks,
                              List<Rectangle> spikes) {

        husk.update(delta);
        husk.updateKnockback(delta);

        husk.setInvulnerabilityTimer(husk.getInvulnerabilityTimer() - delta);
        husk.setSpellInvulnerabilityTimer(husk.getSpellInvulnerabilityTimer() - delta);

        if (husk.getCurrentState() == HuskModel.State.DEATH) {
            husk.getVelocity().set(0, 0);
            return;
        }

        if (checkSpikeCollision(husk, spikes)) {
            husk.setCurrentState(HuskModel.State.DEATH);
            husk.getVelocity().set(0, 0);
            return;
        }

        boolean onGround = checkOnGround(husk, solidBlocks);
        if (!onGround) {
            husk.getVelocity().y += GRAVITY * delta;
        }
        else {
            husk.getVelocity().y = 0;
        }

        if (husk.getHitbox().overlaps(player.getBounds())) {
            float enemyCenterX = husk.getHitbox().x + husk.getHitbox().width / 2f;
            physicsController.takeDamage(1, enemyCenterX);
        }

        if(husk.isKnockbackActive()) {
            husk.getVelocity().x = husk.getKnockbackVelX();
        }
        else {
            switch (husk.getCurrentState()) {
                case WALKING:
                    husk.getVelocity().x = husk.getFacingDirection() * HuskModel.getPatrolSpeed();

                    if (checkLineOfSight(husk, player)) {
                        husk.setCurrentState(HuskModel.State.CHARGING);
                        break;
                    }

                    if (husk.getStateTime() >= husk.getPatrolDuration()) {
                        husk.setCurrentState(HuskModel.State.IDLE);
                    }
                    break;

                case IDLE:
                    husk.getVelocity().x = 0;

                    if (checkLineOfSight(husk, player)) {
                        husk.setCurrentState(HuskModel.State.CHARGING);
                        break;
                    }

                    if (husk.getStateTime() >= husk.getRestDuration()) {
                        husk.setFacingDirection(-husk.getFacingDirection()); // Face alternative way
                        husk.setCurrentState(HuskModel.State.WALKING);
                    }
                    break;

                case CHARGING:
                    husk.getVelocity().x = husk.getFacingDirection() * HuskModel.getChargeSpeed();
                    break;
            }
        }

        husk.getPosition().x += husk.getVelocity().x * delta;
        husk.getBounds().setPosition(husk.getPosition());

        boolean hitWall = handleHorizontalCollisions(husk, solidBlocks);
        boolean edgeAhead = onGround && checkLedgeAhead(husk, solidBlocks);

        if (!husk.isKnockbackActive() && (hitWall || edgeAhead)) {
            if (husk.getCurrentState() == HuskModel.State.CHARGING) {
                husk.setCurrentState(HuskModel.State.IDLE);
                husk.getVelocity().x = 0;
            }
            else {
                husk.setFacingDirection(-husk.getFacingDirection());
                if (husk.getCurrentState() == HuskModel.State.WALKING) {
                    husk.getVelocity().x = husk.getFacingDirection() * HuskModel.getPatrolSpeed();
                    husk.getPosition().x += husk.getVelocity().x * delta * 2;
                    husk.getBounds().setPosition(husk.getPosition());
                }
            }
        }

        husk.getPosition().y += husk.getVelocity().y * delta;
        husk.getBounds().setPosition(husk.getPosition());
        handleVerticalCollisions(husk, solidBlocks);
    }

    private static boolean checkLineOfSight(HuskModel husk, PlayerModel player) {
        float visionX = husk.getFacingDirection() > 0 ?
            husk.getPosition().x + husk.getBounds().width :
            husk.getPosition().x - VISION_WIDTH;

        float visionY = husk.getPosition().y;

        Rectangle visionField = new Rectangle(visionX, visionY, VISION_WIDTH, VISION_HEIGHT);
        return visionField.overlaps(player.getBounds());
    }

    private static boolean checkSpikeCollision(HuskModel husk, List<Rectangle> spikes) {
        Rectangle hitbox = husk.getHitbox();
        for (Rectangle spike : spikes) {
            if (hitbox.overlaps(spike)) {
                return true;
            }
        }
        return false;
    }

    private static boolean handleHorizontalCollisions(HuskModel husk, List<Rectangle> solids) {
        boolean collided = false;
        Rectangle hitbox = husk.getHitbox();

        for(Rectangle solid : solids) {
            if(hitbox.overlaps(solid)) {
                collided = true;
                float offsetLeft = hitbox.x - husk.getPosition().x;

                if(husk.getVelocity().x > 0) {
                    husk.getPosition().x = solid.x - hitbox.width - offsetLeft;
                }
                else if(husk.getVelocity().x < 0) {
                    husk.getPosition().x = solid.x + solid.width - offsetLeft;
                }

                husk.getBounds().setPosition(husk.getPosition());
                hitbox = husk.getHitbox();
            }
        }

        return collided;
    }

    private static void handleVerticalCollisions(HuskModel husk, List<Rectangle> solids) {
        Rectangle hitbox = husk.getHitbox();

        for(Rectangle solid : solids) {
            if(hitbox.overlaps(solid)) {
                if(husk.getVelocity().y <= 0) {
                    float offsetToBottom = hitbox.y - husk.getPosition().y;
                    husk.getPosition().y = solid.y + solid.height - offsetToBottom;                }
                else if(husk.getVelocity().y > 0) {
                    float offsetToTop = hitbox.y + hitbox.height - husk.getPosition().y;
                    husk.getPosition().y = solid.y - offsetToTop;
                }

                husk.getVelocity().y = 0;
                husk.getBounds().setPosition(husk.getPosition());
                hitbox = husk.getHitbox();
            }
        }
    }

    private static boolean checkOnGround(HuskModel husk, List<Rectangle> solids) {
        Rectangle hitbox = husk.getHitbox();
        Rectangle footSensor = new Rectangle(hitbox.x, hitbox.y - 2f, hitbox.width, 2f);
        for(Rectangle solid : solids) {
            if(footSensor.overlaps(solid))
                return true;
        }
        return false;
    }

    private static boolean checkLedgeAhead(HuskModel husk, List<Rectangle> solids) {
        float lookAheadX = husk.getFacingDirection() > 0 ? husk.getPosition().x + husk.getBounds().width + 10 :
            husk.getPosition().x - 10f;
        Rectangle ledgeSensor = new Rectangle(lookAheadX, husk.getPosition().y - 5f, 10f, 5f);

        for (Rectangle solid : solids) {
            if (ledgeSensor.overlaps(solid)) {
                return false;
            }
        }
        return true;
    }
}
