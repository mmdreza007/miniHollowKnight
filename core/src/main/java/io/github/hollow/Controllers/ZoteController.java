package io.github.hollow.Controllers;

import com.badlogic.gdx.math.Rectangle;
import io.github.hollow.models.ZoteModel;
import io.github.hollow.models.PlayerModel;
import java.util.List;

public class ZoteController {
    private static final float GRAVITY = -1500;
    private static final float MOVE_SPEED = 400;

    private static final float KNOCKBACK_SPEED = 800;
    private static final float KNOCKBACK_DURATION = 0.2f;

    public static void update(float delta, ZoteModel zote, PlayerModel player, List<Rectangle> solids,
                              PlayerPhysicsController playerPhysics, float mapWidthPx) {
        zote.addStateTime(delta);
        zote.setInvulnerabilityTimer(zote.getInvulnerabilityTimer() - delta);

        if (zote.isAggro()) {
            zote.decreaseAggroTimer(delta);
            zote.decreaseRecoilTimer(delta);
            if (zote.getAggroTimer() <= 0) {
                zote.setAggro(false);
                zote.setCurrentState(ZoteModel.State.IDLE);
            }
        }

        if (zote.getCurrentState() != ZoteModel.State.TALKING && zote.getCurrentState() != ZoteModel.State.ROLL &&
            zote.getCurrentState() != ZoteModel.State.GET_UP) {
            if (zote.isAggro()) {
                zote.decreaseActionTimer(delta);

                float diffX = player.getBounds().x + player.getBounds().width / 2
                    - zote.getBounds().x - zote.getBounds().width / 2;
                if (Math.abs(diffX) > 10) {
                    int newFacing = diffX > 0 ? 1 : -1;
                    if (newFacing != zote.getFacingDirection() && zote.getCurrentState() != ZoteModel.State.ATTACK) {
                        zote.setFacingDirection(newFacing);
                        zote.setCurrentState(ZoteModel.State.TURN);
                        zote.setActionTimer(0.2f);
                    }
                }

                if (zote.getActionTimer() <= 0) {
                    if (zote.getCurrentState() == ZoteModel.State.TURN) {
                        zote.setCurrentState(ZoteModel.State.IDLE);
                        zote.setActionTimer(0.1f); // tiny buffer before he can attack again, tweak/remove as you like
                    }
                    else if (zote.getCurrentState() == ZoteModel.State.IDLE) {
                        zote.setCurrentState(ZoteModel.State.ATTACK);
                        zote.setActionTimer(1.5f);
                    }
                    else if (zote.getCurrentState() == ZoteModel.State.ATTACK) {
                        zote.setCurrentState(ZoteModel.State.IDLE);
                        zote.setActionTimer(1.0f);
                    }
                }

                if (zote.getCurrentState() == ZoteModel.State.ATTACK) {
                    zote.getSwordHitbox().setPosition(
                        zote.getFacingDirection() == 1 ? zote.getHitbox().x + zote.getHitbox().width / 2 :
                            zote.getHitbox().x - 30,
                        zote.getPosition().y
                    );

                    if (zote.getRecoilTimer() <= 0) {
                        if (zote.getSwordHitbox().overlaps(player.getBounds())) {
                            zote.setRecoilTimer(KNOCKBACK_DURATION);
                            zote.getVelocity().x = -zote.getFacingDirection() * KNOCKBACK_SPEED;
                        } else {
                            zote.getVelocity().x = zote.getFacingDirection() * MOVE_SPEED;
                        }
                    }
                }
                else {
                    zote.getVelocity().x = 0;
                }
            }
            else {
                zote.getVelocity().x = 0;

                float diffX = player.getBounds().x + player.getBounds().width / 2
                    - zote.getBounds().x - zote.getBounds().width / 2;
                if (Math.abs(diffX) > 10) {
                    int newFacing = diffX > 0 ? 1 : -1;
                    if (newFacing != zote.getFacingDirection()) {
                        zote.setFacingDirection(newFacing);
                    }
                }

                if (zote.getCurrentState() != ZoteModel.State.TALKING) {
                    zote.setCurrentState(ZoteModel.State.IDLE);
                }
            }
        }

        zote.getVelocity().y += GRAVITY * delta;

        zote.getPosition().x += zote.getVelocity().x * delta;
        handleCollisionsX(zote, solids);

        float minX = -110;
        float maxX = mapWidthPx - zote.getBounds().width + 110;
        if (zote.getPosition().x < minX) {
            zote.getPosition().x = minX;
            zote.getVelocity().x = 0;
        } else if (zote.getPosition().x > maxX) {
            zote.getPosition().x = maxX;
            zote.getVelocity().x = 0;
        }

        zote.getPosition().y += zote.getVelocity().y * delta;
        boolean onGround = handleCollisionsY(zote, solids);

        if (onGround && zote.getCurrentState() == ZoteModel.State.ROLL) {
            zote.setCurrentState(ZoteModel.State.FALL);
        }
        else if (onGround && zote.getCurrentState() == ZoteModel.State.FALL && zote.getStateTime() > 0.3f) {
            zote.setCurrentState(ZoteModel.State.GET_UP);
        }
        else if (onGround && zote.getCurrentState() == ZoteModel.State.GET_UP && zote.getStateTime() > 0.4f) {
            zote.setCurrentState(ZoteModel.State.IDLE);
        }

        zote.getBounds().setPosition(zote.getPosition().x, zote.getPosition().y);
        zote.getHitbox().setPosition(zote.getPosition().x + 110, zote.getPosition().y);
    }

    private static void handleCollisionsX(ZoteModel zote, List<Rectangle> solids) {
        Rectangle bounds = zote.getBounds();

        bounds.setPosition(zote.getPosition().x, zote.getPosition().y);

        for (Rectangle solid : solids) {
            if (bounds.overlaps(solid)) {
                if (zote.getVelocity().x > 0)
                    zote.getPosition().x = solid.x - bounds.width;
                else if (zote.getVelocity().x < 0)
                    zote.getPosition().x = solid.x + solid.width;

                zote.getVelocity().x = 0;

                bounds.setPosition(zote.getPosition().x, zote.getPosition().y);
            }
        }
    }

    private static boolean handleCollisionsY(ZoteModel zote, List<Rectangle> solids) {
        boolean onGround = false;

        Rectangle bounds = zote.getBounds();

        bounds.setPosition(zote.getPosition().x, zote.getPosition().y);

        for (Rectangle solid : solids) {
            if (bounds.overlaps(solid)) {
                if (zote.getVelocity().y > 0) {
                    zote.getPosition().y = solid.y - bounds.height;
                }
                else if (zote.getVelocity().y < 0) {
                    zote.getPosition().y = solid.y + solid.height;
                    onGround = true;
                }

                zote.getVelocity().y = 0;

                bounds.setPosition(zote.getPosition().x, zote.getPosition().y);
            }
        }
        return onGround;
    }
}
