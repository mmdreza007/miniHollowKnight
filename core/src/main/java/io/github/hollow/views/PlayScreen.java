package io.github.hollow.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Cursor;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.*;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import io.github.hollow.Controllers.*;
import io.github.hollow.models.*;
import io.github.hollow.models.enums.Bench;
import io.github.hollow.models.enums.Charm;
import io.github.hollow.models.enums.Music;
import io.github.hollow.models.enums.Room;
import io.github.hollow.navigation.GameScreenRouter;
import io.github.hollow.navigation.PauseReturnState;
import io.github.hollow.navigation.ScreenRouter;
import io.github.hollow.ui.AchievementNotificationOverlay;
import io.github.hollow.ui.UiManager;

import java.util.Arrays;

public class PlayScreen implements Screen {
    private PlayerController playerController;

    private final Save save;
    private final int saveSlotId;

    private final Room room;
    private final String spawnPointName;

    private MapHelperModel mapHelper;

    private SpriteBatch spriteBatch;
    private ShapeRenderer shapeRenderer;

    private OrthographicCamera camera;
    private FitViewport viewport;

    private OrthographicCamera uiCamera;
    private FitViewport uiViewport;

    private static final float VIEWPORT_WIDTH = 1920f;
    private static final float VIEWPORT_HEIGHT = 1080f;

    private static final float SPRITE_WIDTH = 180f;
    private static final float SPRITE_HEIGHT = 120f;
    private static final float SCALE = 1.8f;

    private HeadsUpDisplay hud;

    private boolean isPaused = false;
    private PauseOverlay pauseOverlay;

    private final ScreenRouter router = new GameScreenRouter();

    private boolean isInventoryOpen = false;
    private CharmInventoryOverlay charmInventoryOverlay;
    private CharmController charmController;

    private ItemPickupOverlay itemPickupOverlay;
    private ItemPickupModel nearbyPickup;
    private boolean wasInteractPressed = false;
    private boolean wasAnyInputPressed = false;

    private BossDefeatOverlay bossDefeatOverlay;

    private float stateTime = 0f;
    private float[] secretRoomOpacity;
    private float[] wallOffsetDirs;
    private float[] wallOffsetAmounts;

    private TextureAtlas knightAtlas;
    private Animation<TextureRegion> idleAnimation;
    private Animation<TextureRegion> runIntroAnimation;
    private Animation<TextureRegion> runLoopAnimation;
    private Animation<TextureRegion> jumpAnimation;
    private Animation<TextureRegion> fallIntroAnimation;
    private Animation<TextureRegion> fallLoopAnimation;
    private Animation<TextureRegion> doubleJumpAnimation;
    private Animation<TextureRegion> dashAnimation;
    private Animation<TextureRegion> upSlashAnimation;
    private Animation<TextureRegion> downSlashAnimation;
    private Animation<TextureRegion> slashAnimation;
    private Animation<TextureRegion> upSlashEffectAnimation;
    private Animation<TextureRegion> downSlashEffectAnimation;
    private Animation<TextureRegion> slashEffectAnimation;
    private Animation<TextureRegion> dashEffectAnimation;
    private Animation<TextureRegion> wallSlideAnimation;
    private Animation<TextureRegion> wallJumpAnimation;
    private Animation<TextureRegion> focusStartAnimation;
    private Animation<TextureRegion> focusLoopAnimation;
    private Animation<TextureRegion> focusGetAnimation;
    private Animation<TextureRegion> focusEndAnimation;
    private Animation<TextureRegion> hazardDamageAnimation;
    private Animation<TextureRegion> deathAnimation;
    private Animation<TextureRegion> castFireballAnimation;
    private Animation<TextureRegion> castScreamAnimation;
    private Animation<TextureRegion> shadowDashAnimation;
    private Animation<TextureRegion> castShadowFireballAnimation;
    private Animation<TextureRegion> castShadowScreamAnimation;
    private Animation<TextureRegion> shadowBallAnimation;
    private Animation<TextureRegion> shadowScreamAnimation;

    private Animation<TextureRegion> mosquitoIdleAnimation;
    private Animation<TextureRegion> mosquitoTurnAnimation;
    private Animation<TextureRegion> mosquitoAnticipateAnimation;
    private Animation<TextureRegion> mosquitoAttackAnimation;
    private Animation<TextureRegion> mosquitoDeathAirAnimation;
    private Animation<TextureRegion> mosquitoDeathLandAnimation;

    private Animation<TextureRegion> fireballAnimation;
    private Animation<TextureRegion> screamAnimation;

    private TiledMap tiledMap;
    private OrthogonalTiledMapRenderer renderer;
    private float mapWidthPx;
    private float mapHeightPx;
    private int[] backgroundLayers;
    private int[] closeBackgroundLayers;
    private int[] mainLayers;

    private int[] secretRoomLayers;
    private int[] secretRoomLayersWallId;

    private GameInputProcessor inputProcessor;
    private PlayerModel playerModel;
    private PlayerPhysicsController physicsController;
    private PlayController playController;

    private Texture breakableWallTexture;
    private Texture ruinedWallTexture;

    private Array<ParticleEffect> activeEffects;

    private HuskView huskView;
    private TiktikView tiktikView;
    private CrystalGuardianView crystalGuardianView;
    private CrystalLaserView crystalLaserView;

    private FalseKnightView falseKnightView;

    private ZoteModel zoteModel;
    private ZoteView zoteView;
    private ZoteDialogueOverlay zoteDialogue;

    private ParticleEffect backgroundParticle;

    public PlayScreen(Save save, int saveSlotId, Room room, String spawnPointName) {
        this.save = save;
        this.saveSlotId = saveSlotId;
        this.room = room;
        this.spawnPointName = spawnPointName;
    }

    public PlayScreen(Save save, int saveSlotId, Room room, String spawnPointName, PlayerModel playerModel) {
        this.save = save;
        this.saveSlotId = saveSlotId;
        this.room = room;
        this.spawnPointName = spawnPointName;
        this.playerModel = playerModel;
    }

