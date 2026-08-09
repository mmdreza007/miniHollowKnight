package io.github.hollow.Controllers;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import io.github.hollow.Main;
import io.github.hollow.models.FireballModel;
import io.github.hollow.models.PlayerModel;
import io.github.hollow.models.Save;
import io.github.hollow.models.ScreamModel;
import io.github.hollow.models.enums.Charm;
import io.github.hollow.models.enums.Music;
import io.github.hollow.views.PlayScreen;

public class PlayerController {
    private final PlayerModel playerModel;
    private final PlayerPhysicsController physicsController;
    private PlayController playController;
    private final GameInputProcessor inputProcessor;
    private final Save save;
    private final PlayerViewListener viewListener;

    private boolean focusSpellBlocked = false;
    private float focusButtonHeldTimer = 0;

    private static final float SHADOW_DAMAGE_MULTIPLIER = 1.5f;

    public PlayerController(PlayerModel playerModel, PlayerPhysicsController physicsController,
                            PlayController playController, GameInputProcessor inputProcessor,
                            Save save, PlayerViewListener viewListener) {
        this.playerModel = playerModel;
        this.physicsController = physicsController;
        this.playController = playController;
        this.inputProcessor = inputProcessor;
        this.save = save;
        this.viewListener = viewListener;
    }

