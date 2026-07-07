package io.github.hollow.Controllers;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import io.github.hollow.models.CrystalGuardianModel;
import io.github.hollow.models.CrystalLaserModel;
import io.github.hollow.models.PlayerModel;

import java.util.List;

public class CrystalGuardianController {
    private static final float GRAVITY = -2200;

    private static final float VISION_WIDTH = 1600;
    private static final float VISION_HEIGHT = 220;

    private static final int LASER_DAMAGE = 2;

    private static final float LAMP_OFFSET_Y_RATIO = 0.85f;
    private static final float LAMP_OFFSET_X_FRONT_RATIO = 0.9f;
    private static final float LAMP_OFFSET_X_BACK_RATIO = 0.1f;

    public static void update(float delta, CrystalGuardianModel guardian, PlayerModel player,
                              PlayerPhysicsController physicsController, List<Rectangle> solidBlocks,
                              List<Rectangle> spikes, List<CrystalLaserModel> activeLasers) {

        guardian.update(delta);
        guardian.setInvulnerabilityTimer(guardian.getInvulnerabilityTimer() - delta);
        guardian.setSpellInvulnerabilityTimer(guardian.getSpellInvulnerabilityTimer() - delta);

        if (guardian.getCurrentState() == CrystalGuardianModel.State.DEATH_LAND) {
            guardian.getVelocity().set(0, 0);
            return;
        }

        if (checkSpikeCollision(guardian, spikes) &&
            guardian.getCurrentState() != CrystalGuardianModel.State.DEATH_AIR) {

            cancelLaser(guardian, activeLasers);
            guardian.setCurrentState(CrystalGuardianModel.State.DEATH_AIR);
            guardian.getVelocity().set(0, -600f);
        }

        boolean onGround = checkOnGround(guardian, solidBlocks);
        if (!onGround) {
            guardian.getVelocity().y += GRAVITY * delta;
        }
        else {
            if (guardian.getCurrentState() == CrystalGuardianModel.State.DEATH_AIR) {
                guardian.setCurrentState(CrystalGuardianModel.State.DEATH_LAND);
                guardian.getVelocity().x = 0;
            }
            else {
                guardian.getVelocity().y = 0;
            }
        }

        if (guardian.getCurrentState() != CrystalGuardianModel.State.DEATH_AIR &&
            guardian.getCurrentState() != CrystalGuardianModel.State.DEATH_LAND) {

            if (guardian.getHitbox().overlaps(player.getBounds())) {
                float enemyCenterX = guardian.getHitbox().x + guardian.getHitbox().width / 2f;
                physicsController.takeDamage(1, enemyCenterX);
            }
        }

        switch (guardian.getCurrentState()) {
            case IDLE:
                guardian.getVelocity().x = 0;

                if (checkLineOfSight(guardian, player)) {
                    guardian.setCurrentState(CrystalGuardianModel.State.ATTACKING);

                    Vector2 lampPos = getLampPosition(guardian);

                    Rectangle playerBounds = player.getBounds();
                    float targetX = playerBounds.x + playerBounds.width / 2f;
                    float targetY = playerBounds.y + playerBounds.height / 2f;

                    CrystalLaserModel laser = new CrystalLaserModel(lampPos.x, lampPos.y,
                        targetX, targetY, LASER_DAMAGE);

                    activeLasers.add(laser);
                    guardian.setActiveLaser(laser);
                }
                break;

            case ATTACKING:
                guardian.getVelocity().x = 0;

                if (guardian.getStateTime() >= CrystalLaserModel.WARNING_DURATION + CrystalLaserModel.BEAM_DURATION) {
                    guardian.setActiveLaser(null);
                    guardian.setCurrentState(CrystalGuardianModel.State.ENRAGED);
                    guardian.getVelocity().x = guardian.getFacingDirection() * CrystalGuardianModel.getEnrageSpeed();
                }
                break;

            case ENRAGED:
                guardian.getVelocity().x = guardian.getFacingDirection() * CrystalGuardianModel.getEnrageSpeed();

                if (guardian.getStateTime() >= CrystalGuardianModel.getEnrageDuration()) {
                    guardian.setCurrentState(CrystalGuardianModel.State.IDLE);
                    guardian.getVelocity().x = 0;
                }
                break;

            case HIT:
                if (guardian.getStateTime() >= CrystalGuardianModel.getHitDuration()) {
                    guardian.setCurrentState(CrystalGuardianModel.State.IDLE);
                    guardian.getVelocity().x = 0;
                }
                break;
        }

        guardian.getPosition().x += guardian.getVelocity().x * delta;
        guardian.getBounds().setPosition(guardian.getPosition());

        boolean hitWall = handleHorizontalCollisions(guardian, solidBlocks);
        boolean edgeAhead = onGround && guardian.getCurrentState() == CrystalGuardianModel.State.ENRAGED &&
            checkLedgeAhead(guardian, solidBlocks);

        if (guardian.getCurrentState() == CrystalGuardianModel.State.ENRAGED && (hitWall || edgeAhead)) {
            guardian.setCurrentState(CrystalGuardianModel.State.IDLE);
            guardian.getVelocity().x = 0;
        }

        guardian.getPosition().y += guardian.getVelocity().y * delta;
        guardian.getBounds().setPosition(guardian.getPosition());
        handleVerticalCollisions(guardian, solidBlocks);
    }