    @Override
    public void show() {
        AppModel.getInstance().setCurrentMusic(room.getBiome().getMusic());
        AppModel.getInstance().getCurrentMusic().getPlayer().run();

        tiledMap = new TmxMapLoader().load(room.getTiledMapPath());
        renderer = new OrthogonalTiledMapRenderer(tiledMap, 1f);
        int tileWidth = tiledMap.getProperties().get("tilewidth", Integer.class);
        int tileHeight = tiledMap.getProperties().get("tileheight", Integer.class);
        int mapCols = tiledMap.getProperties().get("width", Integer.class);
        int mapRows = tiledMap.getProperties().get("height", Integer.class);
        mapWidthPx = mapCols * tileWidth;
        mapHeightPx = mapRows * tileHeight;

        mapHelper = new MapHelperModel(tiledMap, spawnPointName);

        if(playerModel == null) {
            playerModel = new PlayerModel(mapHelper.getSpawnPoint());
        }
        else {
            playerModel = new PlayerModel(mapHelper.getSpawnPoint(), playerModel);
        }
        physicsController = new PlayerPhysicsController(playerModel, save, saveSlotId);

        inputProcessor = new GameInputProcessor();
        Gdx.input.setInputProcessor(inputProcessor);

        playerController = new PlayerController(playerModel, physicsController, null, inputProcessor, save,
            new PlayerViewListener() {
                @Override
                public void onAnimationStateReset() {
                    resetStateTime();
                }

                @Override
                public void onSpawnDustParticle(float x, float y, boolean isDestroyed, int attackDirection, int wallId) {
                    spawnDustParticle(x, y, isDestroyed, attackDirection, wallId);
                }

                @Override
                public void playSound(Music sound) {
                    sound.getPlayer().run();
                }

                @Override
                public void stopSound(Music sound) {
                    sound.getPlayer().stop();
                }
            });
        playController = new PlayController(this, mapHelper, spawnPointName, saveSlotId, playerModel,
            physicsController, playerController, save);
        playerController.setPlayController(playController);

        spriteBatch = new SpriteBatch();
        shapeRenderer = new ShapeRenderer();

        breakableWallTexture = new Texture(Gdx.files.internal("pictures/breakableWalls/breakableWall00.png"));
        ruinedWallTexture = new Texture(Gdx.files.internal("pictures/breakableWalls/ruinedWall00.png"));

        hud = new HeadsUpDisplay();

        initAnimations();

        backgroundLayers = new int[] {tiledMap.getLayers().getIndex("background")};
        closeBackgroundLayers = new int[] {tiledMap.getLayers().getIndex("closeBackground")};
        mainLayers = new int[] {tiledMap.getLayers().getIndex("main")};

        secretRoomLayers = new int[playController.getBreakableWalls().size()];
        secretRoomLayersWallId = new int[playController.getBreakableWalls().size()];
        secretRoomOpacity = new float[playController.getBreakableWalls().size()];
        wallOffsetDirs = new float[playController.getBreakableWalls().size()];
        wallOffsetAmounts = new float[playController.getBreakableWalls().size()];

        int id = 0;
        for(int i = 0; i < tiledMap.getLayers().size(); i++) {
            MapLayer layer = tiledMap.getLayers().get(i);

            if(layer.getProperties().containsKey("secretRoom") &&
                layer.getProperties().get("secretRoom", boolean.class)) {

                secretRoomLayers[id] = i;
                secretRoomLayersWallId[id] = layer.getProperties().get("wallId",
                    Integer.class);

                Gdx.app.log("DEBUG", "secret layer: " + layer.getName() + " -> " + i);
            }
        }
        Arrays.fill(secretRoomOpacity, 1);

        camera = new OrthographicCamera();
        viewport = new FitViewport(VIEWPORT_WIDTH, VIEWPORT_HEIGHT, camera);
        viewport.apply();

        uiCamera = new OrthographicCamera();
        uiViewport = new FitViewport(VIEWPORT_WIDTH, VIEWPORT_HEIGHT, uiCamera);
        uiViewport.apply();

        uiCamera.position.set(VIEWPORT_WIDTH / 2, VIEWPORT_HEIGHT / 2, 0);
        uiCamera.update();

        if (mapHelper.getZoteSpawnPoint() != null) {
            zoteModel = new ZoteModel(mapHelper.getZoteSpawnPoint().x, mapHelper.getZoteSpawnPoint().y);
            zoteView = new ZoteView();
            zoteDialogue = new ZoteDialogueOverlay(uiViewport, save, saveSlotId);
        }

        pauseOverlay = new PauseOverlay(uiViewport, new PauseOverlay.PauseMenuListener() {
            @Override
            public void onResume() {
                isPaused = false;
                pauseOverlay.setVisible(false);
                Gdx.input.setInputProcessor(inputProcessor);
                Gdx.input.setCursorCatched(true);
            }

            @Override
            public void onOptions() {
                PauseReturnState.set(save, saveSlotId);
                router.navigateToOptions();
            }

            @Override
            public void onGuide() {
                PauseReturnState.set(save, saveSlotId);
                router.navigateToGuide();
            }

            @Override
            public void onQuit() {
                router.navigateToMainMenu();
            }
        });

        charmController = new CharmController(save, saveSlotId);
        charmInventoryOverlay = new CharmInventoryOverlay(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(),
            charmController);

        itemPickupOverlay = new ItemPickupOverlay(uiViewport);
        itemPickupOverlay.setListener(() -> Gdx.input.setInputProcessor(inputProcessor));

        bossDefeatOverlay = new BossDefeatOverlay(uiViewport, new BossDefeatOverlay.EndMenuListener() {
            @Override
            public void onReset() {
                AppModel.getInstance().setSave(saveSlotId, new Save(Bench.SPAWN));
                router.navigateToPlayScreen(AppModel.getInstance().getSaves()[saveSlotId], saveSlotId);
            }

            @Override
            public void onBackToMainMenu() {
                router.navigateToMainMenu();
            }
        });

        activeEffects = new Array<>();

        backgroundParticle = new ParticleEffect();
        backgroundParticle.load(Gdx.files.internal(room.getBiome().getParticlePath()),
            Gdx.files.internal("particles"));
        backgroundParticle.start();

        huskView = new HuskView();
        tiktikView = new TiktikView();
        crystalGuardianView = new CrystalGuardianView();
        crystalLaserView = new CrystalLaserView();

        falseKnightView = new FalseKnightView();

        Gdx.input.setCursorCatched(true);
        Gdx.graphics.setSystemCursor(Cursor.SystemCursor.Arrow);
    }