    public void handleInput(float delta) {
        if (playerModel.isFlying()) {
            playerModel.getVelocity().y = 0;

            if (inputProcessor.isMoveUp())
                playerModel.setVelocityY(playerModel.getVelocity().y + PlayerModel.getMoveSpeed());

            if (inputProcessor.isMoveDown())
                playerModel.setVelocityY(playerModel.getVelocity().y - PlayerModel.getMoveSpeed());

            playerModel.getVelocity().x = 0;

            if (inputProcessor.isMoveLeft()) {
                playerModel.setVelocityX(playerModel.getVelocity().x - PlayerModel.getMoveSpeed());
                playerModel.setFacingDirection(-1);
            }

            if (inputProcessor.isMoveRight()) {
                playerModel.setVelocityX(playerModel.getVelocity().x + PlayerModel.getMoveSpeed());
                playerModel.setFacingDirection(1);
            }

            return;
        }

        if (playerModel.isDashing()) return;

        if (playerModel.isFocusGetPlayed() || playerModel.isFocusEndPlayed()) {
            return;
        }

        if (inputProcessor.isFocusHeldDown()) {
            focusButtonHeldTimer += delta;
        }
        else {
            if (focusButtonHeldTimer > 0f && focusButtonHeldTimer < 0.25f && !focusSpellBlocked && !playerModel.isHealing()) {
                if (playerModel.getSoul() >= 33 && !playerModel.isDashing()) {
                    castSpell();
                }
            }
            focusButtonHeldTimer = 0f;
            focusSpellBlocked = false;
        }

        if (inputProcessor.isFocus() && !playerModel.isHealing() && !focusSpellBlocked) {
            boolean canCastInstantly = !playerModel.isOnGround() || playerModel.getHealth() >= PlayerModel.getMaxHealth();
            if (canCastInstantly && playerModel.getSoul() >= 33 && !playerModel.isDashing()) {
                castSpell();
                focusSpellBlocked = true;
            }
        }

        if (inputProcessor.isFocusHeldDown() && focusButtonHeldTimer >= 0.25f && playerModel.isOnGround() && playerModel.getKnockbackTimer() <= 0) {
            if (playerModel.getHealth() < PlayerModel.getMaxHealth() &&
                playerModel.getSoul() >= PlayerModel.getSoulPerCast()) {

                if (!playerModel.isHealing()) {
                    if(viewListener != null) {
                        viewListener.onAnimationStateReset();
                        viewListener.playSound(Music.HERO_FOCUS_CHARGING);
                    }
                    playerModel.setFocusIntroPlayed(false);
                }

                focusSpellBlocked = true;
                playerModel.setHealing(true);
                playerModel.setVelocityX(0);

                float focusSpeedMul = save.isCharmEquipped(Charm.QUICK_FOCUS.ordinal()) ? 1.6f : 1;
                playerModel.setHealingTimer(playerModel.getHealingTimer() + delta * focusSpeedMul);

                if (playerModel.getHealingTimer() >= PlayerModel.getHealDuration()) {
                    playerModel.setHealth(playerModel.getHealth() + 1);
                    playerModel.setSoul(playerModel.getSoul() - PlayerModel.getSoulPerCast());
                    playerModel.setHealingTimer(0);
                    playerModel.setFocusGetPlayed(true);

                    if(viewListener != null) {
                        viewListener.stopSound(Music.HERO_FOCUS_CHARGING);
                        viewListener.playSound(Music.HERO_FOCUS_HEAL);
                        viewListener.onAnimationStateReset();
                    }
                }
            }
            else {
                if (playerModel.isHealing()) {
                    playerModel.setFocusEndPlayed(true);
                    if(viewListener != null) {
                        viewListener.stopSound(Music.HERO_FOCUS_CHARGING);
                        viewListener.onAnimationStateReset();
                    }
                }
                physicsController.interruptHealing();
                playerModel.setFocusIntroPlayed(false);
            }
        }
        else {
            if (!playerModel.isFocusGetPlayed()) {
                if (playerModel.isHealing()) {
                    playerModel.setFocusEndPlayed(true);
                    if(viewListener != null) {
                        viewListener.stopSound(Music.HERO_FOCUS_CHARGING);
                        viewListener.onAnimationStateReset();
                    }
                }
                physicsController.interruptHealing();
                playerModel.setFocusIntroPlayed(false);
            }
        }

        if (playerModel.isHealing() || playerModel.isFocusGetPlayed() || playerModel.isFocusEndPlayed())
            return;

        boolean wasWallSliding = playerModel.isWallSliding();
        playerModel.setWallSliding(!playerModel.isOnGround() && playerModel.getVelocity().y < 0 &&
            ((playerModel.isTouchingLeftWall() && inputProcessor.isMoveLeft()) ||
                (playerModel.isTouchingRightWall() && inputProcessor.isMoveRight())));

        if (playerModel.isWallSliding()) {
            if (playerModel.isTouchingLeftWall()) playerModel.setFacingDirection(-1);
            else if (playerModel.isTouchingRightWall()) playerModel.setFacingDirection(1);

            if (!wasWallSliding) {
                if (viewListener != null) {
                    viewListener.playSound(Music.HERO_MANTIS_CLAW);
                }
            }
            if (viewListener != null) {
                viewListener.playSound(Music.HERO_WALL_SLIDE);
            }
        } else {
            if (viewListener != null) {
                viewListener.stopSound(Music.HERO_WALL_SLIDE);
            }
        }

        if (playerModel.getKnockbackTimer() <= 0) {
            playerModel.getVelocity().x = 0;
            if (inputProcessor.isMoveLeft()) {
                playerModel.setVelocityX(playerModel.getVelocity().x - PlayerModel.getMoveSpeed());
                playerModel.setFacingDirection(-1);
            }
            if (inputProcessor.isMoveRight()) {
                playerModel.setVelocityX(playerModel.getVelocity().x + PlayerModel.getMoveSpeed());
                playerModel.setFacingDirection(1);
            }

            if (playerModel.isOnGround() && playerModel.getVelocity().x != 0) {
                if (viewListener != null) {
                    viewListener.playSound(Music.HERO_WALK_STONE);
                }
            } else {
                if (viewListener != null) {
                    viewListener.stopSound(Music.HERO_WALK_STONE);
                }
            }
        } else {
            if (viewListener != null) {
                viewListener.stopSound(Music.HERO_WALK_STONE);
            }
        }

        if (inputProcessor.isJump()) {
            if (playerModel.isOnGround()) {
                playerModel.setVelocityY(PlayerModel.getJumpVelocity());
                playerModel.setOnGround(false);
                playerModel.setFallIntroPlayed(false);
                playerModel.setDoubleJumping(false);

                playerModel.setJumpHoldTimer(0);
                playerModel.setHoldingJump(true);

                if (viewListener != null) {
                    viewListener.onAnimationStateReset();
                    viewListener.playSound(Music.HERO_JUMP);
                }
            }
            else if (playerModel.isTouchingLeftWall() || playerModel.isTouchingRightWall()) {
                playerModel.setVelocityY(PlayerModel.getJumpVelocity() * 1.3f);
                if (playerModel.isTouchingLeftWall()) {
                    playerModel.setVelocityX(PlayerModel.getWallJumpVelocity());
                    playerModel.setFacingDirection(1);
                }
                else {
                    playerModel.setVelocityX(-PlayerModel.getWallJumpVelocity());
                    playerModel.setFacingDirection(-1);
                }

                playerModel.setKnockbackTimer(0.15f);
                playerModel.setCanDash(true);
                playerModel.setCanDoubleJump(true);
                playerModel.setDoubleJumping(false);
                playerModel.setWallJumping(true);

                playerModel.setHoldingJump(false);

                if (viewListener != null) {
                    viewListener.onAnimationStateReset();
                    viewListener.playSound(Music.HERO_WALL_JUMP);
                }
            }
            else if (playerModel.isCanDoubleJump()) {
                playerModel.setVelocityY(PlayerModel.getJumpVelocity() * 0.9f);
                playerModel.setCanDoubleJump(false);
                playerModel.setFallIntroPlayed(false);
                playerModel.setDoubleJumping(true);

                playerModel.setJumpHoldTimer(0f);
                playerModel.setHoldingJump(true);

                if (viewListener != null) {
                    viewListener.onAnimationStateReset();
                    viewListener.playSound(Music.HERO_WINGS);
                }
            }
        }

        if (inputProcessor.isJumpHeldDown() && playerModel.isHoldingJump()) {
            float currentTimer = playerModel.getJumpHoldTimer() + delta;
            playerModel.setJumpHoldTimer(currentTimer);

            if (currentTimer < PlayerModel.getMaxJumpDuration()) {
                playerModel.setVelocityY(PlayerModel.getJumpVelocity());
            }
            else {
                playerModel.setHoldingJump(false);
            }
        }
        else {
            if (playerModel.isHoldingJump()) {
                playerModel.setHoldingJump(false);
                if (playerModel.getVelocity().y > 0) {
                    playerModel.getVelocity().y *= 0.6f;
                }
            }
        }

        if (inputProcessor.isDash() && playerModel.isCanDash() && playerModel.getDashCooldownTimer() <= 0) {
            playerModel.setDashing(true);
            playerModel.setDashTimer(PlayerModel.getDashDuration());

            float dashCooldownMul = save.isCharmEquipped(Charm.DASHMASTER.ordinal()) ? 0.7f : 1;
            playerModel.setDashCooldownTimer(PlayerModel.getDashCooldown() * dashCooldownMul);

            playerModel.setCanDash(false);

            float dashSpeed = PlayerModel.getDashSpeed();
            if(save.isCharmEquipped(Charm.SHARP_SHADOW.ordinal()))
                dashSpeed *= 1.2f;

            playerModel.setVelocityX(playerModel.getFacingDirection() * dashSpeed);
            playerModel.setVelocityY(0);

            if(viewListener != null) {
                viewListener.onAnimationStateReset();
            }
            playerModel.setDashEffectSpawnPos(new Vector2(playerModel.getCharPos().x, playerModel.getCharPos().y));
            playerModel.setDashEffectFacing(playerModel.getFacingDirection());

            if (viewListener != null) {
                viewListener.playSound(Music.HERO_DASH);
            }
        }

        if (inputProcessor.isAttack() && !playerModel.isAttacking() && playerModel.getAttackCooldownTimer() <= 0) {
            if (viewListener != null) {
                viewListener.playSound(Music.HERO_EVADE);
            }
            executeWeaponSwing(inputProcessor.isMoveUp(), inputProcessor.isMoveDown());
        }

        if (!playerModel.isOnGround() && playerModel.getVelocity().y < -300f && !playerModel.isWallSliding()) {
            if (viewListener != null) {
                viewListener.playSound(Music.HERO_FALLING);
            }
        } else {
            if (viewListener != null) {
                viewListener.stopSound(Music.HERO_FALLING);
            }
        }

        if(!inputProcessor.isFocusHeldDown() && !playerModel.isHealing() && !playerModel.isFocusGetPlayed() &&
            !playerModel.isFocusEndPlayed()) {
            focusSpellBlocked = false;
        }
    }

