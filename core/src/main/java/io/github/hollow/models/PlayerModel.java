package io.github.hollow.models;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

public class PlayerModel {
    private static final int MAX_HEALTH = 5;
    private static final int MAX_SOUL = 99;
    private static final int SOUL_PER_HIT = 11;
    private static final int SOUL_PER_CAST = 33;
    private static final float HEAL_DURATION = 1.5f;
    private static final float INVULNERABILITY_DURATION = 1;

    private int health = MAX_HEALTH;
    private int soul = 33;

    private boolean isHealing = false;
    private float healingTimer = 0f;
    private float invulnerabilityTimer = 0f;

    private static final float CHAR_WIDTH = 50f;
    private static final float CHAR_HEIGHT = 96f;

    private static final float MOVE_SPEED = 360f;
    private static final float JUMP_VELOCITY = 800f;
    private static final float DASH_SPEED = 1200f;
    private static final float DASH_DURATION = 0.2f;
    private static final float DASH_COOLDOWN = 0.4f;
    private static final float GRAVITY = -2200f;
    private static final float WALL_SLIDE_SPEED = -300f;
    private static final float WALL_JUMP_VELOCITY = 480f;

    private static final float ATTACK_DURATION = 0.25f;
    private static final float ATTACK_COOLDOWN = 0.45f;
    private static final float POGO_BOOST = 1100f;
    private static final float KNOCKBACK_VELOCITY = 240f;

    private final Vector2 charPos;
    private final Vector2 velocity;
    private final Vector2 dashEffectSpawnPos;
    private final Rectangle activeWeaponHitbox;

    private int nailDamage = 5;

    private boolean onGround = false;
    private boolean touchingLeftWall = false;
    private boolean touchingRightWall = false;
    private boolean isWallSliding = false;
    private boolean isDashing = false;
    private boolean isAttacking = false;
    private boolean isDoubleJumping = false;
    private boolean isWallJumping = false;
    private boolean canDoubleJump = false;
    private boolean canDash = true;

    private float facingDirection = 1f;
    private float dashEffectFacing = 1f;

    private float dashTimer = 0f;
    private float dashCooldownTimer = 0f;
    private float attackTimer = 0f;
    private float attackCooldownTimer = 0f;
    private float knockbackTimer = 0f;
    private int attackType = 0;

    private boolean isRespawning = false;
    private float respawnTimer = 0;
    private Vector2 lastSafePoint = new Vector2();

    private boolean isDead = false;
    private float deathTimer = 0;

    private boolean runIntroPlayed = false;
    private boolean fallIntroPlayed = false;
    private boolean focusIntroPlayed = false;
    private boolean focusGetPlayed = false;
    private boolean focusEndPlayed = false;

    private boolean isCastingSpell = false;
    private float spellCastTimer = 0f;
    private static final float SPELL_CAST_DURATION = 0.45f;

    private float spellKnockbackTimer = 0;

    private float jumpHoldTimer = 0;
    private boolean isHoldingJump = false;
    private static final float MAX_JUMP_DURATION = 0.5f;

    private int spellType;

    private boolean flying = false;
    private boolean godMode = false;
    private boolean emergencyHeal = false;

    private boolean castingShadowSpell = false;

    public PlayerModel(Vector2 spawnPoint) {
        this.charPos = new Vector2(spawnPoint.x - CHAR_WIDTH / 2, spawnPoint.y);
        this.velocity = new Vector2(0, 0);
        this.dashEffectSpawnPos = new Vector2();
        this.activeWeaponHitbox = new Rectangle();
    }

    public PlayerModel(Vector2 spawnPoint, PlayerModel playerModel) {
        this.charPos = new Vector2(spawnPoint.x - CHAR_WIDTH / 2, spawnPoint.y);
        this.velocity = new Vector2(0, 0);
        this.dashEffectSpawnPos = new Vector2();
        this.activeWeaponHitbox = new Rectangle();
        this.health = playerModel.getHealth();
        this.soul = playerModel.getSoul();
    }

    public static int getMaxHealth() {
        return MAX_HEALTH;
    }

    public static int getMaxSoul() {
        return MAX_SOUL;
    }

    public static int getSoulPerHit() {
        return SOUL_PER_HIT;
    }

    public static int getSoulPerCast() {
        return SOUL_PER_CAST;
    }

    public static float getHealDuration() {
        return HEAL_DURATION;
    }

    public static float getInvulnerabilityDuration() {
        return INVULNERABILITY_DURATION;
    }

    public static float getCharWidth() {
        return CHAR_WIDTH;
    }

    public static float getCharHeight() {
        return CHAR_HEIGHT;
    }

    public static float getMoveSpeed() {
        return MOVE_SPEED;
    }

    public static float getJumpVelocity() {
        return JUMP_VELOCITY;
    }

    public static float getDashSpeed() {
        return DASH_SPEED;
    }

    public static float getDashDuration() {
        return DASH_DURATION;
    }

