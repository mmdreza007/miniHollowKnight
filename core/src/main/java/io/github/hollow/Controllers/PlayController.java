package io.github.hollow.Controllers;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import io.github.hollow.models.*;
import io.github.hollow.models.enums.*;
import io.github.hollow.ui.UiManager;
import io.github.hollow.views.PlayScreen;

import java.util.ArrayList;
import java.util.List;

public class PlayController {
    public interface WallHitListener {
        void onWallHit(float x, float y, boolean isDestroyed, int attackDirection, int wallIndex);
    }

    private final PlayScreen playScreen;

    private final MapHelperModel model;
    private int saveSlotId;

    private final int[] wallHitCounts;

    private PlayerModel playerModel;
    private PlayerPhysicsController physicsController;
    private PlayerController playerController;
    private Save save;

    public PlayController(PlayScreen playScreen, MapHelperModel model, String spawnPointName, int saveSlotId,
                          PlayerModel playerModel, PlayerPhysicsController physicsController,
                          PlayerController playerController, Save save) {
        this.playScreen = playScreen;

        this.model = model;
        this.saveSlotId = saveSlotId;

        wallHitCounts = new int[model.getBreakableWalls().size()];

        this.playerModel = playerModel;
        this.physicsController = physicsController;
        this.playerController = playerController;
        this.save = save;
    }

    public List<EnemyModel> getAllEnemies() {
        List<EnemyModel> enemies = new ArrayList<>();
        enemies.addAll(model.getMosquitoes());
        enemies.addAll(model.getHusks());
        enemies.addAll(model.getTiktiks());
        enemies.addAll(model.getCrystalGuardians());

        if (model.getFalseKnight() != null) enemies.add(model.getFalseKnight());

        return enemies;
    }

    public Vector2 getSpawnPoint() {
        return model.getSpawnPoint();
    }

    public void checkForEntrance(Rectangle bounds, Save save, PlayerModel playerModel) {
        for(int i = 0; i < model.getEntrancesRectangles().size(); i++) {
            Rectangle rectangle = model.getEntrancesRectangles().get(i);
            Entrance entrance = model.getEntrances().get(i);
            if(bounds.overlaps(rectangle)) {
                Save currentSave = AppModel.getInstance().getSaves()[saveSlotId];
                UiManager.setScreen(new PlayScreen(currentSave, saveSlotId, entrance.getRoom(),
                    entrance.getSpawnPointName(), playerModel));
            }
        }
    }

    public boolean isPosSafe(Vector2 charPos) {
        float buffer = 0f;

        Rectangle leftFootCheck = new Rectangle(charPos.x + buffer,
            charPos.y - 2, 2, 4);

        Rectangle rightFootCheck = new Rectangle(charPos.x + PlayerModel.getCharWidth() - buffer,
            charPos.y - 2, 2, 4);

        boolean leftSupported = false;
        boolean rightSupported = false;

        for (Rectangle solid : model.getSolidRectangles()) {
            if (solid.overlaps(leftFootCheck)) leftSupported = true;
            if (solid.overlaps(rightFootCheck)) rightSupported = true;
            if (leftSupported && rightSupported) break;
        }

        return leftSupported && rightSupported;
    }