    private void castSpell() {
        playerModel.setCastingSpell(true);
        playerModel.setSpellCastTimer(PlayerModel.getSpellCastDuration());
        playerModel.setVelocityX(0);
        playerModel.setSoul(playerModel.getSoul() - 33);

        boolean shadow = save.isCharmEquipped(Charm.VOID_HEART.ordinal());
        playerModel.setCastingShadowSpell(shadow);
        float dmgMul = shadow ? SHADOW_DAMAGE_MULTIPLIER : 1f;

        ScreenShake.trigger(5f, 0.15f);

        if (viewListener != null) {
            viewListener.onAnimationStateReset();
        }

        if (inputProcessor.isMoveUp()) {
            playerModel.setSpellType(1);
            playerModel.setVelocityY(300f);

            float spawnX = playerModel.getCharPos().x + (PlayerModel.getCharWidth() / 2) - 300;
            float spawnY = playerModel.getCharPos().y + PlayerModel.getCharHeight() - 20;

            int damage = Math.round(playerModel.getNailDamage() * 4 * dmgMul);

            ScreamModel scream = new ScreamModel(spawnX, spawnY, playerModel.getFacingDirection(), damage, shadow);

            if (playController != null) {
                playController.getActiveScreams().add(scream);
            }

            if (viewListener != null) {
                viewListener.playSound(Music.HERO_SCREAM);
            }
        }
        else if (!inputProcessor.isMoveDown()) {
            playerModel.setSpellType(0);
            playerModel.setVelocityY(300f);

            float spawnX = playerModel.getFacingDirection() > 0
                ? playerModel.getCharPos().x + PlayerModel.getCharWidth() - 150
                : playerModel.getCharPos().x - 200;
            float spawnY = playerModel.getCharPos().y;

            int damage = Math.round(playerModel.getNailDamage() * 3 * dmgMul);

            FireballModel fireball = new FireballModel(spawnX, spawnY, playerModel.getFacingDirection(), damage,
                shadow);

            if (playController != null) {
                playController.getActiveFireballs().add(fireball);
            }

            if (viewListener != null) {
                viewListener.stopSound(Music.HERO_FIREBALL);
                viewListener.playSound(Music.HERO_FIREBALL);
            }
        }
    }

