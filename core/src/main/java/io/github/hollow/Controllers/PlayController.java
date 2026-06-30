package io.github.hollow.Controllers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import io.github.hollow.models.AppModel;
import io.github.hollow.models.MapHelperModel;
import io.github.hollow.models.PlayerModel;
import io.github.hollow.models.Save;
import io.github.hollow.models.enums.BreakableWall;
import io.github.hollow.models.enums.Entrance;
import io.github.hollow.models.enums.Music;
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

    public PlayController(TiledMap tiledMap, String spawnPointName, int saveSlotId) {
        model = new MapHelperModel(tiledMap, spawnPointName);
        this.saveSlotId = saveSlotId;

        wallHitCounts = new int[model.getBreakableWalls().size()];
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

        for (Rectangle spike : model.getPogoSpikes()) {
            if(weaponHitbox.overlaps(spike)) {
                if(attackDirection == 1) {
                    playerModel.setVelocityY(PlayerModel.getPogoBoost());
                    playerModel.setOnGround(false);

                    playerModel.setCanDoubleJump(true);
                    playerModel.setCanDash(true);

                    // test
                    playerModel.setSoul(playerModel.getSoul() + PlayerModel.getSoulPerHit());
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
}
