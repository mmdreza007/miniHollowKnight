package io.github.hollow.Controllers;

import com.badlogic.gdx.math.Rectangle;
import io.github.hollow.models.PlayerModel;

import java.util.List;

public class PlayerPhysicsController {
    private final PlayerModel model;

    public PlayerPhysicsController(PlayerModel model) {
        this.model = model;
    }

    public void update(float delta, List<Rectangle> solidRectangles, float mapWidthPx) {
        model.setDashCooldownTimer(model.getDashCooldownTimer() - delta);
        model.setAttackCooldownTimer(model.getAttackCooldownTimer() - delta);
        model.setKnockbackTimer(model.getKnockbackTimer() - delta);

        if(model.isAttacking()) {
            model.setAttackTimer(model.getAttackTimer() - delta);
            if(model.getAttackTimer() <= 0) {
                model.setAttacking(false);
            }
        }

        if(model.isDashing()) {
            model.setDashTimer(model.getDashTimer() - delta);
            if (model.getDashTimer() <= 0) {
                model.setDashing(false);
                model.setVelocityX(0);
            }
        }
        else {
            if(!model.isOnGround()) {
                model.setVelocityY(model.getVelocity().y + PlayerModel.getGravity() * delta);
                if(model.isWallSliding() && model.getVelocity().y < PlayerModel.getWallSlideSpeed()) {
                    model.setVelocityY(PlayerModel.getWallSlideSpeed());
                }
            }
            else {
                model.setVelocityY(0);
            }
        }

        model.setCharPosX(model.getCharPos().x + model.getVelocity().x * delta);
        handleCollisionsX(solidRectangles);

        model.setCharPosY(model.getCharPos().y + model.getVelocity().y * delta);
        handleCollisionsY(solidRectangles);

        model.setCharPosX(Math.max(0, Math.min(model.getCharPos().x, mapWidthPx - PlayerModel.getCharWidth())));
        model.setCharPosY(Math.max(0, model.getCharPos().y));

        model.setOnGround(checkIsOnGround(solidRectangles));
        checkWallContacts(solidRectangles);

        if(model.isOnGround()) {
            model.setCanDash(true);
            model.setDoubleJumping(false);
            model.setWallJumping(false);
        }
    }

    private void handleCollisionsX(List<Rectangle> solidRectangles) {
        Rectangle charBounds = model.getBounds();
        for (Rectangle rectangle : solidRectangles) {
            if(charBounds.overlaps(rectangle)) {
                if(model.getVelocity().x > 0) {
                    model.setCharPosX(rectangle.x - PlayerModel.getCharWidth());
                }
                else if(model.getVelocity().x < 0) {
                    model.setCharPosX(rectangle.x + rectangle.width);
                }
                model.setVelocityX(0);
                charBounds = model.getBounds();
            }
        }
    }

    private void handleCollisionsY(List<Rectangle> solidRectangles) {
        Rectangle charBounds = model.getBounds();
        for (Rectangle rectangle : solidRectangles) {
            if(charBounds.overlaps(rectangle)) {
                if(model.getVelocity().y > 0) {
                    model.setCharPosY(rectangle.y - PlayerModel.getCharHeight());
                }
                else if(model.getVelocity().y < 0) {
                    model.setCharPosY(rectangle.y + rectangle.height);
                }
                model.setVelocityY(0);
                charBounds = model.getBounds();
            }
        }
    }

    private boolean checkIsOnGround(List<Rectangle> solidRectangles) {
        Rectangle touchGround = new Rectangle(model.getCharPos().x, model.getCharPos().y - 1f,
            PlayerModel.getCharWidth(), 1f);

        for (Rectangle rectangle : solidRectangles) {
            if (touchGround.overlaps(rectangle)) {
                return true;
            }
        }
        return false;
    }

    private void checkWallContacts(List<Rectangle> solidRectangles) {
        model.setTouchingLeftWall(false);
        model.setTouchingRightWall(false);

        if(model.isOnGround()) return;

        Rectangle leftSide = new Rectangle(model.getCharPos().x - 1, model.getBounds().y,
            1, PlayerModel.getCharHeight());
        Rectangle rightSide = new Rectangle(model.getCharPos().x + PlayerModel.getCharWidth(), model.getCharPos().y,
            1, PlayerModel.getCharHeight());

        for (Rectangle rectangle : solidRectangles) {
            if(leftSide.overlaps(rectangle)) {
                model.setTouchingLeftWall(true);
            }
            if(rightSide.overlaps(rectangle)) {
                model.setTouchingRightWall(true);
            }
        }
    }

    public void handleKnockback(int attackDirection) {
        if(attackDirection == 1) {
            model.setVelocityY(PlayerModel.getPogoBoost() / 1.5f);
        }
        else if(attackDirection == 0) {
            model.setVelocityY(-150);
        }
        else {
            model.setKnockbackTimer(0.12f);
            model.setVelocityX(-model.getFacingDirection() * PlayerModel.getKnockbackVelocity());
        }
    }
}