    public void handleAttackCollisions(Rectangle weaponHitbox, int attackDirection,
                                       PlayerModel playerModel, PlayerPhysicsController physicsController,
                                       Save save, WallHitListener hitListener) {

        float playerCenterX = playerModel.getCharPos().x + PlayerModel.getCharWidth() / 2f;

        for (EnemyModel enemy : getAllEnemies()) {
            if (!enemy.isDead() && enemy.getInvulnerabilityTimer() <= 0 && weaponHitbox.overlaps(enemy.getHitbox())) {
                int nailDamage = playerModel.getNailDamage();
                if (save.isCharmEquipped(Charm.UNBREAKABLE_STRENGTH.ordinal()))
                    nailDamage *= 1.6f;

                if (enemy instanceof CrystalGuardianModel) {
                    CrystalGuardianController.cancelLaser((CrystalGuardianModel) enemy, model.getActiveCrystalLasers());
                }

                boolean hasHeavyBlow = save.isCharmEquipped(Charm.HEAVY_BLOW.ordinal());
                enemy.onNailHit(nailDamage, attackDirection, playerCenterX, hasHeavyBlow,
                    playerModel.getFacingDirection(), save);

                Music.ENEMY_DAMAGE.getPlayer().run();

                if (attackDirection == 1) {
                    playerModel.setVelocityY(PlayerModel.getPogoBoost());
                    playerModel.setOnGround(false);

                    playerModel.setCanDoubleJump(true);
                    playerModel.setCanDash(true);
                }
                else {
                    physicsController.handleKnockback(attackDirection);
                }

                physicsController.rewardSoul();

                if (save.isCharmEquipped(Charm.SOUL_CATCHER.ordinal())) {
                    playerModel.setSoul(playerModel.getSoul() + 4);
                }
            }
        }

        ZoteModel zote = playScreen.getZoteModel();
        if (zote != null && zote.getInvulnerabilityTimer() <= 0 && zote.getCurrentState() != ZoteModel.State.TALKING) {
            if (weaponHitbox.overlaps(zote.getHitbox())) {
                zote.takeHitFromPlayer();
                physicsController.rewardSoul();
                if (attackDirection == 1) {
                    playerModel.setVelocityY(PlayerModel.getPogoBoost());
                    playerModel.setOnGround(false);
                    playerModel.setCanDoubleJump(true);
                    playerModel.setCanDash(true);
                }
                else {
                    physicsController.handleKnockback(attackDirection);
                }
            }
        }

        for (Rectangle spike : model.getPogoSpikes()) {
            if(weaponHitbox.overlaps(spike)) {
                if(attackDirection == 1) {
                    playerModel.setVelocityY(PlayerModel.getPogoBoost());
                    playerModel.setOnGround(false);

                    playerModel.setCanDoubleJump(true);
                    playerModel.setCanDash(true);
                }
                else {
                    physicsController.handleKnockback(attackDirection);
                }

                return;
            }
        }

        for(int i = 0; i < model.getBreakableWalls().size(); i++) {
            int wallId = model.getBreakableWalls().get(i).getId();

            if(!save.getBrokenWalls(wallId)) {
                Rectangle wallRectangle = model.getBreakableWallsRectangles().get(i);

                if(weaponHitbox.overlaps(wallRectangle)) {
                    wallHitCounts[i]++;
                    physicsController.handleKnockback(attackDirection);

                    float spawnX = wallRectangle.x + wallRectangle.width / 2;
                    float spawnY = wallRectangle.y + wallRectangle.height / 2;

                    boolean isDestroyed = wallHitCounts[i] >= 3;
                    hitListener.onWallHit(spawnX, spawnY, isDestroyed, attackDirection, i);

                    if(wallHitCounts[i] >= 3) {
                        save.setBrokenWalls(true, wallId);
                        AppModel.getInstance().setSave(saveSlotId, save);
                        AppModel.getInstance().save();
                    }

                    if(wallHitCounts[i] == 1) {
                        Music.BREAKABLE_WALL_HIT1.getPlayer().run();
                    }
                    else if(wallHitCounts[i] == 2) {
                        Music.BREAKABLE_WALL_HIT2.getPlayer().run();
                    }
                    else if(wallHitCounts[i] == 3) {
                        Music.BREAKABLE_WALL_DEATH.getPlayer().run();
                    }
                }
            }
        }
    }

