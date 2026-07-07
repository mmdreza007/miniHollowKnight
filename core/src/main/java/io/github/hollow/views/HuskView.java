package io.github.hollow.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import io.github.hollow.models.HuskModel;

public class HuskView {
    private final Animation<TextureRegion> idleAnimation;
    private final Animation<TextureRegion> walkAnimation;
    private final Animation<TextureRegion> turnAnimation;
    private final Animation<TextureRegion> chargingAnimation;
    private final Animation<TextureRegion> deathAnimation;

    public HuskView() {
        idleAnimation = initAnimation("animations/husk/Idle_%03d.png", 0, 5, 0.05f);
        walkAnimation = initAnimation("animations/husk/Walk_%03d.png", 0, 6, 0.05f);
        turnAnimation = initAnimation("animations/husk/Turn_%03d.png", 0, 1, 0.08f);
        chargingAnimation = initAnimation("animations/husk/Attack Lunge_%03d.png", 0, 11,
            0.06f);
        deathAnimation = initAnimation("animations/husk/Death Land_%03d.png", 0, 7, 0.05f);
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

    public void draw(SpriteBatch batch, HuskModel husk) {
        TextureRegion currentFrame;

        switch (husk.getCurrentState()) {
            case WALKING:
                currentFrame = walkAnimation.getKeyFrame(husk.getStateTime(), true);
                break;
            case TURN:
                currentFrame = turnAnimation.getKeyFrame(husk.getStateTime(), false);
                break;
            case CHARGING:
                currentFrame = chargingAnimation.getKeyFrame(husk.getStateTime(), true);
                break;
            case DEATH:
                currentFrame = deathAnimation.getKeyFrame(husk.getStateTime(), false);
                break;
            case IDLE:
            default:
                currentFrame = idleAnimation.getKeyFrame(husk.getStateTime(), true);
                break;
        }

        if (husk.getFacingDirection() == -1 && currentFrame.isFlipX()) {
            currentFrame.flip(true, false);
        }
        else if (husk.getFacingDirection() == 1 && !currentFrame.isFlipX()) {
            currentFrame.flip(true, false);
        }

        batch.draw(currentFrame,
            husk.getPosition().x,
            husk.getPosition().y,
            husk.getBounds().width,
            husk.getBounds().height
        );
    }

    public void dispose() {
        disposeAnimation(idleAnimation);
        disposeAnimation(walkAnimation);
        disposeAnimation(turnAnimation);
        disposeAnimation(chargingAnimation);
        disposeAnimation(deathAnimation);
    }

    private void disposeAnimation(Animation<TextureRegion> animation) {
        for (TextureRegion frame : animation.getKeyFrames()) {
            frame.getTexture().dispose();
        }
    }
}
