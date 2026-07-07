package io.github.hollow.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import io.github.hollow.models.CrystalLaserModel;

public class CrystalLaserView {
    private static final float CIRCLE_SIZE = 90f;

    private static final float TELEGRAPH_ALPHA = 0.55f;

    private static final String LASER_CIRCLE_SHEET = "animations/crystalGuardian/LaserCircle.png";
    private static final int LASER_CIRCLE_FRAME_COUNT = 11;
    private static final float LASER_CIRCLE_FRAME_DURATION = 0.045f;

    private static final String CRYSTAL_LASER_SHEET = "animations/crystalGuardian/CrystalLaser.png";
    private static final int CRYSTAL_LASER_FRAME_COUNT = 15;

    private static final int TELEGRAPH_FRAME_COUNT = 3;
    private static final int DAMAGE_FRAME_COUNT = CRYSTAL_LASER_FRAME_COUNT - TELEGRAPH_FRAME_COUNT;

    private final Texture laserCircleTexture;
    private final Texture crystalLaserTexture;

    private final Animation<TextureRegion> laserCircleAnimation;
    private final Animation<TextureRegion> telegraphAnimation;
    private final Animation<TextureRegion> damageAnimation;

    public CrystalLaserView() {
        laserCircleTexture = new Texture(Gdx.files.internal(LASER_CIRCLE_SHEET));
        laserCircleAnimation = sliceAnimation(laserCircleTexture, 0, LASER_CIRCLE_FRAME_COUNT,
            LASER_CIRCLE_FRAME_DURATION);

        crystalLaserTexture = new Texture(Gdx.files.internal(CRYSTAL_LASER_SHEET));

        telegraphAnimation = sliceAnimation(crystalLaserTexture, 0, TELEGRAPH_FRAME_COUNT,
            CrystalLaserModel.TELEGRAPH_DURATION / TELEGRAPH_FRAME_COUNT);

        damageAnimation = sliceAnimation(crystalLaserTexture, TELEGRAPH_FRAME_COUNT, DAMAGE_FRAME_COUNT,
            CrystalLaserModel.DAMAGE_DURATION / DAMAGE_FRAME_COUNT);
    }

    private Animation<TextureRegion> sliceAnimation(Texture sheet, int startFrame, int frameCount,
                                                    float frameDuration) {
        int frameSize = sheet.getHeight();

        TextureRegion[] frames = new TextureRegion[frameCount];
        for (int i = 0; i < frameCount; i++) {
            int frameIndex = startFrame + i;
            frames[i] = new TextureRegion(sheet, frameIndex * frameSize, 0, frameSize, frameSize);
        }

        return new Animation<>(frameDuration, frames);
    }

    public void draw(SpriteBatch batch, CrystalLaserModel laser) {
        if (laser.isWarning()) {
            TextureRegion frame = laserCircleAnimation.getKeyFrame(laser.getStateTime(), false);

            float x = laser.getOrigin().x - CIRCLE_SIZE / 2f;
            float y = laser.getOrigin().y - CIRCLE_SIZE / 2f;

            batch.draw(frame, x, y, CIRCLE_SIZE, CIRCLE_SIZE);
            return;
        }

        boolean telegraphing = laser.isTelegraphing();
        TextureRegion frame;
        if (telegraphing) {
            frame = telegraphAnimation.getKeyFrame(laser.getBeamStateTime(), false);
        }
        else {
            float damageTime = laser.getBeamStateTime() - CrystalLaserModel.TELEGRAPH_DURATION;
            frame = damageAnimation.getKeyFrame(damageTime, false);
        }

        float beamLength = laser.getRange();
        float beamHeight = laser.getBeamHeight();

        if (telegraphing) {
            batch.setColor(1f, 1f, 1f, TELEGRAPH_ALPHA);
        }

        batch.draw(frame,
            laser.getOrigin().x, laser.getOrigin().y - beamHeight / 2f,
            0f, beamHeight / 2f,
            beamLength, beamHeight,
            1f, 1f,
            laser.getAngleDeg());

        if (telegraphing) {
            batch.setColor(1f, 1f, 1f, 1f);
        }
    }

    public void dispose() {
        laserCircleTexture.dispose();
        crystalLaserTexture.dispose();
    }
}