    public void update(float delta, float mapWidthPx, boolean gameStopped) {
        if (gameStopped) return;

        checkForEntrance(playerModel.getBounds(), save, playerModel);

        if (model.getFalseKnight() != null) {
            FalseKnightModel falseKnight = model.getFalseKnight();

            if (!falseKnight.isDead()) {
                boolean shouldClose = FalseKnightController.update(delta, falseKnight, playerModel,
                    physicsController, getSolidRectangles(save), model.getBossRoomRectangle(),
                    model.getBossRoomDoorRectangle(), model.isBossDoorClosed(), save);

                if (shouldClose && !model.isBossDoorClosed()) {
                    model.setBossDoorClosed(true);
                }

                applyFalseKnightContactDamage(falseKnight);
            }
            else if (model.isBossDoorClosed()) {
                model.setBossDoorClosed(false);
            }
        }

        if (playerModel.isDashing() && save.isCharmEquipped(Charm.SHARP_SHADOW.ordinal())) {
            for (EnemyModel enemy : getAllEnemies()) {
                if (!enemy.isDead() && enemy.getInvulnerabilityTimer() <= 0) {
                    if (playerModel.getBounds().overlaps(enemy.getHitbox())) {
                        if (enemy instanceof CrystalGuardianModel) {
                            CrystalGuardianController.cancelLaser((CrystalGuardianModel) enemy, model.getActiveCrystalLasers());
                        }
                        enemy.onDashHit(playerModel.getNailDamage(), save);
                        Music.ENEMY_DAMAGE.getPlayer().run();
                    }
                }
            }
        }

        if (playerModel.isOnGround() && isPosSafe(playerModel.getCharPos())) {
            playerModel.setLastSafePoint(playerModel.getCharPos());
        }

        physicsController.checkHazardCollisions(getPogoSpikes());

        if (!playerModel.isDead()) {
            playerController.handleInput(delta);
        }

        physicsController.update(delta, getSolidRectangles(save), mapWidthPx);

        List<FireballModel> fireballs = model.getActiveFireballs();
        List<FireballModel> fireballsToRemove = new ArrayList<>();
        List<Rectangle> solids = getSolidRectangles(save);

        for (FireballModel fireball : fireballs) {
            fireball.update(delta);

            boolean destroyed = false;

            for (Rectangle solid : solids) {
                if (fireball.getBounds().overlaps(solid)) {
                    destroyed = true;
                    break;
                }
            }

            if (!destroyed) {
                float fireballCenterX = fireball.getPosition().x + fireball.getBounds().width / 2f;
                for (EnemyModel enemy : getAllEnemies()) {
                    if (!enemy.isDead() && enemy.getSpellInvulnerabilityTimer() <= 0) {
                        if (fireball.getBounds().overlaps(enemy.getHitbox())) {
                            if (enemy instanceof CrystalGuardianModel) {
                                CrystalGuardianController.cancelLaser((CrystalGuardianModel) enemy,
                                    model.getActiveCrystalLasers());
                            }
                            enemy.onFireballHit(fireball.getDamage(), fireball.getFacingDirection(), fireballCenterX,
                                save);
                            Music.ENEMY_DAMAGE.getPlayer().run();
                        }
                    }
                }
            }

            if (destroyed || fireball.getStateTime() > 2.0f) {
                fireballsToRemove.add(fireball);
            }
        }
        fireballs.removeAll(fireballsToRemove);

        List<ScreamModel> activeScreams = model.getActiveScreams();
        List<ScreamModel> screamsToRemove = new ArrayList<>();

        float playerCenterX = playerModel.getCharPos().x + PlayerModel.getCharWidth() / 2f;

        for (ScreamModel scream : activeScreams) {
            scream.update(delta);

            int tickDamage = scream.pollNextTickDamage();
            if (tickDamage > 0) {
                for (EnemyModel enemy : getAllEnemies()) {
                    if (!enemy.isDead() && scream.getBounds().overlaps(enemy.getHitbox())) {
                        if (enemy instanceof CrystalGuardianModel) {
                            CrystalGuardianController.cancelLaser((CrystalGuardianModel) enemy,
                                model.getActiveCrystalLasers());
                        }
                        enemy.onScreamHit(tickDamage, playerCenterX, save);
                        Music.ENEMY_DAMAGE.getPlayer().run();
                    }
                }
            }

            if (scream.getStateTime() >= ScreamModel.getMaxScreamDuration()) {
                screamsToRemove.add(scream);
            }
        }
        activeScreams.removeAll(screamsToRemove);

        if (model.getMosquitoes().isEmpty()) {
            Music.MOSQUITO_FLY_LOOP.getPlayer().stop();
        }
        else {
            for (MosquitoModel mosquito : model.getMosquitoes()) {
                MosquitoController.update(delta, mosquito, playerModel, physicsController,
                    model.getSolidRectangles(), model.getPogoSpikes(), mapWidthPx);
            }
        }

        for (HuskModel husk : model.getHusks()) {
            HuskController.update(delta, husk, playerModel, physicsController,
                getSolidRectangles(save), model.getPogoSpikes());
        }

        for (TiktikModel tiktik : model.getTiktiks()) {
            TiktikController.update(delta, tiktik, playerModel, physicsController, model.getSolidRectangles(),
                model.getPogoSpikes());
        }

        for (CrystalGuardianModel guardian : model.getCrystalGuardians()) {
            CrystalGuardianController.update(delta, guardian, playerModel, physicsController,
                getSolidRectangles(save), model.getPogoSpikes(), model.getActiveCrystalLasers());
        }

        List<CrystalLaserModel> crystalLasers = model.getActiveCrystalLasers();
        List<CrystalLaserModel> lasersToRemove = new ArrayList<>();

        for (CrystalLaserModel laser : crystalLasers) {
            laser.update(delta);

            if (laser.isDamaging() && laser.overlapsPlayer(playerModel.getBounds())) {
                physicsController.takeDamage(laser.getDamage(), laser.getOrigin().x);
            }

            if (laser.isFinished()) {
                lasersToRemove.add(laser);
            }
        }
        crystalLasers.removeAll(lasersToRemove);
    }