    private void initAnimations() {
        knightAtlas = new TextureAtlas(Gdx.files.internal("animations/knight/Knight.atlas"));

        idleAnimation = initAnimation("animations/idle/Idle_%03d.png", 0, 8, 0.1f);
        runIntroAnimation = initAnimation("animations/run/Run_%03d.png", 0, 2, 0.06f);
        runLoopAnimation = initAnimation("animations/run/Run_%03d.png", 3, 12, 0.06f);
        jumpAnimation = initAnimation("animations/jump/Airborne_%03d.png", 0, 11, 0.1f);
        fallIntroAnimation = initAnimation("animations/fall/Fall_%03d.png", 0, 2, 0.05f);
        fallLoopAnimation = initAnimation("animations/fall/Fall_%03d.png", 3, 5, 0.08f);
        doubleJumpAnimation = initAnimation("animations/doubleJump/Double Jump_%03d.png",
            0, 7, 0.07f);
        dashAnimation = initAnimation("animations/dash/Dash_%03d.png", 0, 11, 0.05f);
        upSlashAnimation = initAnimation("animations/upSlash/UpSlash_%03d.png",
            0, 4, 0.05f);
        downSlashAnimation = initAnimation("animations/downSlash/DownSlash_%03d.png",
            0, 4, 0.05f);
        slashAnimation = initAnimation("animations/slash/Slash_%03d.png", 0, 4, 0.05f);
        upSlashEffectAnimation = initAnimation("animations/effects/upSlash/UpSlashEffect_%03d.png",
            0, 5, 0.04f);
        downSlashEffectAnimation = initAnimation("animations/effects/downSlash/DownSlashEffect_%03d.png",
            0, 5, 0.04f);
        slashEffectAnimation = initAnimation("animations/effects/slash/SlashEffect_%03d.png",
            0, 5, 0.04f);
        dashEffectAnimation = initAnimation("animations/effects/dash/Dash Effect_%03d.png",
            0, 7, 0.025f);
        wallSlideAnimation = initAnimation("animations/wallSliding/Wall Slide_%03d.png",
            0, 3, 0.1f);
        wallJumpAnimation = initAnimation("animations/wallJump/Walljump_%03d.png", 0, 8,
            0.05f);
        focusStartAnimation = initAnimation("animations/focus/start/Focus Start_%03d.png", 0, 2,
            0.08f);
        focusLoopAnimation = initAnimation("animations/focus/mid/Focus_%03d.png", 0, 6,
            0.07f);
        focusGetAnimation = initAnimation("animations/focus/get/Focus Get_%03d.png", 0, 5,
            0.06f);
        focusEndAnimation = initAnimation("animations/focus/end/Focus End_%03d.png", 0, 2,
            0.08f);
        hazardDamageAnimation = initAnimation("animations/death/Death_%03d.png", 3, 6,
            0.08f);
        deathAnimation = initAnimation("animations/death/Death_%03d.png", 0, 17,
            0.08f);
        castFireballAnimation = initAnimation("animations/spell/Fireball Cast_%03d.png", 0, 8,
            0.05f);
        castScreamAnimation = initAnimation("animations/spell/Scream_%03d.png", 0, 6,
            0.06f);
        shadowDashAnimation = initAnimation("animations/shadowDash/Shadow Dash_%03d.png", 0, 10,
            0.035f);
        castShadowFireballAnimation = initAnimation("animations/shadowSpells/Shadow Fireball Cast_%03d.png",
            0, 4, 0.05f);
        castShadowScreamAnimation = initAnimation("animations/shadowSpells/Shadow Scream_%03d.png",
            0, 10, 0.05f);
        shadowBallAnimation = initAnimation("animations/shadowSpells/ShadowBall_%03d.png", 0, 5,
            0.05f);
        shadowScreamAnimation = initAnimation("animations/shadowSpells/ShadowScream_%03d.png", 0, 11,
            0.033f);

        mosquitoIdleAnimation = initAnimation("animations/mosquito/Idle_%03d.png", 0, 7,
            0.07f);
        mosquitoTurnAnimation = initAnimation("animations/mosquito/Turn_%03d.png", 0, 1,
            0.08f);
        mosquitoAnticipateAnimation = initAnimation("animations/mosquito/Attack Anticipate_%03d.png",
            0, 5, 0.12f);
        mosquitoAttackAnimation = initAnimation("animations/mosquito/Attack_%03d.png", 0, 2,
            0.04f);
        mosquitoDeathAirAnimation = initAnimation("animations/mosquito/Death Air_%03d.png", 0, 2,
            0.08f);
        mosquitoDeathLandAnimation = initAnimation("animations/mosquito/Death Land_%03d.png", 0, 1,
            0.1f);

        fireballAnimation = initAnimation("animations/spell/SoulBall_%03d.png", 0, 3,
            0.05f);
        screamAnimation = initAnimation("animations/spell/SoulScream_%03d.png", 0, 12,
            0.033f);
    }

    private Animation<TextureRegion> initAnimation(String format, int start, int end, float frameDuration) {
        int frameCount = end - start + 1;
        Texture[] frames = new Texture[frameCount];
        TextureRegion[] animationFrames = new TextureRegion[frameCount];

        for (int i = start; i <= end; i++) {
            String fileName = String.format(format, i);

            int id = i - start;
            frames[id] = new Texture(Gdx.files.internal(fileName));
            animationFrames[id] = new TextureRegion(frames[id]);
        }

        return new Animation<>(frameDuration, animationFrames);
    }

