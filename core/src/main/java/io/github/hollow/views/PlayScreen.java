package io.github.hollow.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.MapObjects;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import io.github.hollow.Controllers.AudioController;
import io.github.hollow.Controllers.GameInputProcessor;
import io.github.hollow.models.AppModel;
import io.github.hollow.models.Save;
import io.github.hollow.models.enums.Musics;

import java.util.ArrayList;
import java.util.List;

public class PlayScreen implements Screen {
    private final AudioController audioController;

    private SpriteBatch spriteBatch;
    private float stateTime = 0f;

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

    private boolean runIntroPlayed = false;
    private boolean fallIntroPlayed = false;
    private boolean isDoubleJumping = false;
    private int attackType = 0;
    private Vector2 dashEffectSpawnPos = new Vector2();
    private float dashEffectFacing = 1f;

    private static final float VIEWPORT_WIDTH = 1920f;
    private static final float VIEWPORT_HEIGHT = 1080f;

    private static final float CHAR_WIDTH = 50f;
    private static final float CHAR_HEIGHT = 96f;
    private static final float SPRITE_WIDTH = 180f;
    private static final float SPRITE_HEIGHT = 120f;
    private static final float SCALE = 1.8f;

    private static final float MOVE_SPEED = 360f;
    private static final float JUMP_VELOCITY = 1100f;
    private static final float DASH_SPEED = 1200f;
    private static final float DASH_DURATION = 0.2f;
    private static final float DASH_COOLDOWN = 0.4f;
    private static final float GRAVITY = -2200f;

    private GameInputProcessor inputProcessor;
    private boolean canDoubleJump = false;

    private boolean isDashing = false;
    private float dashTimer = 0f;
    private float dashCooldownTimer = 0f;
    private boolean canDash = true;
    private float facingDirection = 1f;

    private static final float ATTACK_DURATION = 0.25f;
    private static final float ATTACK_COOLDOWN = 0.35f;
    private static final float POGO_BOOST = 1100f;
    private static final float KNOCKBACK_VELOCITY = 240f;

    private boolean isAttacking = false;
    private float attackTimer = 0f;
    private float attackCooldownTimer = 0f;
    private float knockbackTimer = 0f;

    private List<Rectangle> breakableStatues;
    private List<Rectangle> pogoSpikes;

    private Rectangle activeWeaponHitbox = new Rectangle();

    private int[] backgroundLayers;
    private int[] hittableBackgroundLayers;
    private int[] mainLayers;

    private TiledMap tiledMap;
    private OrthogonalTiledMapRenderer renderer;

    private OrthographicCamera camera;
    private FitViewport viewport;

    private Vector2 charPos;
    private Vector2 velocity;
    private boolean onGround;

    private List<Rectangle> solidRectangles;

    private ShapeRenderer shapeRenderer;

    private final Save save;

    private float mapWidthPx;
    private float mapHeightPx;

    public PlayScreen(Save save) {
        this.audioController = new AudioController();
        this.save = save;
    }

