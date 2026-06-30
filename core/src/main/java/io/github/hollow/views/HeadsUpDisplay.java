package io.github.hollow.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Array;
import io.github.hollow.models.PlayerModel;

public class HeadsUpDisplay {
    private final TextureAtlas hudAtlas;
    private final Animation<TextureRegion> soulAnimation;
    private final Animation<TextureRegion> soulGrowAnimation;
    private final Animation<TextureRegion> soulShrinkAnimation;
    private final TextureRegion soulFullGlowRegion;
    private final Texture soulOrbMask;
    private final ShaderProgram soulShader;

    private final Animation<TextureRegion> introAnimation;
    private final Animation<TextureRegion> breakHeartAnimation;
    private final Animation<TextureRegion> refillHeartAnimation;
    private final Animation<TextureRegion> shineAnimation;

    private final Texture emptyHealthTexture;
    private final Texture filledHealthTexture;

    private float animationTime = 0;
    private float shineAnimationTime = 0;
    private boolean introFinished = false;

    private int lastPlayerHealth = -1;
    private final Array<BreakAnimationInstance> activeBreaks = new Array<>();
    private final Array<RefillAnimationInstance> activeRefills = new Array<>();

    private int lastPlayerSoul = -1;
    private float visualSoulPercentage = -1;
    private float previousSoulPercentage = -1;

    private float growAnimationTime = 0;
    private boolean isGrowing = false;

    private float shrinkAnimationTime = 0;
    private boolean isShrinking = false;

    private float glowWeight = 0f;
    private float fullGlowTimer = 0f;
    private boolean playedFullFlash = false;

    private final float startX = 60;
    private final float startY = 920;
    private final float scale = 1f;

    private static class BreakAnimationInstance {
        float x;
        float y;
        float width;
        float height;
        float stateTime = 0;

