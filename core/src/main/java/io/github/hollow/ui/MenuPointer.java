package io.github.hollow.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import jdk.jfr.Frequency;

public class MenuPointer extends Actor {
    private final Animation<TextureRegion> animation;
    private float stateTime;
    private boolean flipX = false;

    private int playState = 0;

    public MenuPointer(String path, int frameCnt, float frameDuration) {
        TextureRegion[] frames = new TextureRegion[frameCnt];

        for (int i = 0; i < frameCnt; i++) {
            String fileName = String.format("%s/pointer_%02d.png", path, i+1);
            Texture texture = new Texture(Gdx.files.internal(fileName));
            frames[i] = new TextureRegion(texture);
        }

        animation = new Animation<>(frameDuration, frames);
        stateTime = 0f;
    }

    public void setFlipX(boolean flipX) {
        this.flipX = flipX;
    }

    public void animateIn() {
        if(playState != 1 && playState != 2) {
            playState = 1;
            stateTime = 0f;
        }
    }

    public void animateOut() {
        if(playState != 3 && playState != 0) {
            playState = 3;
            stateTime = animation.getAnimationDuration();
        }
    }

    @Override
    public void act(float delta) {
        super.act(delta);

        if(playState == 1) {
            stateTime += delta;
            if(animation.isAnimationFinished(stateTime)) {
                playState = 2;
                stateTime = animation.getAnimationDuration();
            }
        }
        else if(playState == 3) {
            stateTime -= delta;
            if(stateTime <= 0f) {
                playState = 0;
                stateTime = 0f;
            }
        }
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        if (!isHidden()) {
            TextureRegion frame = animation.getKeyFrame(stateTime);

            if (frame != null) {
                boolean isFlipped = frame.isFlipX();
                if (flipX != isFlipped)
                    frame.flip(true, false);

                batch.draw(frame, getX(), getY(), getWidth(), getHeight());

                if (flipX != isFlipped)
                    frame.flip(true, false);
            }
        }
    }

    public boolean isHidden() {
        return playState == 0;
    }

    public void dispose() {
        for(TextureRegion region : animation.getKeyFrames()) {
            region.getTexture().dispose();
        }
    }
}