    public static float getDashCooldown() {
        return DASH_COOLDOWN;
    }

    public static float getGravity() {
        return GRAVITY;
    }

    public static float getWallSlideSpeed() {
        return WALL_SLIDE_SPEED;
    }

    public static float getWallJumpVelocity() {
        return WALL_JUMP_VELOCITY;
    }

    public static float getAttackDuration() {
        return ATTACK_DURATION;
    }

    public static float getAttackCooldown() {
        return ATTACK_COOLDOWN;
    }

    public static float getPogoBoost() {
        return POGO_BOOST;
    }

    public static float getKnockbackVelocity() {
        return KNOCKBACK_VELOCITY;
    }

    public Rectangle getBounds() {
        return new Rectangle(charPos.x, charPos.y, CHAR_WIDTH, CHAR_HEIGHT);
    }

    public Vector2 getCharPos() {
        return charPos;
    }

    public void setCharPosX(float x) {
        charPos.x = x;
    }

    public void setCharPosY(float y) {
        charPos.y = y;
    }

    public Vector2 getVelocity() {
        return velocity;
    }

    public void setVelocityX(float x) {
        velocity.x = x;
    }

    public void setDashEffectSpawnPos(Vector2 vec) {
        dashEffectSpawnPos.set(vec.x, vec.y);
    }

    public void setActiveWeaponHitbox(Rectangle rectangle) {
        activeWeaponHitbox.set(rectangle);
    }

    public void setVelocityY(float y) {
        velocity.y = y;
    }

    public Vector2 getDashEffectSpawnPos() {
        return dashEffectSpawnPos;
    }

    public Rectangle getActiveWeaponHitbox() {
        return activeWeaponHitbox;
    }

    public boolean isOnGround() {
        return onGround;
    }

    public void setOnGround(boolean onGround) {
        this.onGround = onGround;
    }

    public boolean isTouchingLeftWall() {
        return touchingLeftWall;
    }

    public void setTouchingLeftWall(boolean touchingLeftWall) {
        this.touchingLeftWall = touchingLeftWall;
    }

    public boolean isTouchingRightWall() {
        return touchingRightWall;
    }

    public void setTouchingRightWall(boolean touchingRightWall) {
        this.touchingRightWall = touchingRightWall;
    }

    public boolean isWallSliding() {
        return isWallSliding;
    }

    public void setWallSliding(boolean wallSliding) {
        isWallSliding = wallSliding;
    }

    public boolean isDashing() {
        return isDashing;
    }

    public void setDashing(boolean dashing) {
        isDashing = dashing;
    }

    public boolean isAttacking() {
        return isAttacking;
    }

    public void setAttacking(boolean attacking) {
        isAttacking = attacking;
    }

    public boolean isDoubleJumping() {
        return isDoubleJumping;
    }

    public void setDoubleJumping(boolean doubleJumping) {
        isDoubleJumping = doubleJumping;
    }

    public boolean isWallJumping() {
        return isWallJumping;
    }

    public void setWallJumping(boolean wallJumping) {
        isWallJumping = wallJumping;
    }

    public boolean isCanDoubleJump() {
        return canDoubleJump;
    }

    public void setCanDoubleJump(boolean canDoubleJump) {
        this.canDoubleJump = canDoubleJump;
    }

    public boolean isCanDash() {
        return canDash;
    }

    public void setCanDash(boolean canDash) {
        this.canDash = canDash;
    }

    public float getFacingDirection() {
        return facingDirection;
    }

    public void setFacingDirection(float facingDirection) {
        this.facingDirection = facingDirection;
    }

    public float getDashEffectFacing() {
        return dashEffectFacing;
    }

    public void setDashEffectFacing(float dashEffectFacing) {
        this.dashEffectFacing = dashEffectFacing;
    }

    public float getDashTimer() {
        return dashTimer;
    }

    public void setDashTimer(float dashTimer) {
        this.dashTimer = dashTimer;
    }

    public float getDashCooldownTimer() {
        return dashCooldownTimer;
    }

    public void setDashCooldownTimer(float dashCooldownTimer) {
        this.dashCooldownTimer = dashCooldownTimer;
    }

    public float getAttackTimer() {
        return attackTimer;
    }

    public void setAttackTimer(float attackTimer) {
        this.attackTimer = attackTimer;
    }

    public float getAttackCooldownTimer() {
        return attackCooldownTimer;
    }

    public void setAttackCooldownTimer(float attackCooldownTimer) {
        this.attackCooldownTimer = attackCooldownTimer;
    }

    public float getKnockbackTimer() {
        return knockbackTimer;
    }

    public void setKnockbackTimer(float knockbackTimer) {
        this.knockbackTimer = knockbackTimer;
    }

    public int getAttackType() {
        return attackType;
    }

    public void setAttackType(int attackType) {
        this.attackType = attackType;
    }

    public int getHealth() {
        return health;
    }

