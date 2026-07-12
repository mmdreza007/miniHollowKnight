package io.github.hollow.Controllers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.Rectangle;
import io.github.hollow.models.AppModel;
import io.github.hollow.models.MapHelperModel;
import io.github.hollow.models.PlayerModel;
import io.github.hollow.models.Save;
import io.github.hollow.models.enums.Charm;
import io.github.hollow.models.enums.Entrance;
import io.github.hollow.models.enums.Music;
import io.github.hollow.ui.UiManager;
import io.github.hollow.views.PlayScreen;

import java.util.List;

public class PlayerPhysicsController {
    private final PlayerModel model;
    private final Save save;
    private final int saveSlotId;

    public PlayerPhysicsController(PlayerModel model, Save save, int saveSlotId) {
        this.model = model;
        this.save = save;
        this.saveSlotId = saveSlotId;
    }

    public void update(float delta, List<Rectangle> solidRectangles, float mapWidthPx) {
        model.setDashCooldownTimer(model.getDashCooldownTimer() - delta);
        model.setAttackCooldownTimer(model.getAttackCooldownTimer() - delta);
        model.setKnockbackTimer(model.getKnockbackTimer() - delta);
        model.setInvulnerabilityTimer(model.getInvulnerabilityTimer() - delta);
        model.setRespawnTimer(model.getRespawnTimer() - delta);
        model.setDeathTimer(model.getDeathTimer() - delta);

        if(model.isDead()) {
            model.setVelocityX(0);
            model.setVelocityY(0);

            if(model.getDeathTimer() <= 0) {
                model.setDead(false);

                UiManager.setScreen(new PlayScreen(save, saveSlotId, save.getLastBench().getRoom(),
                    save.getLastBench().getName()));
            }
            return;
        }

        if(model.isRespawning()) {
            if(model.getKnockbackTimer() <= 0) {
                model.setVelocityX(0);
                model.setVelocityY(0);

                if (model.getRespawnTimer() <= 0) {
                    model.setRespawning(false);

                    model.setCharPosX(model.getLastSafePoint().x);
                    model.setCharPosY(model.getLastSafePoint().y);
                }

                return;
            }
        }

        if(model.isHealing() && (!model.isOnGround() || model.getKnockbackTimer() > 0)) {
            interruptHealing();
        }

        if (model.isCastingSpell()) {
            model.setSpellCastTimer(model.getSpellCastTimer() - delta);
            model.setVelocityX(0);
            if (model.getSpellCastTimer() <= 0) {
                model.setCastingSpell(false);
            }
        }

        if(model.isAttacking()) {
            model.setAttackTimer(model.getAttackTimer() - delta);
            if(model.getAttackTimer() <= 0) {
                model.setAttacking(false);
            }
        }

        if(model.isHealing()) {
            model.setVelocityX(0);
        }

        if(model.isDashing()) {
            model.setDashTimer(model.getDashTimer() - delta);
            if (model.getDashTimer() <= 0) {
                model.setDashing(false);
                model.setVelocityX(0);
            }
        }
        else if(model.isFlying()) {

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
            model.setCanDoubleJump(true);
        }
    }

    public void checkHazardCollisions(List<Rectangle> spikes) {
        if(model.isRespawning() || model.isGodMode())
            return;

        for(Rectangle spike : spikes) {
            if(model.getBounds().overlaps(spike)) {
                handleHazard(spike);
                return;
            }
        }
    }

    private void handleHazard(Rectangle spike) {
        model.setRespawning(true);
        model.setRespawnTimer(0.3f);

        takeDamage(1, spike.x + spike.width / 2);
    }


    public void takeDamage(int damage, float hazard) {
        if(model.isGodMode()) return;

        if(model.getInvulnerabilityTimer() > 0 || model.getHealth() <= 0 ||
            (model.isDashing() && save.isCharmEquipped(Charm.SHARP_SHADOW.ordinal())))
            return;

        Music.HERO_DAMAGE.getPlayer().run();

        ScreenShake.trigger(10f, 0.25f);

        model.setHealth(model.getHealth() - damage);
        interruptHealing();
        model.setDashing(false);

        if(model.getHealth() <= 0) {
            if (model.isEmergencyHeal()) {
                model.setHealth(1);
                model.setEmergencyHeal(false);
            }
            else {
                model.setDead(true);
                model.setDeathTimer(1.44f);
                model.setVelocityX(0);
                model.setVelocityY(0);

                save.setDeathCount(save.getDeathCount() + 1);
                AppModel.getInstance().save();

                Music.HERO_DEATH.getPlayer().run();

                return;
            }
        }

        model.setInvulnerabilityTimer(PlayerModel.getInvulnerabilityDuration());
        model.setKnockbackTimer(0.3f);
        float knockbackDirection;
        if(model.getCharPos().x + PlayerModel.getCharWidth() / 2f > hazard)
            knockbackDirection = 1;
        else
            knockbackDirection = -1;
        model.setVelocityX(knockbackDirection * PlayerModel.getKnockbackVelocity() * 1.5f);
        model.setVelocityY(700);
    }

    public void rewardSoul() {
        model.setSoul(model.getSoul() + PlayerModel.getSoulPerHit());
        Music.HERO_SOUL_GAINING.getPlayer().run();
    }

    public void interruptHealing() {
        model.setHealing(false);
        model.setHealingTimer(0);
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


    public void applyNailPushback(int damage, float sourceCenterX) {
        if(model.isGodMode()) return;

        if (model.getInvulnerabilityTimer() > 0 || model.getHealth() <= 0 ||
            (model.isDashing() && save.isCharmEquipped(Charm.SHARP_SHADOW.ordinal())))
            return;

        Music.HERO_DAMAGE.getPlayer().run();

        model.setHealth(model.getHealth() - damage);
        interruptHealing();

        if (model.getHealth() <= 0) {
            if (model.isEmergencyHeal()) {
                model.setHealth(1);
                model.setEmergencyHeal(false);
            }
            else {
                model.setDead(true);
                model.setDeathTimer(1.44f);
                model.setVelocityX(0);
                model.setVelocityY(0);
                Music.HERO_DEATH.getPlayer().run();
                return;
            }
        }

        model.setInvulnerabilityTimer(0.5f);
        model.setKnockbackTimer(0.15f);

        float pushDirection = (model.getCharPos().x + PlayerModel.getCharWidth() / 2f > sourceCenterX) ? 1 : -1;
        model.setVelocityX(pushDirection * PlayerModel.getKnockbackVelocity());
    }
}
