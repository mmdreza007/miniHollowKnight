package io.github.hollow.Controllers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.maps.tiled.TiledMap;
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

    private final MapHelperModel model;
    private int saveSlotId;

    private final int[] wallHitCounts;

    private PlayerModel playerModel;
    private PlayerPhysicsController physicsController;
    private PlayerController playerController;
    private Save save;

    public PlayController(TiledMap tiledMap, String spawnPointName, int saveSlotId, PlayerModel playerModel,
                          PlayerPhysicsController physicsController, PlayerController playerController, Save save) {
        model = new MapHelperModel(tiledMap, spawnPointName);
        this.saveSlotId = saveSlotId;

        wallHitCounts = new int[model.getBreakableWalls().size()];

        this.playerModel = playerModel;
        this.physicsController = physicsController;
        this.playerController = playerController;
        this.save = save;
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
                                       Save save, WallHitListener hitListener, List<MosquitoModel> mosquitoes) {

        for (MosquitoModel mosquito : mosquitoes) {
            if (mosquito.getCurrentState() != MosquitoModel.State.DEATH_AIR &&
                mosquito.getCurrentState() != MosquitoModel.State.DEATH_LAND) {

                if(mosquito.getInvulnerabilityTimer() > 0)
                    continue;

                float paddingX = mosquito.getBounds().width * 0.3f;
                float paddingY = mosquito.getBounds().height * 0.3f;

                Rectangle hitbox = new Rectangle(
                    mosquito.getBounds().x + paddingX, mosquito.getBounds().y + paddingY,
                    mosquito.getBounds().width - 2 * paddingX, mosquito.getBounds().height - 2 * paddingY);

                if (weaponHitbox.overlaps(hitbox)) {
                    int nailDamage = playerModel.getNailDamage();
                    if(save.isCharmEquipped(Charm.UNBREAKABLE_STRENGTH.ordinal()))
                        nailDamage *= 1.6f;

                    mosquito.setHealth(mosquito.getHealth() - nailDamage);
                    mosquito.setInvulnerabilityTimer(0.25f);

                    Music.ENEMY_DAMAGE.getPlayer().run();

                    physicsController.handleKnockback(attackDirection);
                    physicsController.rewardSoul();

                    if(save.isCharmEquipped(Charm.SOUL_CATCHER.ordinal())) {
                        playerModel.setSoul(playerModel.getSoul() + 4);
                    }

                    if (mosquito.getHealth() <= 0) {
                        Music.MOSQUITO_FLY_LOOP.getPlayer().stop();
                        mosquito.setRotation(0);
                        mosquito.getVelocity().set(0, -600f);
                        mosquito.changeState(MosquitoModel.State.DEATH_AIR);
                    }
                    else {
                        float knockbackX = 0;
                        float knockbackY = 0;

                        float heavyBlowMul = save.isCharmEquipped(Charm.HEAVY_BLOW.ordinal()) ? 1.5f : 1;

                        if(attackDirection == 0) {
                            knockbackY = MosquitoController.getChargeSpeed() * heavyBlowMul;
                        }
                        else if(attackDirection == 1) {
                            knockbackY = -MosquitoController.getChargeSpeed() * heavyBlowMul;
                        }
                        else {
                            knockbackX = MosquitoController.getChargeSpeed() * heavyBlowMul *
                                (playerModel.getFacingDirection() > 0 ? 1 : -1);
                        }

                        if (mosquito.getCurrentState() == MosquitoModel.State.ATTACK) {
                            mosquito.getVelocity().set(knockbackX, knockbackY);

                            if (knockbackX != 0) {
                                mosquito.setFacingDirection(knockbackX > 0 ? 1 : -1);
                            }

                            float angle = (float) Math.toDegrees(Math.atan2(mosquito.getVelocity().y,
                                mosquito.getVelocity().x));

                            if (mosquito.getFacingDirection() < 0) {
                                angle += 180f;
                            }

                            mosquito.setRotation(angle);
                        }
                        else {
                            mosquito.getKnockbackVelocity().set(knockbackX, knockbackY);
                            mosquito.setKnockbackTimer(0.15f * heavyBlowMul);
                        }
                    }
                    return;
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

//                    test
//                    playerModel.setSoul(playerModel.getSoul() + PlayerModel.getSoulPerHit());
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

                    return;
                }
            }
        }
    }

    public void update(float delta, float mapWidthPx, boolean gameStopped) {
        if (gameStopped) return;

        checkForEntrance(playerModel.getBounds(), save, playerModel);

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
                for (MosquitoModel mosquito : model.getMosquitoes()) {
                    if (mosquito.getCurrentState() != MosquitoModel.State.DEATH_AIR &&
                        mosquito.getCurrentState() != MosquitoModel.State.DEATH_LAND) {

                        float paddingX = mosquito.getBounds().width * 0.3f;
                        float paddingY = mosquito.getBounds().height * 0.3f;
                        Rectangle enemyHitbox = new Rectangle(
                            mosquito.getBounds().x + paddingX, mosquito.getBounds().y + paddingY,
                            mosquito.getBounds().width - 2 * paddingX,
                            mosquito.getBounds().height - 2 * paddingY
                        );

                        if (fireball.getBounds().overlaps(enemyHitbox)) {
                            mosquito.setHealth(mosquito.getHealth() - fireball.getDamage());

                            if (mosquito.getHealth() <= 0) {
                                Music.MOSQUITO_FLY_LOOP.getPlayer().stop();
                                mosquito.setRotation(0);
                                mosquito.getVelocity().set(fireball.getFacingDirection() * 300f, -600f);
                                mosquito.changeState(MosquitoModel.State.DEATH_AIR);
                            } else {
                                mosquito.getVelocity().set(fireball.getFacingDirection() * 500f, 0);
                                mosquito.setKnockbackTimer(0.18f);
                            }

                            Music.ENEMY_DAMAGE.getPlayer().run();

                            break;
                        }
                    }
                }
            }

            if (destroyed || fireball.getStateTime() > 2.0f) {
                fireballsToRemove.add(fireball);
            }
        }
        fireballs.removeAll(fireballsToRemove);

        if (model.getMosquitoes().isEmpty()) {
            Music.MOSQUITO_FLY_LOOP.getPlayer().stop();
        } else {
            for (MosquitoModel mosquito : model.getMosquitoes()) {
                MosquitoController.update(delta, mosquito, playerModel, physicsController,
                    model.getSolidRectangles(), model.getPogoSpikes(), mapWidthPx);
            }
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
}
