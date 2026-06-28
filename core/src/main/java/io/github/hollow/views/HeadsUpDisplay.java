package io.github.hollow.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Array;
import io.github.hollow.models.PlayerModel;

public class HeadsUpDisplay {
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