    public void executeWeaponSwing(boolean moveUp, boolean moveDown) {
        playerModel.setAttacking(true);
        playerModel.setAttackTimer(PlayerModel.getAttackDuration());

        float attackCooldownMul = save.isCharmEquipped(Charm.QUICK_SLASH.ordinal()) ? 0.65f : 1;
        playerModel.setAttackCooldownTimer(PlayerModel.getAttackCooldown() * attackCooldownMul);

        if(viewListener != null) {
            viewListener.onAnimationStateReset();
        }

        if (moveUp) {
            playerModel.setAttackType(0);
            playerModel.setActiveWeaponHitbox(new Rectangle(playerModel.getCharPos().x - 45,
                playerModel.getCharPos().y - 70 + PlayerModel.getCharHeight(),
                PlayerModel.getCharWidth() + 80, 250));
        }
        else if (moveDown && !playerModel.isOnGround()) {
            playerModel.setAttackType(1);
            playerModel.setActiveWeaponHitbox(new Rectangle(playerModel.getCharPos().x - 45,
                playerModel.getCharPos().y - 130, PlayerModel.getCharWidth() + 80, 250));
        }
        else {
            playerModel.setAttackType(2);
            if (playerModel.getFacingDirection() > 0) {
                playerModel.setActiveWeaponHitbox(new Rectangle(
                    playerModel.getCharPos().x + PlayerModel.getCharWidth() - 50, playerModel.getCharPos().y - 10,
                    260, PlayerModel.getCharHeight() + 40));
            }
            else {
                playerModel.setActiveWeaponHitbox(new Rectangle(playerModel.getCharPos().x - 210,
                    playerModel.getCharPos().y - 10, 260, PlayerModel.getCharHeight() + 40));
            }
        }

        if(playController != null) {
            playController.handleAttackCollisions(playerModel.getActiveWeaponHitbox(), playerModel.getAttackType(),
                playerModel, physicsController, save,
                (x, y, isDestroyed, attackDirection, wallId) -> {
                    viewListener.onSpawnDustParticle(x, y, isDestroyed, attackDirection, wallId);
                });
        }
    }

    public void setPlayController(PlayController playController) {
        this.playController = playController;
    }
}
