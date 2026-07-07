package io.github.hollow.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import io.github.hollow.models.CrystalGuardianModel;

public class CrystalGuardianView {
    private final Animation<TextureRegion> idleAnimation;
    private final Animation<TextureRegion> runAnimation;
    private final Animation<TextureRegion> shootAnimation;
    private final Animation<TextureRegion> evadeAnimation;
    private final Animation<TextureRegion> deathAirAnimation;
    private final Animation<TextureRegion> deathLandAnimation;

    public CrystalGuardianView() {
        idleAnimation = initAnimation("animations/crystalGuardian/Idle_%03d.png", 0, 4,
            0.1f);
        runAnimation = initAnimation("animations/crystalGuardian/Run_%03d.png", 0, 5,
            0.06f);
        shootAnimation = initAnimation("animations/crystalGuardian/Shoot_%03d.png", 0, 6,
            0.08f);
        evadeAnimation = initAnimation("animations/crystalGuardian/Evade_%03d.png", 0, 6,
            0.05f);
        deathAirAnimation = initAnimation("animations/crystalGuardian/Death Air_%03d.png", 0, 2,
            0.1f);
        deathLandAnimation = initAnimation("animations/crystalGuardian/Death Land_%03d.png", 0, 2,
            0.12f);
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

    public void draw(SpriteBatch batch, CrystalGuardianModel guardian) {
        TextureRegion currentFrame;

        switch (guardian.getCurrentState()) {
            case ATTACKING:
                currentFrame = shootAnimation.getKeyFrame(guardian.getStateTime(), true);
                break;
            case ENRAGED:
                currentFrame = runAnimation.getKeyFrame(guardian.getStateTime(), true);
                break;
            case HIT:
                currentFrame = evadeAnimation.getKeyFrame(guardian.getStateTime(), false);
                break;
            case DEATH_AIR:
                currentFrame = deathAirAnimation.getKeyFrame(guardian.getStateTime(), false);
                break;
            case DEATH_LAND:
                currentFrame = deathLandAnimation.getKeyFrame(guardian.getStateTime(), false);
                break;
            case IDLE:
            default:
                currentFrame = idleAnimation.getKeyFrame(guardian.getStateTime(), true);
                break;
        }

        if (guardian.getFacingDirection() == -1 && currentFrame.isFlipX()) {
            currentFrame.flip(true, false);
        }
        else if (guardian.getFacingDirection() == 1 && !currentFrame.isFlipX()) {
            currentFrame.flip(true, false);
        }

        batch.draw(currentFrame,
            guardian.getPosition().x,
            guardian.getPosition().y,
            guardian.getBounds().width,
            guardian.getBounds().height
        );
    }

    public void dispose() {
        disposeAnimation(idleAnimation);
        disposeAnimation(runAnimation);
        disposeAnimation(shootAnimation);
        disposeAnimation(evadeAnimation);
        disposeAnimation(deathAirAnimation);
        disposeAnimation(deathLandAnimation);
    }

    private void disposeAnimation(Animation<TextureRegion> animation) {
        for (TextureRegion frame : animation.getKeyFrames()) {
            frame.getTexture().dispose();
        }
    }
}