    @Override
    public void show() {
        AppModel.getInstance().setCurrentMusic(save.getLastBench().getBiome().getMusic());
        AppModel.getInstance().getCurrentMusic().getPlayer().play();

        spriteBatch = new SpriteBatch();

        tiledMap = new TmxMapLoader().load("map/tsx/guideRoom0.tmx");
        renderer = new OrthogonalTiledMapRenderer(tiledMap, 1f);

        int tileWidth = tiledMap.getProperties().get("tilewidth", Integer.class);
        int tileHeight = tiledMap.getProperties().get("tileheight", Integer.class);
        int mapCols = tiledMap.getProperties().get("width", Integer.class);
        int mapRows = tiledMap.getProperties().get("height", Integer.class);
        mapWidthPx = mapCols * tileWidth;
        mapHeightPx = mapRows * tileHeight;

        initAnimations();

        int farBackgroundIdx = tiledMap.getLayers().getIndex("background");
        int hittableBackgroundIdx = tiledMap.getLayers().getIndex("background_breakable");
        int mainIdx = tiledMap.getLayers().getIndex("main");

        backgroundLayers = new int[] {farBackgroundIdx};
        hittableBackgroundLayers = new int[] {hittableBackgroundIdx};
        mainLayers = new int[] {mainIdx};

        breakableStatues = new ArrayList<>();
        pogoSpikes = new ArrayList<>();

        camera = new OrthographicCamera();
        viewport = new FitViewport(VIEWPORT_WIDTH, VIEWPORT_HEIGHT, camera);
        viewport.apply();

        shapeRenderer = new ShapeRenderer();

        inputProcessor = new GameInputProcessor();
        Gdx.input.setInputProcessor(inputProcessor);

        solidRectangles = new ArrayList<>();
        Vector2 spawn = null;

        MapObjects objects = tiledMap.getLayers().get("logical").getObjects();

        for(MapObject object : objects) {
            if (object.getName() != null && object.getName().equals("spawnPoint")) {
                float tiledX = object.getProperties().get("x", Float.class);
                float tiledY = object.getProperties().get("y", Float.class);
                spawn = new Vector2(tiledX, tiledY);
            }

            else if (object instanceof RectangleMapObject) {
                RectangleMapObject rectangleObject = (RectangleMapObject) object;
                Rectangle rectangle = rectangleObject.getRectangle();
                Rectangle newRectangle = new Rectangle(rectangle.x, rectangle.y, rectangle.width, rectangle.height);

                if (object.getProperties().containsKey("solid") &&
                    object.getProperties().get("solid", Boolean.class)) {

                    solidRectangles.add(newRectangle);
                }
                else if (object.getProperties().containsKey("type")) {
                    if(object.getProperties().get("type", String.class).equals("statue")) {
                        breakableStatues.add(newRectangle);
                    }
                    else {
                        pogoSpikes.add(newRectangle);
                    }
                }

                Gdx.app.log("DEBUG", "statues number: " + breakableStatues.size());
                Gdx.app.log("DEBUG", "spikes number: " + pogoSpikes.size());
            }
        }

        Gdx.app.log("PlayScreen", "Solid rectangles loaded: " + solidRectangles.size());
        for (Rectangle r : solidRectangles) {
            Gdx.app.log("PlayScreen", "  rect: x=" + r.x + " y=" + r.y + " w=" + r.width + " h=" + r.height);
        }
        Gdx.app.log("PlayScreen", "Spawn: " + spawn);

        if (spawn == null) {
            spawn = new Vector2(100, 200);
        }

        charPos = new Vector2(spawn.x - CHAR_WIDTH / 2, spawn.y);
        velocity = new Vector2(0, 0);
        onGround = false;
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
        dashCooldownTimer -= delta;
        attackCooldownTimer -= delta;
        knockbackTimer -= delta;

        handleInput(delta);
        handlePhysic(delta);

        float camX = charPos.x + CHAR_WIDTH / 2;
        float camY = charPos.y + CHAR_HEIGHT / 2;

        camX = Math.max(VIEWPORT_WIDTH / 2, Math.min(camX, mapWidthPx - VIEWPORT_WIDTH / 2));
        camY = Math.max(VIEWPORT_HEIGHT / 2, Math.min(camY, mapHeightPx - VIEWPORT_HEIGHT / 2));

        camera.position.set(camX, camY, 0f);
        camera.update();

        ScreenUtils.clear(0.04f, 0.05f, 0.12f, 1f);

        renderer.setView(camera);
        renderer.render(backgroundLayers);
        renderer.render(hittableBackgroundLayers);
        renderer.render(mainLayers);

        spriteBatch.setProjectionMatrix(camera.combined);
        spriteBatch.begin();
        drawAnimations(delta);
        spriteBatch.end();

        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);

        shapeRenderer.setColor(Color.GREEN);
        shapeRenderer.rect(charPos.x, charPos.y, CHAR_WIDTH, CHAR_HEIGHT);

        if (isAttacking) {
            shapeRenderer.setColor(Color.RED);
            shapeRenderer.rect(activeWeaponHitbox.x, activeWeaponHitbox.y,
                activeWeaponHitbox.width, activeWeaponHitbox.height);
        }