    @Override
    public void render(float delta) {
        if(delta > 0.03f)
            delta = 0.03f;
        save.addTime(delta);
        AppModel.getInstance().save();

        if (Gdx.input.isKeyJustPressed(com.badlogic.gdx.Input.Keys.ESCAPE)) {
            if(isInventoryOpen) {
                isInventoryOpen = false;
                charmInventoryOverlay.setVisible(false);

                inputProcessor.clear();
                playerModel.setVelocityX(0);
                Music.HERO_WALK_STONE.getPlayer().stop();

                Gdx.input.setInputProcessor(inputProcessor);
                Gdx.input.setCursorCatched(true);
            }
            else {
                isPaused = !isPaused;
                pauseOverlay.setVisible(isPaused);
                if (!isPaused) {
                    Gdx.input.setInputProcessor(inputProcessor);
                    Gdx.input.setCursorCatched(true);
                }
                else {
                    Gdx.input.setCursorCatched(false);
                }
            }
        }

        if (mapHelper.getFalseKnight() != null && mapHelper.getFalseKnight().isDead() && !bossDefeatOverlay.isVisible()) {
            bossDefeatOverlay.setStats(save.getDeathCount(), save.getKillCount(), save.getDurationStr());
            bossDefeatOverlay.setVisible(true);
            Gdx.input.setCursorCatched(false);
        }

        handleCheats();

        if(inputProcessor.isInventory()) {
            if (!isPaused) {
                isInventoryOpen = !isInventoryOpen;
                charmInventoryOverlay.setVisible(isInventoryOpen);

                inputProcessor.clear();
                playerModel.setVelocityX(0);
                Music.HERO_WALK_STONE.getPlayer().stop();

                if (!isInventoryOpen) {
                    Gdx.input.setInputProcessor(inputProcessor);
                    Gdx.input.setCursorCatched(true);
                }
            }
        }

        boolean isPeeking = isInventoryOpen && inputProcessor.isInventoryHeldDown();
        boolean isZoteDialogActive = zoteDialogue != null && zoteDialogue.isActive();
        boolean gameStopped = isPaused || (isInventoryOpen && !isPeeking) || itemPickupOverlay.isRevealVisible() ||
            isZoteDialogActive;

        boolean interactPressed = inputProcessor.isMoveUp();
        boolean anyInputPressed = Gdx.input.isKeyPressed(com.badlogic.gdx.Input.Keys.ANY_KEY) || Gdx.input.isTouched();

        if (itemPickupOverlay.isRevealVisible()) {
            if (anyInputPressed && !wasAnyInputPressed) {
                itemPickupOverlay.dismissReveal();
            }
        }
        else if (!isPaused && !isInventoryOpen) {
            nearbyPickup = playController.getNearbyUncollectedPickup(playerModel.getBounds(), save);
            if (nearbyPickup != null) {
                itemPickupOverlay.showPrompt(KeybindManager.getControlString("KEY_UP"));
                if (interactPressed && !wasInteractPressed) {
                    charmController.unlockCharm(nearbyPickup.getCharm().ordinal());
                    itemPickupOverlay.showReveal(nearbyPickup.getCharm());
                    nearbyPickup = null;
                }
            }
            else {
                itemPickupOverlay.hidePrompt();
            }
        }

        if (zoteModel != null) {
            if (isZoteDialogActive) {
                zoteDialogue.update(delta);
                zoteModel.addStateTime(delta);
                stateTime += delta;
                for(EnemyModel enemy : playController.getAllEnemies())
                    enemy.setStateTime(enemy.getStateTime() + delta);
            }
            else if (!gameStopped) {
                if (!zoteModel.isAggro() && playerModel.getBounds().overlaps(zoteModel.getBounds())) {
                    itemPickupOverlay.showPrompt(KeybindManager.getControlString("KEY_UP"));
                    if (interactPressed && !wasInteractPressed) {
                        zoteDialogue.startDialogue(zoteModel);
                    }
                }
                ZoteController.update(delta, zoteModel, playerModel, playController.getSolidRectangles(save),
                    physicsController, mapWidthPx);
            }
        }

        wasInteractPressed = interactPressed;
        wasAnyInputPressed = anyInputPressed;

        if(!gameStopped) {
            playController.update(delta, mapWidthPx, gameStopped);
            playerController.handleInput(delta);

            ScreenShake.update(delta);
        }

        float camX;
        float camY;

        Rectangle bossRoom = mapHelper.getBossRoomRectangle();

        if(mapHelper.isBossDoorClosed() && bossRoom != null) {
            camX = bossRoom.x + bossRoom.width / 2f;
            camY = bossRoom.y + bossRoom.height / 2f;
        }
        else {
            camX = playerModel.getCharPos().x + PlayerModel.getCharWidth() / 2;
            camY = playerModel.getCharPos().y + PlayerModel.getCharHeight() / 2;
        }

        camX = Math.max(VIEWPORT_WIDTH / 2, Math.min(camX, mapWidthPx - VIEWPORT_WIDTH / 2));
        camY = Math.max(VIEWPORT_HEIGHT / 2, Math.min(camY, mapHeightPx - VIEWPORT_HEIGHT / 2));

        camera.position.set(camX + ScreenShake.getOffsetX(), camY + ScreenShake.getOffsetY(), 0f);
        camera.update();

        spriteBatch.setProjectionMatrix(camera.combined);

        float animationDelta = (isPaused || (isInventoryOpen && !isPeeking)) ? 0 : delta;

        ScreenUtils.clear(0.04f, 0.05f, 0.12f, 1f);

        renderer.setView(camera);
        renderer.render(backgroundLayers);

        spriteBatch.begin();

        backgroundParticle.setPosition(camera.position.x, camera.position.y);
        backgroundParticle.update(animationDelta);
        backgroundParticle.draw(spriteBatch);

        spriteBatch.end();

        renderer.render(closeBackgroundLayers);

        spriteBatch.begin();

        for (int i = 0; i < playController.getBreakableWalls().size(); i++) {
            int id = playController.getBreakableWalls().get(i).getId();
            Rectangle rectangle = playController.getBreakableWallsRectangles().get(i);
            if (!isPaused) {
                wallOffsetAmounts[i] = Math.max(0, wallOffsetAmounts[i] - 120 * delta);
            }
            float currentOffset = wallOffsetAmounts[i] * wallOffsetDirs[i];
            if (!save.getBrokenWalls(id)) {
                spriteBatch.draw(breakableWallTexture, rectangle.x - 20 + currentOffset, rectangle.y,
                    rectangle.width + 50, rectangle.height);
            } else {
                spriteBatch.draw(ruinedWallTexture, rectangle.x - 10, rectangle.y,
                    rectangle.width + 20, 60);
            }
        }

        drawAnimations(animationDelta);

        drawMosquito(animationDelta);

        drawHusk(animationDelta);

        drawTiktik(animationDelta);

        drawCrystalGuardian(animationDelta);

        drawFalseKnight();

        drawFireballs();

        drawScreams();

        drawCrystalLasers();

        if (zoteModel != null) {
            zoteView.draw(spriteBatch, zoteModel);
        }

        spriteBatch.end();

        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(Color.WHITE);
        for (ItemPickupModel pickup : playController.getItemPickups()) {
            if (!save.isCharmUnlocked(pickup.getCharm().ordinal())) {
                shapeRenderer.circle(pickup.getPosition().x, pickup.getPosition().y, ItemPickupModel.getRadius(), 32);
            }
        }
        shapeRenderer.end();

        renderer.render(mainLayers);

        for (int i = 0; i < playController.getBreakableWalls().size(); i++) {
            int wallId = secretRoomLayersWallId[i];
            int layerId = secretRoomLayers[i];

            if (save.getBrokenWalls(wallId) && !isPaused) {
                secretRoomOpacity[i] = Math.max(0, secretRoomOpacity[i] - 5.5f * delta);
            }

            if (secretRoomOpacity[i] > 0) {
                MapLayer secretLayer = tiledMap.getLayers().get(layerId);
                if (secretLayer != null) {
                    secretLayer.setOpacity(secretRoomOpacity[i]);
                    renderer.render(new int[]{layerId});
                }
            }
        }

        spriteBatch.begin();

        for (int i = activeEffects.size - 1; i >= 0; i--) {
            ParticleEffect effect = activeEffects.get(i);
            effect.update(animationDelta);
            effect.draw(spriteBatch);

            if (effect.isComplete()) {
                effect.dispose();
                activeEffects.removeIndex(i);
            }
        }

        spriteBatch.end();

        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);

//        shapeRenderer.setColor(Color.GREEN);
//        shapeRenderer.rect(playerModel.getCharPos().x, playerModel.getCharPos().y,
//            PlayerModel.getCharWidth(), PlayerModel.getCharHeight());
//
//        if (playerModel.isAttacking()) {
//            shapeRenderer.setColor(Color.RED);
//            shapeRenderer.rect(playerModel.getActiveWeaponHitbox().x, playerModel.getActiveWeaponHitbox().y,
//                playerModel.getActiveWeaponHitbox().width, playerModel.getActiveWeaponHitbox().height);
//        }

//        for (MosquitoModel mosquito : playController.getMosquitoes()) {
//            if (mosquito.getCurrentState() == MosquitoModel.State.DEATH_AIR ||
//                mosquito.getCurrentState() == MosquitoModel.State.DEATH_LAND) {
//                shapeRenderer.setColor(Color.ORANGE);
//            } else if (mosquito.getCurrentState() == MosquitoModel.State.ATTACK) {
//                shapeRenderer.setColor(Color.RED);
//            } else {
//                shapeRenderer.setColor(Color.YELLOW);
//            }
//
//            float paddingX = mosquito.getBounds().width * 0.35f;
//            float paddingY = mosquito.getBounds().height * 0.35f;
//
//            shapeRenderer.rect(
//                mosquito.getBounds().x + paddingX,
//                mosquito.getBounds().y + paddingY,
//                mosquito.getBounds().width - (paddingX * 2),
//                mosquito.getBounds().height - (paddingY * 2)
//            );
//        }
//
//        shapeRenderer.setColor(Color.YELLOW);
//        for(Rectangle rectangle : playController.getBreakableWallsRectangles()) {
//            shapeRenderer.rect(rectangle.x, rectangle.y, rectangle.width, rectangle.height);
//        }
//
//
//        for (HuskModel husk : playController.getHusks()) {
//            Rectangle hitbox = husk.getHitbox();
//            shapeRenderer.rect(hitbox.x, hitbox.y, hitbox.width, hitbox.height);
//        }
//
//        for (TiktikModel tiktik : playController.getTiktiks()) {
//            Rectangle hitbox = tiktik.getHitbox();
//            shapeRenderer.rect(hitbox.x, hitbox.y, hitbox.width, hitbox.height);
//        }
//
//        for (CrystalGuardianModel guardian : playController.getCrystalGuardians()) {
//            Rectangle hitbox = guardian.getHitbox();
//            shapeRenderer.rect(hitbox.x, hitbox.y, hitbox.width, hitbox.height);
//        }
//
//        if(mapHelper.getZoteSpawnPoint() != null) {
//            Rectangle hitbox = zoteModel.getHitbox();
//            shapeRenderer.rect(hitbox.x, hitbox.y, hitbox.width, hitbox.height);
//
//            shapeRenderer.setColor(Color.GREEN);
//            Rectangle bound = zoteModel.getBounds();
//            shapeRenderer.rect(bound.x, bound.y, bound.width, bound.height);
//
//            shapeRenderer.point(zoteModel.getPosition().x, zoteModel.getPosition().y, 0);
//        }

//        if(mapHelper.getFalseKnight() != null) {
//            Rectangle bossHitbox = mapHelper.getFalseKnight().getHitbox();
//            shapeRenderer.rect(bossHitbox.x, bossHitbox.y, bossHitbox.width, bossHitbox.height);
//
//            shapeRenderer.setColor(Color.WHITE);
//
//            Rectangle slamHitbox = mapHelper.getFalseKnight().getMaceSlamHitbox();
//            shapeRenderer.rect(slamHitbox.x, slamHitbox.y, slamHitbox.width, slamHitbox.height);
//        }

