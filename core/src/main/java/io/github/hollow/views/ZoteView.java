package io.github.hollow.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import io.github.hollow.models.ZoteModel;

public class ZoteView {
    private Animation<TextureRegion> attackAnim;
    private Animation<TextureRegion> fallAnim;
    private Animation<TextureRegion> getUpAnim;
    private Animation<TextureRegion> idleAnim;
    private Animation<TextureRegion> rollAnim;
    private Animation<TextureRegion> talkAnim;
    private Animation<TextureRegion> turnAnim;

    public ZoteView() {
        idleAnim = initAnimation("animations/zote/Idle_%03d.png", 0, 4, 0.1f);
        attackAnim = initAnimation("animations/zote/Attack_%03d.png", 0, 3, 0.08f);
        fallAnim = initAnimation("animations/zote/Fall_%03d.png", 0, 4, 0.1f);
        getUpAnim = initAnimation("animations/zote/Get Up_%03d.png", 0, 3, 0.1f);
        rollAnim = initAnimation("animations/zote/Roll_%03d.png", 0, 2, 0.05f);
        talkAnim = initAnimation("animations/zote/Talk_%03d.png", 0, 4, 0.1f);
        turnAnim = initAnimation("animations/zote/Turn_%03d.png", 0, 1, 0.08f);
    }

    private Animation<TextureRegion> initAnimation(String format, int start, int end, float frameDuration) {
        int frameCount = end - start + 1;
        TextureRegion[] frames = new TextureRegion[frameCount];
        for (int i = start; i <= end; i++) {
            frames[i - start] = new TextureRegion(new Texture(Gdx.files.internal(String.format(format, i))));
        }
        return new Animation<>(frameDuration, frames);
    }

    public void draw(SpriteBatch batch, ZoteModel zote) {
        TextureRegion frame;
        boolean loop = true;

        switch (zote.getCurrentState()) {
            case TALKING:
                frame = talkAnim.getKeyFrame(zote.getStateTime(), true);
                break;
            case ATTACK:
                frame = attackAnim.getKeyFrame(zote.getStateTime(), true);
                break;
            case ROLL:
                frame = rollAnim.getKeyFrame(zote.getStateTime(), true);
                break;
            case FALL:
                frame = fallAnim.getKeyFrame(zote.getStateTime(), false);
                break;
            case GET_UP:
                frame = getUpAnim.getKeyFrame(zote.getStateTime(), false);
                break;
            case TURN:
                frame = turnAnim.getKeyFrame(zote.getStateTime(), false);
                break;
            case IDLE:
            default:
                frame = idleAnim.getKeyFrame(zote.getStateTime(), true);
                break;
        }

        if (zote.getFacingDirection() < 0 && frame.isFlipX())
            frame.flip(true, false);
        else if (zote.getFacingDirection() > 0 && !frame.isFlipX())
            frame.flip(true, false);

        float scale = 1;

        float width = zote.getBounds().width * scale;
        float height = zote.getBounds().height * scale;

        float renderX = zote.getPosition().x - (width - zote.getBounds().width) / 2f;
        float renderY = zote.getPosition().y;

        batch.draw(frame, renderX, renderY, width, height);
    }
}