    public void setHealth(int health) {
        this.health = Math.max(0, Math.min(health, MAX_HEALTH));
    }

    public int getSoul() {
        return soul;
    }

    public void setSoul(int soul) {
        this.soul = Math.max(0, Math.min(soul, MAX_SOUL));
    }

    public boolean isHealing() {
        return isHealing;
    }

    public void setHealing(boolean healing) {
        isHealing = healing;
    }

    public float getHealingTimer() {
        return healingTimer;
    }

    public void setHealingTimer(float healingTimer) {
        this.healingTimer = healingTimer;
    }

    public float getInvulnerabilityTimer() {
        return invulnerabilityTimer;
    }

    public void setInvulnerabilityTimer(float invulnerabilityTimer) {
        this.invulnerabilityTimer = invulnerabilityTimer;
    }

    public boolean isRespawning() {
        return isRespawning;
    }

    public void setRespawning(boolean respawning) {
        isRespawning = respawning;
    }

    public float getRespawnTimer() {
        return respawnTimer;
    }

    public void setRespawnTimer(float respawnTimer) {
        this.respawnTimer = respawnTimer;
    }

    public boolean isDead() {
        return isDead;
    }

    public void setDead(boolean dead) {
        isDead = dead;
    }

    public float getDeathTimer() {
        return deathTimer;
    }

    public void setDeathTimer(float deathTimer) {
        this.deathTimer = deathTimer;
    }

    public Vector2 getLastSafePoint() {
        return lastSafePoint;
    }

    public void setLastSafePoint(Vector2 lastSafePoint) {
        this.lastSafePoint.set(lastSafePoint.x, lastSafePoint.y);
    }

    public int getNailDamage() {
        return nailDamage;
    }

    public void setNailDamage(int nailDamage) {
        this.nailDamage = nailDamage;
    }

    public boolean isRunIntroPlayed() {
        return runIntroPlayed;
    }

    public void setRunIntroPlayed(boolean runIntroPlayed) {
        this.runIntroPlayed = runIntroPlayed;
    }

    public boolean isFallIntroPlayed() {
        return fallIntroPlayed;
    }

    public void setFallIntroPlayed(boolean fallIntroPlayed) {
        this.fallIntroPlayed = fallIntroPlayed;
    }

    public boolean isFocusIntroPlayed() {
        return focusIntroPlayed;
    }

    public void setFocusIntroPlayed(boolean focusIntroPlayed) {
        this.focusIntroPlayed = focusIntroPlayed;
    }

    public boolean isFocusGetPlayed() {
        return focusGetPlayed;
    }

    public void setFocusGetPlayed(boolean focusGetPlayed) {
        this.focusGetPlayed = focusGetPlayed;
    }

    public boolean isFocusEndPlayed() {
        return focusEndPlayed;
    }

    public void setFocusEndPlayed(boolean focusEndPlayed) {
        this.focusEndPlayed = focusEndPlayed;
    }

    public boolean isCastingSpell() {
        return isCastingSpell;
    }

    public void setCastingSpell(boolean castingSpell) {
        isCastingSpell = castingSpell;
    }

    public float getSpellCastTimer() {
        return spellCastTimer;
    }

    public void setSpellCastTimer(float spellCastTimer) {
        this.spellCastTimer = spellCastTimer;
    }

    public static float getSpellCastDuration() {
        return SPELL_CAST_DURATION;
    }

    public float getSpellKnockbackTimer() {
        return spellKnockbackTimer;
    }

    public void setSpellKnockbackTimer(float spellKnockbackTimer) {
        this.spellKnockbackTimer = spellKnockbackTimer;
    }

    public float getJumpHoldTimer() {
        return jumpHoldTimer;
    }

    public void setJumpHoldTimer(float jumpHoldTimer) {
        this.jumpHoldTimer = jumpHoldTimer;
    }

    public boolean isHoldingJump() {
        return isHoldingJump;
    }

    public void setHoldingJump(boolean holdingJump) {
        isHoldingJump = holdingJump;
    }

    public static float getMaxJumpDuration() {
        return MAX_JUMP_DURATION;
    }

    public int getSpellType() {
        return spellType;
    }

    public void setSpellType(int spellType) {
        this.spellType = spellType;
    }

    public boolean isFlying() {
        return flying;
    }

    public void setFlying(boolean flying) {
        this.flying = flying;
    }

    public boolean isGodMode() {
        return godMode;
    }

    public void setGodMode(boolean godMode) {
        this.godMode = godMode;
    }

    public boolean isEmergencyHeal() {
        return emergencyHeal;
    }

    public void setEmergencyHeal(boolean emergencyHeal) {
        this.emergencyHeal = emergencyHeal;
    }

    public boolean isCastingShadowSpell() {
        return castingShadowSpell;
    }

    public void setCastingShadowSpell(boolean castingShadowSpell) {
        this.castingShadowSpell = castingShadowSpell;
    }
}