    public static void cancelLaser(CrystalGuardianModel guardian, List<CrystalLaserModel> activeLasers) {
        CrystalLaserModel laser = guardian.getActiveLaser();
        if (laser != null) {
            activeLasers.remove(laser);
            guardian.setActiveLaser(null);
        }
    }

    private static Vector2 getLampPosition(CrystalGuardianModel guardian) {
        float xRatio = guardian.getFacingDirection() > 0 ? LAMP_OFFSET_X_FRONT_RATIO : LAMP_OFFSET_X_BACK_RATIO;

        float lampX = guardian.getPosition().x + guardian.getBounds().width * xRatio;
        float lampY = guardian.getPosition().y + guardian.getBounds().height * LAMP_OFFSET_Y_RATIO;

        return new Vector2(lampX, lampY);
    }

    private static boolean checkLineOfSight(CrystalGuardianModel guardian, PlayerModel player) {
        float visionX = guardian.getFacingDirection() > 0 ?
            guardian.getPosition().x + guardian.getBounds().width :
            guardian.getPosition().x - VISION_WIDTH;

        float visionY = guardian.getPosition().y;

        Rectangle visionField = new Rectangle(visionX, visionY, VISION_WIDTH, VISION_HEIGHT);
        return visionField.overlaps(player.getBounds());
    }

    private static boolean checkSpikeCollision(CrystalGuardianModel guardian, List<Rectangle> spikes) {
        Rectangle hitbox = guardian.getHitbox();
        for (Rectangle spike : spikes) {
            if (hitbox.overlaps(spike)) {
                return true;
            }
        }
        return false;
    }

    private static boolean handleHorizontalCollisions(CrystalGuardianModel guardian, List<Rectangle> solids) {
        boolean collided = false;
        Rectangle hitbox = guardian.getHitbox();

        for (Rectangle solid : solids) {
            if (hitbox.overlaps(solid)) {
                collided = true;
                float offsetLeft = hitbox.x - guardian.getPosition().x;

                if (guardian.getVelocity().x > 0) {
                    guardian.getPosition().x = solid.x - hitbox.width - offsetLeft;
                }
                else if (guardian.getVelocity().x < 0) {
                    guardian.getPosition().x = solid.x + solid.width - offsetLeft;
                }

                guardian.getBounds().setPosition(guardian.getPosition());
                hitbox = guardian.getHitbox();
            }
        }

        return collided;
    }

    private static void handleVerticalCollisions(CrystalGuardianModel guardian, List<Rectangle> solids) {
        Rectangle hitbox = guardian.getHitbox();

        for (Rectangle solid : solids) {
            if (hitbox.overlaps(solid)) {
                if (guardian.getVelocity().y <= 0) {
                    float offsetToBottom = hitbox.y - guardian.getPosition().y;
                    guardian.getPosition().y = solid.y + solid.height - offsetToBottom;
                }
                else if (guardian.getVelocity().y > 0) {
                    float offsetToTop = hitbox.y + hitbox.height - guardian.getPosition().y;
                    guardian.getPosition().y = solid.y - offsetToTop;
                }

                guardian.getVelocity().y = 0;
                guardian.getBounds().setPosition(guardian.getPosition());
                hitbox = guardian.getHitbox();
            }
        }
    }

    private static boolean checkOnGround(CrystalGuardianModel guardian, List<Rectangle> solids) {
        Rectangle hitbox = guardian.getHitbox();
        Rectangle footSensor = new Rectangle(hitbox.x, hitbox.y - 2f, hitbox.width, 2f);
        for (Rectangle solid : solids) {
            if (footSensor.overlaps(solid))
                return true;
        }
        return false;
    }

    private static boolean checkLedgeAhead(CrystalGuardianModel guardian, List<Rectangle> solids) {
        float lookAheadX = guardian.getFacingDirection() > 0 ?
            guardian.getPosition().x + guardian.getBounds().width + 10 :
            guardian.getPosition().x - 10f;
        Rectangle ledgeSensor = new Rectangle(lookAheadX, guardian.getPosition().y - 5f, 10f, 5f);

        for (Rectangle solid : solids) {
            if (ledgeSensor.overlaps(solid)) {
                return false;
            }
        }
        return true;
    }
}
