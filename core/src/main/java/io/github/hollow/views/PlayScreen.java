package io.github.hollow.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.*;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import io.github.hollow.Controllers.GameInputProcessor;
import io.github.hollow.Controllers.PlayController;
import io.github.hollow.Controllers.PlayerPhysicsController;
import io.github.hollow.models.AppModel;
import io.github.hollow.models.PlayerModel;
import io.github.hollow.models.Save;
import io.github.hollow.models.enums.Music;
import io.github.hollow.models.enums.Room;
import io.github.hollow.ui.UiManager;

import java.util.ArrayList;
import java.util.Arrays;

public class PlayScreen implements Screen {
    private final Save save;
    private final int saveSlotId;

    private final Room room;
    private final String spawnPointName;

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

    private float stateTime = 0f;
    private float[] secretRoomOpacity;
    private float[] wallOffsetDirs;
    private float[] wallOffsetAmounts;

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

    private boolean runIntroPlayed = false;
    private boolean fallIntroPlayed = false;
    private boolean focusIntroPlayed = false;
    private boolean focusGetPlayed = false;
    private boolean focusEndPlayed = false;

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

        spriteBatch = new SpriteBatch();
        shapeRenderer = new ShapeRenderer();

        breakableWallTexture = new Texture(Gdx.files.internal("pictures/breakableWalls/breakableWall00.png"));
        ruinedWallTexture = new Texture(Gdx.files.internal("pictures/breakableWalls/ruinedWall00.png"));

        tiledMap = new TmxMapLoader().load(room.getTiledMapPath());
        renderer = new OrthogonalTiledMapRenderer(tiledMap, 1f);
        int tileWidth = tiledMap.getProperties().get("tilewidth", Integer.class);
        int tileHeight = tiledMap.getProperties().get("tileheight", Integer.class);
        int mapCols = tiledMap.getProperties().get("width", Integer.class);
        int mapRows = tiledMap.getProperties().get("height", Integer.class);
        mapWidthPx = mapCols * tileWidth;
        mapHeightPx = mapRows * tileHeight;

        playController = new PlayController(tiledMap, spawnPointName, saveSlotId);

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

        if(playerModel == null) {
            playerModel = new PlayerModel(playController.getSpawnPoint());
        }
        else {
            playerModel = new PlayerModel(playController.getSpawnPoint(), playerModel);
        }
        physicsController = new PlayerPhysicsController(playerModel, save, saveSlotId);

        camera = new OrthographicCamera();
        viewport = new FitViewport(VIEWPORT_WIDTH, VIEWPORT_HEIGHT, camera);
        viewport.apply();

        uiCamera = new OrthographicCamera();
        uiViewport = new FitViewport(VIEWPORT_WIDTH, VIEWPORT_HEIGHT, uiCamera);
        uiViewport.apply();

        uiCamera.position.set(VIEWPORT_WIDTH / 2, VIEWPORT_HEIGHT / 2, 0);
        uiCamera.update();

        pauseOverlay = new PauseOverlay(uiViewport, new PauseOverlay.PauseMenuListener() {
            @Override
            public void onResume() {
                isPaused = false;
                pauseOverlay.setVisible(false);
                Gdx.input.setInputProcessor(inputProcessor);
            }

            @Override
            public void onQuit() {
                UiManager.setScreen(new MainMenuScreen());
            }
        });

        inputProcessor = new GameInputProcessor();
        Gdx.input.setInputProcessor(inputProcessor);

