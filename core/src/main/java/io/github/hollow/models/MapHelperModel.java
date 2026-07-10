package io.github.hollow.models;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.MapObjects;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import io.github.hollow.Controllers.HuskController;
import io.github.hollow.Controllers.PlayerPhysicsController;
import io.github.hollow.models.enums.BreakableWall;
import io.github.hollow.models.enums.Charm;
import io.github.hollow.models.enums.Entrance;
import io.github.hollow.ui.UiManager;
import io.github.hollow.views.PlayScreen;

import java.util.ArrayList;
import java.util.List;

public class MapHelperModel {
    private List<Vector2> mosquitoSpawnPoints;
    private List<MosquitoModel> mosquitoes;
    private List<HuskModel> husks;
    private List<TiktikModel> tiktiks;
    private List<CrystalGuardianModel> crystalGuardians;
    private List<Rectangle> breakableWallsRectangles;
    private List<BreakableWall> breakableWalls;
    private List<Rectangle> entrancesRectangles;
    private List<Entrance> entrances;
    private List<Rectangle> solidRectangles;
    private List<Rectangle> pogoSpikes;
    private Vector2 spawnPoint;
    private List<FireballModel> activeFireballs;
    private List<ScreamModel> activeScreams;
    private List<CrystalLaserModel> activeCrystalLasers;
    private List<ItemPickupModel> itemPickups;
    private Vector2 zoteSpawnPoint;

    private Rectangle bossRoomRectangle;
    private String bossRoomBossName;
    private Rectangle bossRoomDoorRectangle;
    private Vector2 falseKnightSpawnPoint;

    private FalseKnightModel falseKnight;
    private boolean bossDoorClosed = false;

    public MapHelperModel(TiledMap tiledMap, String spawnPointName) {
        mosquitoSpawnPoints = new ArrayList<>();
        mosquitoes = new ArrayList<>();
        husks = new ArrayList<>();
        tiktiks = new ArrayList<>();
        crystalGuardians = new ArrayList<>();
        entrancesRectangles = new ArrayList<>();
        entrances = new ArrayList<>();
        pogoSpikes = new ArrayList<>();
        solidRectangles = new ArrayList<>();
        breakableWallsRectangles = new ArrayList<>();
        breakableWalls = new ArrayList<>();
        spawnPoint = null;
        activeFireballs = new ArrayList<>();
        activeScreams = new ArrayList<>();
        activeCrystalLasers = new ArrayList<>();
        itemPickups = new ArrayList<>();

        bossRoomRectangle = null;
        bossRoomDoorRectangle = null;
        falseKnightSpawnPoint = null;

        MapObjects objects = tiledMap.getLayers().get("logical").getObjects();
        for(MapObject object : objects) {
            if(object.getName() != null && object.getName().equals("enemySpawn")) {
                float x = object.getProperties().get("x", Float.class);
                float y = object.getProperties().get("y", Float.class);
                if(object.getProperties().containsKey("enemyType") &&
                    object.getProperties().get("enemyType", String.class).equals("mosquito")) {
                    mosquitoes.add(new MosquitoModel(x, y));
                    mosquitoSpawnPoints.add(new Vector2(x, y));
                }
                else if(object.getProperties().containsKey("enemyType") &&
                    object.getProperties().get("enemyType").equals("husk")) {
                    husks.add(new HuskModel(x, y));
                }
                else if(object.getProperties().containsKey("enemyType") &&
                    object.getProperties().get("enemyType").equals("crystallized")) {
                    crystalGuardians.add(new CrystalGuardianModel(x, y));
                }
                else {
                    tiktiks.add(new TiktikModel(x, y));
                }
            }
            else if(object.getName() != null && object.getName().equals("bossSpawn")) {
                if(object.getProperties().containsKey("bossName") &&
                    object.getProperties().get("bossName", String.class).equals("falseKnight")) {
                    falseKnightSpawnPoint = new Vector2(object.getProperties().get("x", Float.class),
                        object.getProperties().get("y", Float.class));
                }
            }
            else if(object.getName() != null && object.getName().equals("itemPickup")) {
                float x = object.getProperties().get("x", Float.class);
                float y = object.getProperties().get("y", Float.class);

                if(object.getProperties().containsKey("itemType") &&
                    object.getProperties().get("itemType", String.class).equals("charm")) {

                    String itemName = object.getProperties().get("itemName", String.class);
                    Charm charm = Charm.valueOf(itemName);

                    itemPickups.add(new ItemPickupModel(x, y, charm));
                }
            }
            else if(object.getName() != null && object.getName().equals("npcSpawn")) {
                if(object.getProperties().containsKey("npcName") &&
                    object.getProperties().get("npcName", String.class).equals("zote")) {
                    float x = object.getProperties().get("x", Float.class);
                    float y = object.getProperties().get("y", Float.class);
                    zoteSpawnPoint = new Vector2(x, y);
                }
            }
            else if(object.getName() != null && object.getName().equals(spawnPointName)) {
                spawnPoint = new Vector2(object.getProperties().get("x", Float.class),
                    object.getProperties().get("y", Float.class));
            }
            else if(object instanceof RectangleMapObject) {
                Rectangle rectangle = ((RectangleMapObject) object).getRectangle();
                Rectangle mapRectangle = new Rectangle(rectangle.x, rectangle.y, rectangle.width, rectangle.height);

                if(object.getName() != null && object.getName().equals("bossRoom") &&
                    object.getProperties().containsKey("bossName")) {
                    bossRoomRectangle = mapRectangle;
                    bossRoomBossName = object.getProperties().get("bossName", String.class);
                }
                else if(object.getName() != null && object.getName().equals("bossRoomDoor") &&
                    object.getProperties().containsKey("roomName") &&
                    object.getProperties().get("roomName", String.class).equals("falseKnight")) {
                    bossRoomDoorRectangle = mapRectangle;
                }
                else if(object.getProperties().containsKey("entrance") &&
                    object.getProperties().get("entrance", Boolean.class)) {
                    entrancesRectangles.add(mapRectangle);
                    entrances.add(Entrance.getEntranceByName(object.getName()));
                    Gdx.app.log("INFO", "the name of entrance is: " + object.getName());
                }
                if(object.getProperties().containsKey("solid") &&
                    object.getProperties().get("solid", Boolean.class)) {
                    solidRectangles.add(mapRectangle);
                }
                else if(object.getProperties().containsKey("type")) {
                    if(object.getProperties().get("type", String.class).equals("spike")) {
                        pogoSpikes.add(mapRectangle);
                    }
                    else if(object.getProperties().get("type", String.class).equals("breakableWall")) {
                        breakableWallsRectangles.add(mapRectangle);
                        breakableWalls.add(BreakableWall.getBreakableWallWith(object.getName()));
                    }
                }
            }
        }

        if(spawnPoint == null) {
            spawnPoint = new Vector2(100, 200);
        }

        if (falseKnightSpawnPoint != null) {
            falseKnight = new FalseKnightModel(falseKnightSpawnPoint.x, falseKnightSpawnPoint.y);
        }
    }