        public BreakAnimationInstance(float x, float y, float width, float height) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
        }
    }

    private static class RefillAnimationInstance {
        float x;
        float y;
        float width;
        float height;
        float stateTime = 0;

        public RefillAnimationInstance(float x, float y, float width, float height) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
        }
    }

    public HeadsUpDisplay() {
        TextureRegion[] introFrames = loadTextures("animations/HUD/HealthBar_%03d.png", 0, 5);
        introAnimation = new Animation<>(0.06f, introFrames);

        TextureRegion[] breakHeartFrames = loadTextures("animations/HUD/BreakHealth_%03d.png", 0, 5);
        breakHeartAnimation = new Animation<>(0.05f, breakHeartFrames);

        TextureRegion[] refillHeartFrames = loadTextures("animations/HUD/HealthRefill_%03d.png", 0, 4);
        refillHeartAnimation = new Animation<>(0.05f, refillHeartFrames);

        TextureRegion[] shineFrames = loadTextures("animations/HUD/FilledHealthShine_%03d.png", 0, 4);
        shineAnimation = new Animation<>(0.15f, shineFrames);

        emptyHealthTexture = new Texture(Gdx.files.internal("animations/HUD/EmptyHealth.png"));
        filledHealthTexture = new Texture(Gdx.files.internal("animations/HUD/FilledHealth.png"));

        hudAtlas = new TextureAtlas(Gdx.files.internal("animations/HUD/Hud.atlas"));

        Array<TextureAtlas.AtlasRegion> soulFrames = new Array<>();
        for(int i = 0; i <= 5; i++) {
            String regionName = String.format("HUD_Soulorb_fills_soul_idle%04d", i);
            TextureAtlas.AtlasRegion region = hudAtlas.findRegion(regionName);
            if(region != null)
                soulFrames.add(region);
        }

        if(soulFrames.size == 0) {
            Gdx.app.error("FUCK", "we fucked up again");
            soulAnimation = new Animation<>(0.1f, new TextureRegion(emptyHealthTexture));
        }
        else {
            soulAnimation = new Animation<>(0.1f, soulFrames, Animation.PlayMode.LOOP);
        }

        Array<TextureAtlas.AtlasRegion> growFrames = new Array<>();
        for(int i = 0; i <= 7; i++) {
            String regionName = String.format("HUD_Soulorb_fills_soul_grow%04d", i);
            TextureAtlas.AtlasRegion region = hudAtlas.findRegion(regionName);
            if(region != null)
                growFrames.add(region);
        }
        soulGrowAnimation = new Animation<>(0.05f, growFrames, Animation.PlayMode.NORMAL);

        Array<TextureAtlas.AtlasRegion> shrinkFrames = new Array<>();
        for(int i = 0; i <= 5; i++) {
            String regionName = String.format("HUD_Soulorb_fills_soul_shrink%04d", i);
            TextureAtlas.AtlasRegion region = hudAtlas.findRegion(regionName);
            if(region != null)
                shrinkFrames.add(region);
        }
        soulShrinkAnimation = new Animation<>(0.05f, shrinkFrames, Animation.PlayMode.NORMAL);

        soulFullGlowRegion = hudAtlas.findRegion("HUD Cln_soul_orb_glow0000");
        soulOrbMask = new Texture(Gdx.files.internal("animations/HUD/soulorb_full.png"));

        String vertexShader = Gdx.files.internal("shaders/soul_orb.vert").readString();
        String fragmentShader = Gdx.files.internal("shaders/soul_orb.frag").readString();
        soulShader = new ShaderProgram(vertexShader, fragmentShader);

        if(!soulShader.isCompiled()) {
            Gdx.app.log("fuck", "we fucked up");
        }
    }

    private TextureRegion[] loadTextures(String format, int start, int end) {
        TextureRegion[] result = new TextureRegion[end - start + 1];
        for(int i = start; i <= end; i++) {
            String fileName = String.format(format, i);
            result[i - start] = new TextureRegion(new Texture(Gdx.files.internal(fileName)));
        }
        return  result;
    }

    public void render(SpriteBatch batch, ShapeRenderer shapeRenderer, PlayerModel playerModel, float delta) {
        animationTime += delta;

        if(introFinished) {
            shineAnimationTime += delta;
        }

        TextureRegion frame = introAnimation.getKeyFrame(animationTime, false);

        if(introAnimation.isAnimationFinished(animationTime)) {
            introFinished = true;
        }

        float frameWidth = frame.getRegionWidth() * scale;
        float frameHeight = frame.getRegionHeight() * scale;

        batch.begin();

        batch.draw(frame, startX, startY, frameWidth, frameHeight);

        if(introFinished) {
            int currentSoul = playerModel.getSoul();
            int maxSoul = PlayerModel.getMaxSoul();
            float targetSoulPercentage = currentSoul / (float) maxSoul;

            if(lastPlayerSoul == -1) {
                lastPlayerSoul = currentSoul;
                visualSoulPercentage = targetSoulPercentage;
            }

            if (currentSoul > lastPlayerSoul) {
                isGrowing = true;
                isShrinking = false;
                growAnimationTime = 0;
                previousSoulPercentage = visualSoulPercentage;
                lastPlayerSoul = currentSoul;
            } else if (currentSoul < lastPlayerSoul) {
                isShrinking = true;
                isGrowing = false;
                shrinkAnimationTime = 0;
                previousSoulPercentage = visualSoulPercentage;
                lastPlayerSoul = currentSoul;
                if(targetSoulPercentage < 1) {
                    playedFullFlash = false;
                }
            }

            if (isGrowing) {
                growAnimationTime += delta;

                float progress = Math.min(1f, growAnimationTime / soulGrowAnimation.getAnimationDuration());
                visualSoulPercentage = MathUtils.lerp(previousSoulPercentage, targetSoulPercentage, progress);

                if(soulGrowAnimation.isAnimationFinished(growAnimationTime)) {
                    isGrowing = false;
                }
            } else if (isShrinking) {
                shrinkAnimationTime += delta;

                float progress = Math.min(1f, shrinkAnimationTime / soulShrinkAnimation.getAnimationDuration());
                visualSoulPercentage = MathUtils.lerp(previousSoulPercentage, targetSoulPercentage, progress);

                if(soulShrinkAnimation.isAnimationFinished(shrinkAnimationTime)) {
                    isShrinking = false;
                }
            } else {
                visualSoulPercentage = targetSoulPercentage;
                previousSoulPercentage = targetSoulPercentage;
            }

            if (targetSoulPercentage >= 1.0f) {
                glowWeight = MathUtils.lerp(glowWeight, 1.0f, delta * 6f);
                fullGlowTimer += delta;
            } else {
                glowWeight = MathUtils.lerp(glowWeight, 0.0f, delta * 10f);
                fullGlowTimer = 0f;
            }

            TextureRegion soulFrame;
            if(isGrowing) {
                soulFrame = soulGrowAnimation.getKeyFrame(growAnimationTime, false);
            }
            else if(isShrinking) {
                soulFrame = soulShrinkAnimation.getKeyFrame(shrinkAnimationTime, false);
            }
            else {
                soulFrame = soulAnimation.getKeyFrame(animationTime, true);
            }

            batch.flush();
            batch.setShader(soulShader);

            soulOrbMask.bind(1);
            soulShader.setUniformi("u_mask", 1);
            soulShader.setUniformf("u_glowWeight", glowWeight);

            Gdx.gl.glActiveTexture(GL20.GL_TEXTURE0);

            if (soulFrame instanceof TextureAtlas.AtlasRegion) {
                TextureAtlas.AtlasRegion atlasRegion = (TextureAtlas.AtlasRegion) soulFrame;
                soulShader.setUniformf("u_minU", atlasRegion.getU());
                soulShader.setUniformf("u_maxU", atlasRegion.getU2());
                soulShader.setUniformf("u_minV", atlasRegion.getV());
                soulShader.setUniformf("u_maxV", atlasRegion.getV2());
            } else {
                soulShader.setUniformf("u_minU", 0.0f);
                soulShader.setUniformf("u_maxU", 1.0f);
                soulShader.setUniformf("u_minV", 0.0f);
                soulShader.setUniformf("u_maxV", 1.0f);
            }

            float orbX = startX + 10;
            float orbY = startY + 3;
            float orbWidth = soulFrame.getRegionWidth() * scale;
            float orbHeight = soulFrame.getRegionHeight() * scale;

            soulShader.setUniformf("u_soulPercentage", visualSoulPercentage);

            if(targetSoulPercentage > 0) {
                batch.draw(soulFrame, orbX, orbY, orbWidth, orbHeight);
            }

            batch.flush();
            batch.setShader(null);

            if (targetSoulPercentage >= 1.0f && soulFullGlowRegion != null) {
                float pulseAlpha = 0.4f + (MathUtils.sin(fullGlowTimer * 5f) * 0.2f);
                if (fullGlowTimer < 0.3f) {
                    pulseAlpha = MathUtils.lerp(1.0f, 0.6f, fullGlowTimer / 0.3f);
                }

                batch.setColor(1f, 1f, 1f, pulseAlpha * glowWeight);
                batch.draw(soulFullGlowRegion, orbX - 3, orbY - 1, soulFullGlowRegion.getRegionWidth() * scale, soulFullGlowRegion.getRegionHeight() * scale);
                batch.setColor(1f, 1f, 1f, 1f);
            }

            float pipStartX = startX + 160 * scale;
            float pipStartY = startY - 20 * scale;
            float pipWidth = emptyHealthTexture.getWidth() * scale * 0.75f;
            float pipHeight = emptyHealthTexture.getHeight() * scale * 0.75f;
            float spacing = -30 * scale;

            int health = playerModel.getHealth();

            if(lastPlayerHealth == -1) {
                lastPlayerHealth = health;
            }

            if(health < lastPlayerHealth) {
                for (int i = health; i < lastPlayerHealth; i++) {
                    if (i >= 0 && i < PlayerModel.getMaxHealth()) {
                        float targetX = pipStartX + i * (pipWidth + spacing);
                        activeBreaks.add(new BreakAnimationInstance(targetX, pipStartY, pipWidth, pipHeight));
                    }
                }
                lastPlayerHealth = health;
            }
            else if (health > lastPlayerHealth) {
                for (int i = lastPlayerHealth; i < health; i++) {
                    if (i >= 0 && i < PlayerModel.getMaxHealth()) {
                        float targetX = pipStartX + i * (pipWidth + spacing);
                        activeRefills.add(new RefillAnimationInstance(targetX, pipStartY, pipWidth, pipHeight));
                    }
                }
                lastPlayerHealth = health;
            }

            for(int i = 0; i < PlayerModel.getMaxHealth(); i++) {
                float targetX = pipStartX + i * (pipWidth + spacing);
                batch.draw(emptyHealthTexture, targetX, pipStartY, pipWidth, pipHeight);
            }

            TextureRegion shineFrame = shineAnimation.getKeyFrame(shineAnimationTime, true);
            for(int i = 0; i < health; i++) {
                float targetX = pipStartX + i * (pipWidth + spacing);
                batch.draw(shineFrame, targetX, pipStartY, pipWidth, pipHeight);
            }

            for (int i = activeBreaks.size - 1; i >= 0; i--) {
                BreakAnimationInstance breakInst = activeBreaks.get(i);
                breakInst.stateTime += delta;

                TextureRegion breakFrame = breakHeartAnimation.getKeyFrame(breakInst.stateTime, false);
                batch.draw(breakFrame, breakInst.x, breakInst.y, breakInst.width, breakInst.height);

                if (breakHeartAnimation.isAnimationFinished(breakInst.stateTime)) {
                    activeBreaks.removeIndex(i);
                }
            }

            for (int i = activeRefills.size - 1; i >= 0; i--) {
                RefillAnimationInstance refillInst = activeRefills.get(i);
                refillInst.stateTime += delta;

                TextureRegion refillFrame = refillHeartAnimation.getKeyFrame(refillInst.stateTime, false);
                batch.draw(refillFrame, refillInst.x, refillInst.y, refillInst.width, refillInst.height);

                if (refillHeartAnimation.isAnimationFinished(refillInst.stateTime)) {
                    activeRefills.removeIndex(i);
                }
            }
        }

        batch.end();
    }
}
