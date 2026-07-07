package io.github.hollow.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import io.github.hollow.models.HuskModel;
import io.github.hollow.models.TiktikModel;

public class TiktikView {
    private Animation<TextureRegion> walkAnimation;
    private Animation<TextureRegion> turnAnimation;
    private Animation<TextureRegion> deathAirAnimation;
    private Animation<TextureRegion> deathLandAnimation;

    public TiktikView() {
        walkAnimation = initAnimation("animations/tiktik/Walk_%03d.png", 0, 3,
            0.05f);
        turnAnimation = initAnimation("animations/tiktik/Turn_%03d.png", 0, 1,
            0.05f);
        deathAirAnimation = initAnimation("animations/tiktik/Death Air_%03d.png", 0, 3,
            0.1f);
        deathLandAnimation = initAnimation("animations/tiktik/Death Land_%03d.png", 0, 2,
            0.1f);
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

    public void draw(SpriteBatch batch, TiktikModel tiktik) {
        TextureRegion currentFrame;

        switch (tiktik.getCurrentState()) {
            case TURN:
                currentFrame = turnAnimation.getKeyFrame(tiktik.getStateTime(), false);
                break;
            case DEATH_AIR:
                currentFrame = deathAirAnimation.getKeyFrame(tiktik.getStateTime(), true);
                break;
            case DEATH_LAND:
                currentFrame = deathLandAnimation.getKeyFrame(tiktik.getStateTime(), false);
                break;
            default:
                currentFrame = walkAnimation.getKeyFrame(tiktik.getStateTime(), true);
                break;
        }

        if (tiktik.getFacingDirection() == -1 && currentFrame.isFlipX()) {
            currentFrame.flip(true, false);
        }
        else if (tiktik.getFacingDirection() == 1 && !currentFrame.isFlipX()) {
            currentFrame.flip(true, false);
        }

        batch.draw(currentFrame,
            tiktik.getPosition().x,
            tiktik.getPosition().y,
            tiktik.getBounds().width,
            tiktik.getBounds().height
        );
    }

    public void dispose() {
        disposeAnimation(walkAnimation);
        disposeAnimation(turnAnimation);
        disposeAnimation(deathAirAnimation);
        disposeAnimation(deathLandAnimation);
    }

    private void disposeAnimation(Animation<TextureRegion> animation) {
        for (TextureRegion frame : animation.getKeyFrames()) {
            frame.getTexture().dispose();
        }
    }
}