    public Vector2 getSpawnPoint() {
        return spawnPoint;
    }

    public List<Rectangle> getEntrancesRectangles() {
        return entrancesRectangles;
    }

    public List<Entrance> getEntrances() {
        return entrances;
    }

    public List<Rectangle> getSolidRectangles() {
        return solidRectangles;
    }

    public List<Rectangle> getPogoSpikes() {
        return pogoSpikes;
    }

    public List<Rectangle> getBreakableWallsRectangles() {
        return breakableWallsRectangles;
    }

    public List<BreakableWall> getBreakableWalls() {
        return breakableWalls;
    }

    public List<Vector2> getMosquitoSpawnPoints() {
        return mosquitoSpawnPoints;
    }

    public List<MosquitoModel> getMosquitoes() {
        return mosquitoes;
    }

    public List<FireballModel> getActiveFireballs() {
        return activeFireballs;
    }

    public List<ScreamModel> getActiveScreams() {
        return activeScreams;
    }

    public List<HuskModel> getHusks() {
        return husks;
    }

    public List<TiktikModel> getTiktiks() {
        return tiktiks;
    }

    public List<CrystalGuardianModel> getCrystalGuardians() {
        return crystalGuardians;
    }

    public List<CrystalLaserModel> getActiveCrystalLasers() {
        return activeCrystalLasers;
    }

    public List<ItemPickupModel> getItemPickups() {
        return itemPickups;
    }

    public Vector2 getZoteSpawnPoint() {
        return zoteSpawnPoint;
    }

    public Rectangle getBossRoomRectangle() {
        return bossRoomRectangle;
    }

    public String getBossRoomBossName() {
        return bossRoomBossName;
    }

    public Rectangle getBossRoomDoorRectangle() {
        return bossRoomDoorRectangle;
    }

    public Vector2 getFalseKnightSpawnPoint() {
        return falseKnightSpawnPoint;
    }

    public FalseKnightModel getFalseKnight() {
        return falseKnight;
    }

    public boolean isBossDoorClosed() {
        return bossDoorClosed;
    }

    public void setBossDoorClosed(boolean bossDoorClosed) {
        this.bossDoorClosed = bossDoorClosed;
    }
}