        shapeRenderer.end();

        spriteBatch.setProjectionMatrix(uiCamera.combined);
        shapeRenderer.setProjectionMatrix(uiCamera.combined);

        hud.render(spriteBatch, shapeRenderer, playerModel, isPaused ? 0 : delta);

        if (zoteDialogue != null) {
            zoteDialogue.draw(spriteBatch, shapeRenderer);
        }

        pauseOverlay.updateAndDraw(delta);
        charmInventoryOverlay.updateAndDraw(delta);
        bossDefeatOverlay.updateAndDraw(delta);

        itemPickupOverlay.updateAndDraw(spriteBatch, shapeRenderer);

        AchievementNotificationOverlay.getInstance().update(Gdx.graphics.getDeltaTime());
        AchievementNotificationOverlay.getInstance().render();
    }

    public void spawnDustParticle(float x, float y, boolean isDestroyed, int attackDirection, int wallId) {
        ParticleEffect dust = new ParticleEffect();
        dust.load(Gdx.files.internal("particles/dust.p"), Gdx.files.internal("particles"));
        dust.setPosition(x, y);

        if(isDestroyed) {
            dust.scaleEffect(3.5f);
        }

        dust.start();
        activeEffects.add(dust);

        if (!isDestroyed && wallId < wallOffsetAmounts.length) {
            wallOffsetAmounts[wallId] = 18f;
            if (attackDirection == 2) {
                wallOffsetDirs[wallId] = (playerModel.getFacingDirection() > 0) ? 1f : -1f;
            } else {
                wallOffsetDirs[wallId] = 0f;
            }
        }
    }

    private void drawFalseKnight() {
        if (mapHelper.getFalseKnight() != null) {
            falseKnightView.draw(spriteBatch, mapHelper.getFalseKnight());
            falseKnightView.drawWave(spriteBatch, mapHelper.getFalseKnight());
        }
    }

    private void drawHusk(float delta) {
        for(HuskModel husk : mapHelper.getHusks())
            huskView.draw(spriteBatch, husk);
    }

    private void drawTiktik(float delta) {
        for(TiktikModel tiktik : mapHelper.getTiktiks())
            tiktikView.draw(spriteBatch, tiktik);
    }

    private void drawCrystalGuardian(float delta) {
        for(CrystalGuardianModel guardian : mapHelper.getCrystalGuardians())
            crystalGuardianView.draw(spriteBatch, guardian);
    }

    private void drawCrystalLasers() {
        for(CrystalLaserModel laser : mapHelper.getActiveCrystalLasers())
            crystalLaserView.draw(spriteBatch, laser);
    }

    private void drawMosquito(float delta) {
        for (MosquitoModel mosquito : playController.getMosquitoes()) {
            TextureRegion currentFrame;

            switch (mosquito.getCurrentState()) {
                case TURN:
                    currentFrame = mosquitoTurnAnimation.getKeyFrame(mosquito.getStateTime(), false);
                    break;
                case ANTICIPATE:
                    currentFrame = mosquitoAnticipateAnimation.getKeyFrame(mosquito.getStateTime(), false);
                    break;
                case ATTACK:
                    currentFrame = mosquitoAttackAnimation.getKeyFrame(mosquito.getStateTime(), true);
                    break;
                case DEATH_AIR:
                    currentFrame = mosquitoDeathAirAnimation.getKeyFrame(mosquito.getStateTime(), false);
                    break;
                case DEATH_LAND:
                    currentFrame = mosquitoDeathLandAnimation.getKeyFrame(mosquito.getStateTime(), false);
                    break;
                default:
                    currentFrame = mosquitoIdleAnimation.getKeyFrame(mosquito.getStateTime(), true);
                    break;
            }

            float width = mosquito.getBounds().width;
            float height = mosquito.getBounds().height;

            float originX = width / 2;
            float originY = height / 2;

            float scaleX = (mosquito.getFacingDirection() > 0) ? -1f : 1f;
            float renderRotation = 0f;

            if (mosquito.getCurrentState() == MosquitoModel.State.ATTACK) {
                renderRotation = mosquito.getRotation();
            }

            spriteBatch.draw(currentFrame, mosquito.getPosition().x, mosquito.getPosition().y,
                originX, originY, width, height, scaleX, 1, renderRotation);
        }
    }

    private void drawAnimations(float delta) {
        TextureRegion frame;
        TextureRegion effectFrame = null;
        TextureRegion dashEffectFrame = null;

        if(playerModel.isDead()) {
            stateTime += delta;
            frame = deathAnimation.getKeyFrame(stateTime, false);
        }
        else if(playerModel.isRespawning()) {
            stateTime += delta;
            frame = hazardDamageAnimation.getKeyFrame(stateTime, false);
        }
        else if(playerModel.isFlying()) {
            frame = idleAnimation.getKeyFrame(0, true);
        }
        else if (playerModel.isDashing()) {
            stateTime += delta;

            if(save.isCharmEquipped(Charm.SHARP_SHADOW.ordinal())) {
                frame = shadowDashAnimation.getKeyFrame(stateTime, true);
                dashEffectFrame = null;
            }
            else {
                frame = dashAnimation.getKeyFrame(stateTime, true);
                dashEffectFrame = dashEffectAnimation.getKeyFrame(stateTime, false);
            }
        }
        else if (playerModel.isFocusGetPlayed()) {
            stateTime += delta;
            if(focusStartAnimation.isAnimationFinished(stateTime)) {
                playerModel.setFocusGetPlayed(false);
                playerModel.setHealing(false);
                playerModel.setFocusIntroPlayed(false);
                stateTime = 0;
                frame = idleAnimation.getKeyFrame(stateTime, true);
            }
            else {
                frame = focusGetAnimation.getKeyFrame(stateTime, false);
            }
        }
        else if (playerModel.isFocusEndPlayed()) {
            stateTime += delta;
            if(focusEndAnimation.isAnimationFinished(stateTime)) {
                playerModel.setFocusEndPlayed(false);
                playerModel.setHealing(false);
                stateTime = 0;
                frame = idleAnimation.getKeyFrame(stateTime, true);
            }
            else {
                frame = focusEndAnimation.getKeyFrame(stateTime, false);
            }
        }
        else if (playerModel.isHealing()) {
            stateTime += delta;
            if(!playerModel.isFallIntroPlayed()) {
                if(focusStartAnimation.isAnimationFinished(stateTime)) {
                    playerModel.setFocusIntroPlayed(true);
                    stateTime = 0;
                    frame = focusLoopAnimation.getKeyFrame(stateTime, true);
                }
                else {
                    frame = focusStartAnimation.getKeyFrame(stateTime, false);
                }
            }
            else {
                frame = focusLoopAnimation.getKeyFrame(stateTime, true);
            }
        }
        else if (playerModel.isCastingSpell()) {
            stateTime += delta;
            boolean shadow = playerModel.isCastingShadowSpell();

            if(playerModel.getSpellType() == 1) {
                Animation<TextureRegion> anim = shadow ? castShadowScreamAnimation : castScreamAnimation;
                frame = anim.getKeyFrame(stateTime, false);
                if (anim.isAnimationFinished(stateTime)) {
                    playerModel.setCastingSpell(false);
                    stateTime = 0;
                }
            }
            else {
                Animation<TextureRegion> anim = shadow ? castShadowFireballAnimation : castFireballAnimation;
                frame = anim.getKeyFrame(stateTime, false);
                if (anim.isAnimationFinished(stateTime)) {
                    playerModel.setCastingSpell(false);
                    stateTime = 0;
                }
            }
        }
        else if (playerModel.isAttacking()) {
            stateTime += delta;

            if(playerModel.getAttackType() == 0) {
                frame = upSlashAnimation.getKeyFrame(stateTime, false);
                effectFrame = upSlashEffectAnimation.getKeyFrame(stateTime, false);
            }
            else if(playerModel.getAttackType() == 1) {
                frame = downSlashAnimation.getKeyFrame(stateTime, false);
                effectFrame = downSlashEffectAnimation.getKeyFrame(stateTime, false);
            }
            else {
                frame = slashAnimation.getKeyFrame(stateTime, true);
                effectFrame = slashEffectAnimation.getKeyFrame(stateTime, false);
            }

            if(effectFrame != null) {
                if (playerModel.getFacingDirection() > 0 && !effectFrame.isFlipX()) {
                    effectFrame.flip(true, false);
                }
                else if (playerModel.getFacingDirection() < 0 && effectFrame.isFlipX()) {
                    effectFrame.flip(true, false);
                }
            }
        }
        else if (playerModel.isOnGround() && playerModel.getVelocity().x != 0) {
            stateTime += delta;
            if(!playerModel.isRunIntroPlayed()) {
                if(runIntroAnimation.isAnimationFinished(stateTime)) {
                    playerModel.setRunIntroPlayed(true);
                    stateTime = 0;
                    frame = runLoopAnimation.getKeyFrame(stateTime, true);
                }
                else {
                    frame = runIntroAnimation.getKeyFrame(stateTime, false);
                }
            }
            else {
                frame = runLoopAnimation.getKeyFrame(stateTime, true);
            }
        }
        else if (!playerModel.isOnGround()) {
            stateTime += delta;
            playerModel.setRunIntroPlayed(false);

            if(playerModel.isWallSliding()) {
                frame = wallSlideAnimation.getKeyFrame(stateTime, true);
                playerModel.setDoubleJumping(false);
                playerModel.setWallJumping(false);
                playerModel.setFallIntroPlayed(false);
            }
            else if(playerModel.isWallJumping()) {
                frame = wallJumpAnimation.getKeyFrame(stateTime, false);
                if(playerModel.getVelocity().y < 0) {
                    playerModel.setWallJumping(false);
                    playerModel.setFallIntroPlayed(false);
                }
            }
            else if(playerModel.isDoubleJumping()) {
                frame = doubleJumpAnimation.getKeyFrame(stateTime, false);
                if(playerModel.getVelocity().y < 0) {
                    playerModel.setDoubleJumping(false);
                    playerModel.setFallIntroPlayed(false);
                }
            }
            else if(playerModel.getVelocity().y > 0) {
                frame = jumpAnimation.getKeyFrame(stateTime, true);
                playerModel.setFallIntroPlayed(false);
            }
            else {
                if(!playerModel.isFallIntroPlayed()) {
                    if(fallIntroAnimation.isAnimationFinished(stateTime)) {
                        playerModel.setFallIntroPlayed(true);
                        stateTime = 0;
                        frame = fallLoopAnimation.getKeyFrame(stateTime, true);
                    }
                    else {
                        frame = fallIntroAnimation.getKeyFrame(stateTime, false);
                    }
                }
                else {
                    frame = fallLoopAnimation.getKeyFrame(stateTime, true);
                }
            }
        }
        else {
            stateTime += delta;
            frame = idleAnimation.getKeyFrame(stateTime, true);
            playerModel.setRunIntroPlayed(false);
        }

        if (playerModel.getFacingDirection() > 0 && !frame.isFlipX()) {
            frame.flip(true, false);
        }
        else if (playerModel.getFacingDirection() < 0 && frame.isFlipX()) {
            frame.flip(true, false);
        }

        float visualWidth = SPRITE_WIDTH * SCALE;
        float visualHeight = SPRITE_HEIGHT * SCALE;
        float renderX = playerModel.getCharPos().x - (visualWidth - PlayerModel.getCharWidth()) / 2;

        float hitboxOffset = 14f;
        float renderY = playerModel.getCharPos().y - hitboxOffset;

        boolean flashing = false;
        if(playerModel.getInvulnerabilityTimer() > 0 && !playerModel.isRespawning()) {
            if((int) (playerModel.getInvulnerabilityTimer() / 0.1f) % 2 == 0) {
                flashing = true;
            }
        }

        if (!flashing) {
            spriteBatch.draw(frame, renderX, renderY, visualWidth, visualHeight);
        }

        if(playerModel.isDashing() && dashEffectFrame != null) {
            if(playerModel.getDashEffectFacing() < 0 && !dashEffectFrame.isFlipX()) {
                dashEffectFrame.flip(true, false);
            }
            else if(playerModel.getDashEffectFacing() > 0 && dashEffectFrame.isFlipX()) {
                dashEffectFrame.flip(true, false);
            }

            float effectRenderX = playerModel.getDashEffectSpawnPos().x - (visualWidth - PlayerModel.getCharWidth()) / 2
                - 100 * playerModel.getFacingDirection();
            float effectRenderY = playerModel.getDashEffectSpawnPos().y - hitboxOffset - 40;

            spriteBatch.draw(dashEffectFrame, effectRenderX, effectRenderY, visualWidth, visualHeight);
        }

        if(playerModel.isAttacking() && effectFrame != null) {
            float fxX = renderX;
            float fxY = renderY;
            float effectWidth = visualWidth;
            float effectHeight = visualHeight;
            if (playerModel.getAttackType() == 0) {
                fxX = playerModel.getCharPos().x - 60;
                fxY = playerModel.getCharPos().y;
                effectWidth = 150;
                effectHeight = 300;
            }
            else if (playerModel.getAttackType() == 1) {
                fxX = playerModel.getCharPos().x - 60;
                fxY = playerModel.getCharPos().y - 150;
                effectWidth = 150;
                effectHeight = 300;
            }
            else {
                fxX = playerModel.getCharPos().x - 380;
                fxY = playerModel.getCharPos().y - 50;
                effectWidth = 800;
                effectHeight = 300;
            }

            spriteBatch.draw(effectFrame, fxX, fxY, effectWidth, effectHeight);
        }
    }

    private void drawFireballs() {
        for (FireballModel fireball : playController.getActiveFireballs()) {
            Animation<TextureRegion> anim = fireball.isShadow() ? shadowBallAnimation : fireballAnimation;
            TextureRegion currentFrame = anim.getKeyFrame(fireball.getStateTime(), true);

            if (fireball.getFacingDirection() > 0 && currentFrame.isFlipX()) {
                currentFrame.flip(true, false);
            }
            else if (fireball.getFacingDirection() < 0 && !currentFrame.isFlipX()) {
                currentFrame.flip(true, false);
            }

            float visualWidth = fireball.getBounds().width * 1.3f;
            float visualHeight = fireball.getBounds().height * 1.3f;
            float renderX = fireball.getBounds().x - (visualWidth - fireball.getBounds().width) / 2f;
            float renderY = fireball.getBounds().y - (visualHeight - fireball.getBounds().height) / 2f;

            spriteBatch.draw(currentFrame, renderX, renderY, visualWidth, visualHeight);
        }
    }

    private void drawScreams() {
        for (ScreamModel scream : playController.getActiveScreams()) {
            Animation<TextureRegion> anim = scream.isShadow() ? shadowScreamAnimation : screamAnimation;
            TextureRegion frame = anim.getKeyFrame(scream.getStateTime(), false);
            if (frame != null) {
                spriteBatch.draw(frame, scream.getBounds().x, scream.getBounds().y,
                    scream.getBounds().width, scream.getBounds().height);
            }
        }
    }

    private void handleCheats() {
        if (Gdx.input.isKeyJustPressed(com.badlogic.gdx.Input.Keys.F1)) {
            UiManager.setScreen(new PlayScreen(save, saveSlotId, Room.CITY_ROOM1, "ENTRANCE0",
                playerModel));
            return;
        }

        if (Gdx.input.isKeyJustPressed(com.badlogic.gdx.Input.Keys.F2)) {
            playerModel.setFlying(!playerModel.isFlying());
        }

        if (Gdx.input.isKeyJustPressed(com.badlogic.gdx.Input.Keys.F3)) {
            playerModel.setEmergencyHeal(!playerModel.isEmergencyHeal());
        }

        if (Gdx.input.isKeyJustPressed(com.badlogic.gdx.Input.Keys.F4)) {
            playerModel.setSoul(PlayerModel.getMaxSoul());
        }

        if (Gdx.input.isKeyJustPressed(com.badlogic.gdx.Input.Keys.F5)) {
            playerModel.setGodMode(!playerModel.isGodMode());
        }

        if (Gdx.input.isKeyJustPressed(com.badlogic.gdx.Input.Keys.F6)) {
            for (EnemyModel enemy : playController.getAllEnemies()) {
                if (!enemy.isDead()) {
                    enemy.onDashHit(9999, save);
                }
            }
        }
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, false);
        uiViewport.update(width, height, false);
        pauseOverlay.resize(width, height);
        charmInventoryOverlay.resize(width, height);
        bossDefeatOverlay.resize(width, height);
        itemPickupOverlay.resize(width, height);
        AchievementNotificationOverlay.getInstance().resize(width, height);
    }

    @Override
    public void pause() {

    }

    @Override
    public void resume() {

    }

    @Override
    public void hide() {
    }

    @Override
    public void dispose() {
        tiledMap.dispose();
        renderer.dispose();
        shapeRenderer.dispose();
        spriteBatch.dispose();

        for(Music music : Music.values()) {
            if(music.getPlayer().isSfx())
                music.getPlayer().dispose();
        }

        for (ParticleEffect effect : activeEffects) {
            effect.dispose();
        }

        if (pauseOverlay != null) {
            pauseOverlay.dispose();
        }

        if (charmInventoryOverlay != null) {
            charmInventoryOverlay.dispose();
        }

        if (knightAtlas != null) {
            knightAtlas.dispose();
        }

        if (crystalGuardianView != null) {
            crystalGuardianView.dispose();
        }

        if (crystalLaserView != null) {
            crystalLaserView.dispose();
        }

        if (itemPickupOverlay != null) {
            itemPickupOverlay.dispose();
        }

        if (zoteDialogue != null) {
            zoteDialogue.dispose();
        }

        if (falseKnightView != null) {
            falseKnightView.dispose();
        }

        if (bossDefeatOverlay != null) {
            bossDefeatOverlay.dispose();
        }

        backgroundParticle.dispose();

        AchievementNotificationOverlay.getInstance().dispose();
    }

    public void resetStateTime() {
        this.stateTime = 0f;
    }

    public ZoteModel getZoteModel() {
        return zoteModel;
    }
}