    private void applyFalseKnightContactDamage(FalseKnightModel falseKnight) {
        Rectangle playerBounds = playerModel.getBounds();

        if (falseKnight.getHitbox().overlaps(playerBounds)) {
            physicsController.takeDamage(1, falseKnight.getPosition().x);
        }

        if(falseKnight.getState() == FalseKnightModel.State.ATTACK &&
            falseKnight.getMaceSlamHitbox().overlaps(playerBounds)) {
            physicsController.takeDamage(1, falseKnight.getPosition().x);
        }

        if (falseKnight.isWaveActive() && falseKnight.getWaveHitbox().overlaps(playerBounds)) {
            physicsController.takeDamage(2, falseKnight.getWaveHitbox().x);
        }
    }

    public List<Rectangle> getPogoSpikes() {
        return model.getPogoSpikes();
    }

    public List<Rectangle> getSolidRectangles(Save save) {
        List<Rectangle> solidRects = new ArrayList<>(model.getSolidRectangles());
        for(int i = 0; i < model.getBreakableWalls().size(); i++) {
            if(!save.getBrokenWalls(model.getBreakableWalls().get(i).getId()))
                solidRects.add(model.getBreakableWallsRectangles().get(i));
        }
        if (model.isBossDoorClosed() && model.getBossRoomDoorRectangle() != null) {
            solidRects.add(model.getBossRoomDoorRectangle());
        }
        return solidRects;
    }

    public List<BreakableWall> getBreakableWalls() {
        return model.getBreakableWalls();
    }

    public List<Rectangle> getBreakableWallsRectangles() {
        return model.getBreakableWallsRectangles();
    }

    public List<MosquitoModel> getMosquitoes() {
        return model.getMosquitoes();
    }

    public List<FireballModel> getActiveFireballs() {
        return model.getActiveFireballs();
    }

    public List<ScreamModel> getActiveScreams() {
        return model.getActiveScreams();
    }

    public List<HuskModel> getHusks() {
        return model.getHusks();
    }

    public List<TiktikModel> getTiktiks() {
        return model.getTiktiks();
    }

    public List<CrystalGuardianModel> getCrystalGuardians() {
        return model.getCrystalGuardians();
    }

    public List<CrystalLaserModel> getActiveCrystalLasers() {
        return model.getActiveCrystalLasers();
    }

    public List<ItemPickupModel> getItemPickups() {
        return model.getItemPickups();
    }

    public ItemPickupModel getNearbyUncollectedPickup(Rectangle playerBounds, Save save) {
        for (ItemPickupModel pickup : model.getItemPickups()) {
            if (!save.isCharmUnlocked(pickup.getCharm().ordinal()) &&
                playerBounds.overlaps(pickup.getInteractBounds())) {
                return pickup;
            }
        }
        return null;
    }
}
