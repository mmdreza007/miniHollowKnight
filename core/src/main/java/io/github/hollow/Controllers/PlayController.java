package io.github.hollow.Controllers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import io.github.hollow.models.AppModel;
import io.github.hollow.models.MapHelperModel;
import io.github.hollow.models.PlayerModel;
import io.github.hollow.models.Save;
import io.github.hollow.models.enums.Entrance;
import io.github.hollow.ui.UiManager;
import io.github.hollow.views.PlayScreen;

import java.util.ArrayList;
import java.util.List;

public class PlayController {
    private final MapHelperModel model;

    public PlayController(TiledMap tiledMap, String spawnPointName) {
        model = new MapHelperModel(tiledMap, spawnPointName);
    }

    public Vector2 getSpawnPoint() {
        return model.getSpawnPoint();
    }

    public void checkForEntrance(Rectangle bounds, Save save, PlayerModel playerModel) {
        for(int i = 0; i < model.getEntrancesRectangles().size(); i++) {
            Rectangle rectangle = model.getEntrancesRectangles().get(i);
            Entrance entrance = model.getEntrances().get(i);
            if(bounds.overlaps(rectangle)) {
                UiManager.setScreen(new PlayScreen(save, entrance.getRoom(), entrance.getSpawnPointName(),
                    playerModel));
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
                                        PlayerModel playerModel, PlayerPhysicsController physicsController) {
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
}