        activeEffects = new Array<>();
    }

    private void initAnimations() {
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
        deathAnimation = initAnimation("animations/death/Death_%03d.png", 0, 17, 0.08f);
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
        if (Gdx.input.isKeyJustPressed(com.badlogic.gdx.Input.Keys.ESCAPE)) {
            isPaused = !isPaused;
            pauseOverlay.setVisible(isPaused);
            if (!isPaused) {
                Gdx.input.setInputProcessor(inputProcessor);
            }
        }

        if(!isPaused) {
            playController.checkForEntrance(playerModel.getBounds(), save, playerModel);

            if (playerModel.isOnGround() && playController.isPosSafe(playerModel.getCharPos())) {
                playerModel.setLastSafePoint(playerModel.getCharPos());
            }
            physicsController.checkHazardCollisions(playController.getPogoSpikes());

            if (!playerModel.isDead()) {
                handleInput(delta);
            }

            physicsController.update(delta, playController.getSolidRectangles(save), mapWidthPx);
        }

        float camX = playerModel.getCharPos().x + PlayerModel.getCharWidth() / 2;
        float camY = playerModel.getCharPos().y + PlayerModel.getCharHeight() / 2;

        camX = Math.max(VIEWPORT_WIDTH / 2, Math.min(camX, mapWidthPx - VIEWPORT_WIDTH / 2));
        camY = Math.max(VIEWPORT_HEIGHT / 2, Math.min(camY, mapHeightPx - VIEWPORT_HEIGHT / 2));

        camera.position.set(camX, camY, 0f);
        camera.update();

        ScreenUtils.clear(0.04f, 0.05f, 0.12f, 1f);

        renderer.setView(camera);
        renderer.render(backgroundLayers);
        renderer.render(closeBackgroundLayers);

        spriteBatch.setProjectionMatrix(camera.combined);
        spriteBatch.begin();

        for(int i = 0; i < playController.getBreakableWalls().size(); i++) {
            int id = playController.getBreakableWalls().get(i).getId();
            Rectangle rectangle = playController.getBreakableWallsRectangles().get(i);

            if(!isPaused) {
                wallOffsetAmounts[i] = Math.max(0, wallOffsetAmounts[i] - 120 * delta);
            }
            float currentOffset = wallOffsetAmounts[i] * wallOffsetDirs[i];

            if(!save.getBrokenWalls(id)) {
                spriteBatch.draw(breakableWallTexture, rectangle.x - 20 + currentOffset, rectangle.y,
                    rectangle.width + 50, rectangle.height);
            }
            else {
                spriteBatch.draw(ruinedWallTexture, rectangle.x - 10, rectangle.y,
                    rectangle.width + 20, 60);
            }
        }

        drawAnimations(delta);

        spriteBatch.end();

        renderer.render(mainLayers);

        for(int i = 0; i < playController.getBreakableWalls().size(); i++) {
            int wallId = secretRoomLayersWallId[i];
            int layerId = secretRoomLayers[i];

            if(save.getBrokenWalls(wallId) && !isPaused) {
                secretRoomOpacity[i] = Math.max(0, secretRoomOpacity[i] - 5.5f * delta);
            }

            if(secretRoomOpacity[i] > 0) {
                MapLayer secretLayer = tiledMap.getLayers().get(layerId);
                if(secretLayer != null) {
                    secretLayer.setOpacity(secretRoomOpacity[i]);
                    renderer.render(new int[] {layerId});
                }
            }
        }

        spriteBatch.begin();

        for(int i = activeEffects.size - 1; i >= 0; i--) {
            ParticleEffect effect = activeEffects.get(i);
            effect.update(delta);
            effect.draw(spriteBatch);

            if(effect.isComplete()) {
                effect.dispose();
                activeEffects.removeIndex(i);
            }
        }

        spriteBatch.end();

//        shapeRenderer.setProjectionMatrix(camera.combined);
//        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
//
//        shapeRenderer.setColor(Color.GREEN);
//        shapeRenderer.rect(playerModel.getCharPos().x, playerModel.getCharPos().y,
//            PlayerModel.getCharWidth(), PlayerModel.getCharHeight());
//
//        if (playerModel.isAttacking()) {
//            shapeRenderer.setColor(Color.RED);
//            shapeRenderer.rect(playerModel.getActiveWeaponHitbox().x, playerModel.getActiveWeaponHitbox().y,
//                playerModel.getActiveWeaponHitbox().width, playerModel.getActiveWeaponHitbox().height);
//        }
//
//        shapeRenderer.setColor(Color.YELLOW);
//        for(Rectangle rectangle : playController.getBreakableWallsRectangles()) {
//            shapeRenderer.rect(rectangle.x, rectangle.y, rectangle.width, rectangle.height);
//        }
//
//        shapeRenderer.end();

        spriteBatch.setProjectionMatrix(uiCamera.combined);
        shapeRenderer.setProjectionMatrix(uiCamera.combined);

        hud.render(spriteBatch, shapeRenderer, playerModel, isPaused ? 0 : delta);

        pauseOverlay.updateAndDraw(delta);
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
        else if (playerModel.isDashing()) {
            stateTime += delta;
            frame = dashAnimation.getKeyFrame(stateTime, true);
            dashEffectFrame = dashEffectAnimation.getKeyFrame(stateTime, false);
        }
        else if (focusGetPlayed) {
            stateTime += delta;
            if(focusStartAnimation.isAnimationFinished(stateTime)) {
                focusGetPlayed = false;
                playerModel.setHealing(false);
                focusIntroPlayed = false;
                stateTime = 0;
                frame = idleAnimation.getKeyFrame(stateTime, true);
            }
            else {
                frame = focusGetAnimation.getKeyFrame(stateTime, false);
            }
        }
        else if (focusEndPlayed) {
            stateTime += delta;
            if(focusEndAnimation.isAnimationFinished(stateTime)) {
                focusEndPlayed = false;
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
            if(!focusIntroPlayed) {
                if(focusStartAnimation.isAnimationFinished(stateTime)) {
                    focusIntroPlayed = true;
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
            if(!runIntroPlayed) {
                if(runIntroAnimation.isAnimationFinished(stateTime)) {
                    runIntroPlayed = true;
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
            runIntroPlayed = false;

            if(playerModel.isWallSliding()) {
                frame = wallSlideAnimation.getKeyFrame(stateTime, true);
                playerModel.setDoubleJumping(false);
                playerModel.setWallJumping(false);
                fallIntroPlayed = false;
            }
            else if(playerModel.isWallJumping()) {
                frame = wallJumpAnimation.getKeyFrame(stateTime, false);
                if(playerModel.getVelocity().y < 0) {
                    playerModel.setWallJumping(false);
                    fallIntroPlayed = false;
                }
            }
            else if(playerModel.isDoubleJumping()) {
                frame = doubleJumpAnimation.getKeyFrame(stateTime, false);
                if(playerModel.getVelocity().y < 0) {
                    playerModel.setDoubleJumping(false);
                    fallIntroPlayed = false;
                }
            }
            else if(playerModel.getVelocity().y > 0) {
                frame = jumpAnimation.getKeyFrame(stateTime, true);
                fallIntroPlayed = false;
            }
            else {
                if(!fallIntroPlayed) {
                    if(fallIntroAnimation.isAnimationFinished(stateTime)) {
                        fallIntroPlayed = true;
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
            runIntroPlayed = false;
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

    private void handleInput(float delta) {
        if(playerModel.isDashing())
            return;

        if(inputProcessor.isFocusHeldDown() && playerModel.isOnGround() && playerModel.getKnockbackTimer() <= 0) {
            if(playerModel.getHealth() < PlayerModel.getMaxHealth() &&
                playerModel.getSoul() >= PlayerModel.getSoulPerCast()) {

                if(!playerModel.isHealing()) {
                    stateTime = 0;
                    focusIntroPlayed = false;
                }

                playerModel.setHealing(true);
                playerModel.setVelocityX(0);

                playerModel.setHealingTimer(playerModel.getHealingTimer() + delta);
                if(playerModel.getHealingTimer() >= PlayerModel.getHealDuration()) {
                    playerModel.setHealth(playerModel.getHealth() + 1);
                    playerModel.setSoul(playerModel.getSoul() - PlayerModel.getSoulPerCast());
                    playerModel.setHealingTimer(0);

                    focusGetPlayed = true;
                    stateTime = 0;
                }
            }
            else {
                if(playerModel.isHealing()) {
                    focusEndPlayed = true;
                    stateTime = 0;
                }
                physicsController.interruptHealing();
                focusIntroPlayed = false;
            }
        }
        else {
            if(!focusGetPlayed) {
                if(playerModel.isHealing()) {
                    focusEndPlayed = true;
                    stateTime = 0;
                }
                physicsController.interruptHealing();
                focusIntroPlayed = false;
            }
        }

        if(playerModel.isHealing() || focusGetPlayed || focusEndPlayed)
            return;

        boolean wasWallSliding = playerModel.isWallSliding();

        playerModel.setWallSliding(!playerModel.isOnGround() && playerModel.getVelocity().y < 0 &&
            ((playerModel.isTouchingLeftWall() && inputProcessor.isMoveLeft()) ||
                (playerModel.isTouchingRightWall() && inputProcessor.isMoveRight())));

        if(playerModel.isWallSliding()) {
            if(playerModel.isTouchingLeftWall())
                playerModel.setFacingDirection(-1);
            else if(playerModel.isTouchingRightWall())
                playerModel.setFacingDirection(1);

            if(!wasWallSliding) {
                Music.HERO_MANTIS_CLAW.getPlayer().run();
            }

            Music.HERO_WALL_SLIDE.getPlayer().run();
        }
        else {
            Music.HERO_WALL_SLIDE.getPlayer().stop();
        }

        if(playerModel.getKnockbackTimer() <= 0) {
            playerModel.getVelocity().x = 0;
            if(inputProcessor.isMoveLeft()) {
                playerModel.setVelocityX(playerModel.getVelocity().x - PlayerModel.getMoveSpeed());
                playerModel.setFacingDirection(-1);
            }
            if(inputProcessor.isMoveRight()) {
                playerModel.setVelocityX(playerModel.getVelocity().x + PlayerModel.getMoveSpeed());
                playerModel.setFacingDirection(1);
            }

            if (playerModel.isOnGround() && playerModel.getVelocity().x != 0) {
                Music.HERO_WALK_STONE.getPlayer().run();
            } else {
                Music.HERO_WALK_STONE.getPlayer().stop();
            }
        }
        else {
            Music.HERO_WALK_STONE.getPlayer().stop();
        }

        if(inputProcessor.isJump()) {
            if(playerModel.isOnGround()) {
                playerModel.setVelocityY(PlayerModel.getJumpVelocity());
                playerModel.setOnGround(false);
                playerModel.setCanDoubleJump(true);
                stateTime = 0;
                fallIntroPlayed = false;
                playerModel.setDoubleJumping(false);

                Music.HERO_JUMP.getPlayer().run();
            }
            else if(playerModel.isTouchingLeftWall() || playerModel.isTouchingRightWall()) {
                playerModel.setVelocityY(PlayerModel.getJumpVelocity() * 0.95f);
                if(playerModel.isTouchingLeftWall()) {
                    playerModel.setVelocityX(PlayerModel.getWallJumpVelocity());
                    playerModel.setFacingDirection(1);
                }
                else {
                    playerModel.setVelocityX(-PlayerModel.getWallJumpVelocity());
                    playerModel.setFacingDirection(-1);
                }

                playerModel.setKnockbackTimer(0.15f);
                playerModel.setCanDoubleJump(true);
                playerModel.setCanDash(true);
                playerModel.setDoubleJumping(false);
                playerModel.setWallJumping(true);
                stateTime = 0;

                Music.HERO_WALL_JUMP.getPlayer().run();
            }
            else if(playerModel.isCanDoubleJump()) {
                playerModel.setVelocityY(PlayerModel.getJumpVelocity());
                playerModel.setCanDoubleJump(false);
                stateTime = 0;
                fallIntroPlayed = false;
                playerModel.setDoubleJumping(true);

                Music.HERO_WINGS.getPlayer().run();
            }
        }

        if(inputProcessor.isDash() && playerModel.isCanDash() && playerModel.getDashCooldownTimer() <= 0) {
            playerModel.setDashing(true);
            playerModel.setDashTimer(PlayerModel.getDashDuration());
            playerModel.setDashCooldownTimer(PlayerModel.getDashCooldown());
            playerModel.setCanDash(false);

            playerModel.setVelocityX(playerModel.getFacingDirection() * PlayerModel.getDashSpeed());
            playerModel.setVelocityY(0);

            stateTime = 0;

            playerModel.setDashEffectSpawnPos(new Vector2(playerModel.getCharPos().x, playerModel.getCharPos().y));
            playerModel.setDashEffectFacing(playerModel.getFacingDirection());

            Music.HERO_DASH.getPlayer().run();
        }

        if(inputProcessor.isAttack() && playerModel.getAttackCooldownTimer() <= 0) {
            Music.HERO_EVADE.getPlayer().run();
            executeWeaponSwing();
        }

        if (!playerModel.isOnGround() && playerModel.getVelocity().y < -300f && !playerModel.isWallSliding()) {
            Music.HERO_FALLING.getPlayer().run();
        }
        else {
            Music.HERO_FALLING.getPlayer().stop();
        }
    }

    private void executeWeaponSwing() {
        playerModel.setAttacking(true);
        playerModel.setAttackTimer(PlayerModel.getAttackDuration());
        playerModel.setAttackCooldownTimer(PlayerModel.getAttackCooldown());
        stateTime = 0;

        if(inputProcessor.isMoveUp()) {
            playerModel.setAttackType(0);
            playerModel.setActiveWeaponHitbox(new Rectangle(playerModel.getCharPos().x - 45,
                playerModel.getCharPos().y - 70 + PlayerModel.getCharHeight(),
                PlayerModel.getCharWidth() + 80, 250));
            playController.handleAttackCollisions(playerModel.getActiveWeaponHitbox(), 0,
                playerModel, physicsController, save,
                this::spawnDustParticle);
        }
        else if(inputProcessor.isMoveDown() && !playerModel.isOnGround()) {
            playerModel.setAttackType(1);
            playerModel.setActiveWeaponHitbox(new Rectangle(playerModel.getCharPos().x - 45,
                playerModel.getCharPos().y - 130, PlayerModel.getCharWidth() + 80, 250));
            playController.handleAttackCollisions(playerModel.getActiveWeaponHitbox(), 1,
                playerModel, physicsController, save,
                this::spawnDustParticle);
        }
        else {
            playerModel.setAttackType(2);
            if(playerModel.getFacingDirection() > 0) {
                playerModel.setActiveWeaponHitbox(new Rectangle(
                    playerModel.getCharPos().x + PlayerModel.getCharWidth() - 50, playerModel.getCharPos().y - 10,
                    260, PlayerModel.getCharHeight() + 40));
            }
            else {
                playerModel.setActiveWeaponHitbox(new Rectangle(playerModel.getCharPos().x - 210,
                    playerModel.getCharPos().y - 10, 260, PlayerModel.getCharHeight() + 40));
            }
            playController.handleAttackCollisions(playerModel.getActiveWeaponHitbox(), 2,
                playerModel, physicsController, save,
                this::spawnDustParticle);
        }
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, false);
        uiViewport.update(width, height, false);
        pauseOverlay.resize(width, height);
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
    }
}