        shapeRenderer.end();
    }

    private void drawAnimations(float delta) {
        TextureRegion frame;
        TextureRegion effectFrame = null;
        TextureRegion dashEffectFrame = null;

        if (isDashing) {
            stateTime += delta;
            frame = dashAnimation.getKeyFrame(stateTime, true);
            dashEffectFrame = dashEffectAnimation.getKeyFrame(stateTime, false);
        }
        else if (isAttacking) {
            stateTime += delta;

            if(attackType == 0) {
                frame = upSlashAnimation.getKeyFrame(stateTime, false);
                effectFrame = upSlashEffectAnimation.getKeyFrame(stateTime, false);
            }
            else if(attackType == 1) {
                frame = downSlashAnimation.getKeyFrame(stateTime, false);
                effectFrame = downSlashEffectAnimation.getKeyFrame(stateTime, false);
            }
            else {
                frame = slashAnimation.getKeyFrame(stateTime, true);
                effectFrame = slashEffectAnimation.getKeyFrame(stateTime, false);
            }

            if(effectFrame != null) {
                if (facingDirection > 0 && !effectFrame.isFlipX()) {
                    effectFrame.flip(true, false);
                }
                else if (facingDirection < 0 && effectFrame.isFlipX()) {
                    effectFrame.flip(true, false);
                }
            }
        }
        else if (onGround && velocity.x != 0) {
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
        else if (!onGround) {
            stateTime += delta;
            runIntroPlayed = false;

            if(isDoubleJumping) {
                frame = doubleJumpAnimation.getKeyFrame(stateTime, false);
                if(velocity.y < 0) {
                    isDoubleJumping = false;
                    fallIntroPlayed = false;
                }
            }
            else if(velocity.y > 0) {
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

        if (facingDirection > 0 && !frame.isFlipX()) {
            frame.flip(true, false);
        }
        else if (facingDirection < 0 && frame.isFlipX()) {
            frame.flip(true, false);
        }

        float visualWidth = SPRITE_WIDTH * SCALE;
        float visualHeight = SPRITE_HEIGHT * SCALE;
        float renderX = charPos.x - (visualWidth - CHAR_WIDTH) / 2;

        float hitboxOffset = 14f;
        float renderY = charPos.y - hitboxOffset;

        spriteBatch.draw(frame, renderX, renderY, visualWidth, visualHeight);

        if(isDashing && dashEffectFrame != null) {
            if(dashEffectFacing < 0 && !dashEffectFrame.isFlipX()) {
                dashEffectFrame.flip(true, false);
            }
            else if(dashEffectFacing > 0 && dashEffectFrame.isFlipX()) {
                dashEffectFrame.flip(true, false);
            }

            float effectRenderX = dashEffectSpawnPos.x - (visualWidth - CHAR_WIDTH) / 2 - 100 * facingDirection;
            float effectRenderY = dashEffectSpawnPos.y - hitboxOffset - 40;

            spriteBatch.draw(dashEffectFrame, effectRenderX, effectRenderY, visualWidth, visualHeight);
        }

        if(isAttacking && effectFrame != null) {
            float fxX = renderX;
            float fxY = renderY;
            float effectWidth = visualWidth;
            float effectHeight = visualHeight;
            if (attackType == 0) {
                fxX = charPos.x - 60;
                fxY = charPos.y;
                effectWidth = 150;
                effectHeight = 300;
            }
            else if (attackType == 1) {
                fxX = charPos.x - 60;
                fxY = charPos.y - 150;
                effectWidth = 150;
                effectHeight = 300;
            }
            else {
                fxX = charPos.x - 400;
                fxY = charPos.y - 50;
                effectWidth = 800;
                effectHeight = 300;
            }

            spriteBatch.draw(effectFrame, fxX, fxY, effectWidth, effectHeight);
        }
    }

    private void handleInput(float delta) {
        if(isDashing)
            return;

        if(knockbackTimer <= 0) {
            velocity.x = 0;
            if(inputProcessor.isMoveLeft()) {
                velocity.x -= MOVE_SPEED;
                facingDirection = -1;
            }
            if(inputProcessor.isMoveRight()) {
                velocity.x += MOVE_SPEED;
                facingDirection = 1;
            }
        }

        if(inputProcessor.isJump()) {
            if(onGround) {
                velocity.y = JUMP_VELOCITY;
                onGround = false;
                canDoubleJump = true;
                stateTime = 0;
                fallIntroPlayed = false;
                isDoubleJumping = false;
            }
            else if(canDoubleJump) {
                velocity.y = JUMP_VELOCITY;
                canDoubleJump = false;
                stateTime = 0;
                fallIntroPlayed = false;
                isDoubleJumping = true;
            }
        }

        if(inputProcessor.isDash() && canDash && dashCooldownTimer <= 0) {
            isDashing = true;
            dashTimer = DASH_DURATION;
            dashCooldownTimer = DASH_COOLDOWN;
            canDash = false;

            velocity.x = facingDirection * DASH_SPEED;
            velocity.y = 0;
            stateTime = 0;

            dashEffectSpawnPos.set(charPos.x, charPos.y);
            dashEffectFacing = facingDirection;
        }

        if(isAttacking) {
            attackTimer -= delta;
            if (attackTimer <= 0)
                isAttacking = false;
        }

        if(inputProcessor.isAttack() && attackCooldownTimer <= 0) {
            executeWeaponSwing();
        }
    }

    private void executeWeaponSwing() {
        isAttacking = true;
        attackTimer = ATTACK_DURATION;
        attackCooldownTimer = ATTACK_COOLDOWN;
        stateTime = 0;

        if(inputProcessor.isMoveUp()) {
            attackType = 0;
            activeWeaponHitbox.set(charPos.x - 45, charPos.y - 70 + CHAR_HEIGHT, CHAR_WIDTH + 80,
                250);
            handleAttackCollisions(activeWeaponHitbox, 0);
        }
        else if(inputProcessor.isMoveDown() && !onGround) {
            attackType = 1;
            activeWeaponHitbox.set(charPos.x - 45, charPos.y - 130, CHAR_WIDTH + 80, 250);
            handleAttackCollisions(activeWeaponHitbox, 1);
        }
        else {
            attackType = 2;
            if(facingDirection > 0) {
                activeWeaponHitbox.set(charPos.x + CHAR_WIDTH - 50, charPos.y - 10, 260,
                    CHAR_HEIGHT + 40);
            }
            else {
                activeWeaponHitbox.set(charPos.x - 120, charPos.y - 10, 120, CHAR_HEIGHT + 20);
            }
            handleAttackCollisions(activeWeaponHitbox, 2);
        }
    }

    private void handleAttackCollisions(Rectangle weaponHitbox, int attackDirection) {
        for (int i = breakableStatues.size() - 1; i >= 0; i--) {
            Rectangle statue = breakableStatues.get(i);
            if(weaponHitbox.overlaps(statue)) {
                breakableStatues.remove(i);
                Gdx.app.log("Combat", "Hit a statue");
                handleKnockback(attackDirection);
                return;
            }
        }

        for (Rectangle spike : pogoSpikes) {
            if(weaponHitbox.overlaps(spike)) {
                if(attackDirection == 1) {
                    Gdx.app.log("Combat", "Hit spikes");

                    velocity.y = POGO_BOOST;
                    onGround = false;

                    canDoubleJump = true;
                    canDash = true;
                }
                else {
                    handleKnockback(attackDirection);
                }

                return;
            }
        }
    }

    private void handleKnockback(int attackDirection) {
        if(attackDirection == 1) {
            velocity.y = POGO_BOOST / 1.5f;
        }
        else if(attackDirection == 0) {
            velocity.y = -150;
        }
        else {
            knockbackTimer = 0.12f;
            velocity.x = -facingDirection * KNOCKBACK_VELOCITY;
        }
    }

    private void handlePhysic(float delta) {
        if(isDashing) {
            dashTimer -= delta;
            if(dashTimer <= 0) {
                isDashing = false;
                velocity.x = 0;
            }
        }
        else {
            if(!onGround) {
                velocity.y += GRAVITY * delta;
            }
            else {
                velocity.y = 0;
            }
        }

        charPos.x += velocity.x * delta;
        handleCollisionsX();

        charPos.y += velocity.y * delta;
        handleCollisionsY();

        charPos.x = Math.max(0, Math.min(charPos.x, mapWidthPx - CHAR_WIDTH));
        charPos.y = Math.max(0, charPos.y);

        onGround = checkInOnGround();

        if(onGround) {
            canDash = true;
            isDoubleJumping = false;
        }
    }

    private boolean checkInOnGround() {
        Rectangle touchGround = new Rectangle(charPos.x, charPos.y - 1f, CHAR_WIDTH, 1f);

        for (Rectangle rectangle : solidRectangles) {
            if (touchGround.overlaps(rectangle)) {
                return true;
            }
        }
        return false;
    }

    private Rectangle charRectangle() {
        return new Rectangle(charPos.x, charPos.y, CHAR_WIDTH, CHAR_HEIGHT);
    }

    private void handleCollisionsX() {
        Rectangle charRectangle = charRectangle();
        for (Rectangle rectangle : solidRectangles) {
            if (charRectangle.overlaps(rectangle)) {
                if(velocity.x > 0) {
                    charPos.x = rectangle.x - CHAR_WIDTH;
                }
                else if (velocity.x < 0) {
                    charPos.x = rectangle.x + rectangle.width;
                }
                velocity.x = 0;
                charRectangle = charRectangle();
            }
        }
    }

    private void handleCollisionsY() {
        Rectangle charRectangle = charRectangle();

        for (Rectangle rectangle : solidRectangles) {
            if (charRectangle.overlaps(rectangle)) {
                if(velocity.y > 0) {
                    charPos.y = rectangle.y - CHAR_HEIGHT;
                }
                else if (velocity.y < 0) {
                    charPos.y = rectangle.y + rectangle.height;
                }
                velocity.y = 0;
                charRectangle = charRectangle();
            }
        }
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, false);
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
    }
}
