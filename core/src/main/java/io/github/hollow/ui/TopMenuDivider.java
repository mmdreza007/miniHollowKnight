package io.github.hollow.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;

public class TopMenuDivider extends Actor {
    private final Animation<TextureRegion> animation;
    private float stateTime;
    private boolean reverse;
    private Runnable endRunnable;

    public TopMenuDivider(String path, int frameCnt, float frameDuration) {
        TextureRegion[] frames = new TextureRegion[frameCnt];

        for (int i = 0; i < frameCnt; i++) {
            String fileName = String.format("%s/Top_Menu%02d.png", path, i);
            Texture texture = new Texture(Gdx.files.internal(fileName));
            frames[i] = new TextureRegion(texture);

            Gdx.app.log("DEBUG", fileName + " is in animation.");
        }

        animation = new Animation<>(frameDuration, frames);
    }

    public void setReverse(Runnable backRun) {
        reverse = true;
        endRunnable = backRun;
        this.stateTime = animation.getAnimationDuration();
    }

    @Override
    public void act(float delta) {
        super.act(delta);

        if (!reverse) {
            stateTime += delta;
            if(stateTime > animation.getAnimationDuration()) {
                stateTime = animation.getAnimationDuration();
            }
        }
        else {
            stateTime -= delta;
            if(stateTime <= 0) {
                stateTime = 0;
                if (endRunnable != null) {
                    endRunnable.run();
                    endRunnable = null;
                }
            }
        }
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        TextureRegion frame = animation.getKeyFrame(stateTime);
        if(frame != null) {
            batch.setColor(getColor().r, getColor().g, getColor().b, getColor().a * parentAlpha);
            batch.draw(frame, getX(), getY(),
                getWidth(), getHeight());
            batch.setColor(1, 1, 1, 1);
        }
    }

    public void dispose() {
        for(TextureRegion region : animation.getKeyFrames()) {
            region.getTexture().dispose();
        }
    }
}
