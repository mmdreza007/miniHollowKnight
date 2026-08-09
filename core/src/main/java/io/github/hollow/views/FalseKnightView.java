package io.github.hollow.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import io.github.hollow.models.FalseKnightModel;
import io.github.hollow.models.FalseKnightModel.State;

import java.util.ArrayList;
import java.util.List;

public class FalseKnightView {
    private static final float SPRITE_SCALE = 3;

    private static final float WAVE_VISUAL_SIZE = 260f;

    private final Animation<TextureRegion> idleAnimation;
    private final Animation<TextureRegion> turnAnimation;
    private final Animation<TextureRegion> runAnticAnimation;
    private final Animation<TextureRegion> runAnimation;
    private final Animation<TextureRegion> attackAnticAnimation;
    private final Animation<TextureRegion> attackAnimation;
    private final Animation<TextureRegion> attackRecoverAnimation;
    private final Animation<TextureRegion> jumpAnticAnimation;
    private final Animation<TextureRegion> jumpAnimation;
    private final Animation<TextureRegion> jumpAttackAnimation;
    private final Animation<TextureRegion> landAnimation;
    private final Animation<TextureRegion> deathLandAnimation;
    private final Animation<TextureRegion> bodyAnimation;
    private final Animation<TextureRegion> deathHitAnimation;
    private final Animation<TextureRegion> stunRecoverAnimation;
    private final Animation<TextureRegion> deathFallAnimation;
    private final Animation<TextureRegion> waveAnimation;

    private final List<Texture> ownedTextures = new ArrayList<>();

    public FalseKnightView() {
        idleAnimation = load("animations/falseKnight/idle/Idle_%03d.png", 0, 4,
            0.12f);
        turnAnimation = load("animations/falseKnight/turn/Turn_%03d.png", 0, 1,
            0.08f);
        runAnticAnimation = load("animations/falseKnight/runAntic/RunAntic_%03d.png", 0, 1,
            0.08f);
        runAnimation = load("animations/falseKnight/run/Run_%03d.png", 0, 4,
            0.06f);
        attackAnticAnimation = load("animations/falseKnight/attackAntic/AttackAntic_%03d.png", 0, 5,
            0.05f);
        attackAnimation = load("animations/falseKnight/attack/Attack_%03d.png", 0, 2,
            0.07f);
        attackRecoverAnimation = load("animations/falseKnight/attackRecover/AttackRecover_%03d.png", 0,
            4, 0.1f);
        jumpAnticAnimation = load("animations/falseKnight/jumpAntic/JumpAntic_%03d.png", 0, 2,
            0.1f);
        jumpAnimation = load("animations/falseKnight/jump/Jump_%03d.png", 0, 3,
            0.1f);
        jumpAttackAnimation = load("animations/falseKnight/jumpAttack/JumpAttack_%03d.png", 0, 7,
            0.05f);
        landAnimation = load("animations/falseKnight/land/Land_%03d.png", 0, 4,
            0.08f);
        deathLandAnimation = load("animations/falseKnight/deathLand/DeathLand_%03d.png", 0, 10,
            0.1f);
        bodyAnimation = load("animations/falseKnight/body/Body_%03d.png", 0, 4,
            0.3f);
        deathHitAnimation = load("animations/falseKnight/deathHit/DeathHit_%03d.png", 0, 2,
            0.08f);
        stunRecoverAnimation = load("animations/falseKnight/stunRecover/StunRecover_%03d.png", 0, 5,
            0.1f);
        deathFallAnimation = load("animations/falseKnight/deathFall/DeathFall_%03d.png", 0, 2,
            0.1f);
        waveAnimation = load("animations/falseKnight/wave/Shockwave_%03d.png", 0, 7,
            0.05f);
    }

    private Animation<TextureRegion> load(String pathFormat, int start, int end, float frameDuration) {
        int frameCount = end - start + 1;
        TextureRegion[] frames = new TextureRegion[frameCount];

        for (int i = start; i <= end; i++) {
            Texture texture = new Texture(Gdx.files.internal(String.format(pathFormat, i)));
            ownedTextures.add(texture);
            frames[i - start] = new TextureRegion(texture);
        }

        return new Animation<>(frameDuration, frames);
    }

    public void draw(SpriteBatch batch, FalseKnightModel boss) {
        TextureRegion frame;

        if (boss.getState() == State.DEAD) {
            TextureRegion[] frames = deathLandAnimation.getKeyFrames();
            frame = frames[frames.length - 1];
        }
        else {
            Animation<TextureRegion> animation = animationFor(boss.getState());
            boolean looping = isLooping(boss.getState());
            frame = animation.getKeyFrame(boss.getStateTimer(), looping);
        }

        boolean facingRight = boss.getFacingDirection() > 0;
        if (facingRight && !frame.isFlipX()) frame.flip(true, false);
        else if (!facingRight && frame.isFlipX()) frame.flip(true, false);

        Rectangle bounds = boss.getBounds();
        float width = bounds.width * SPRITE_SCALE;
        float height = bounds.height * SPRITE_SCALE;

        float x = bounds.x + bounds.width / 2f - width / 2f;
        float y = bounds.y;

        batch.draw(frame, x, y, width, height);
    }

    public void drawWave(SpriteBatch batch, FalseKnightModel boss) {
        if (!boss.isWaveActive()) return;

        TextureRegion frame = waveAnimation.getKeyFrame(boss.getWaveLifetime(), false);

        boolean facingRight = boss.getWaveDirection() > 0;
        if (facingRight && frame.isFlipX()) frame.flip(true, false);
        else if (!facingRight && !frame.isFlipX()) frame.flip(true, false);

        Rectangle hitbox = boss.getWaveHitbox();

        float width = WAVE_VISUAL_SIZE;
        float height = WAVE_VISUAL_SIZE;

        float x = hitbox.x + hitbox.width / 2f - width / 2f;
        float y = hitbox.y;

        batch.draw(frame, x, y, width, height);
    }

    private Animation<TextureRegion> animationFor(State state) {
        switch (state) {
            case IDLE: return idleAnimation;
            case TURN: return turnAnimation;
            case RUN_ANTIC: return runAnticAnimation;
            case RUN: return runAnimation;
            case ATTACK_ANTIC: return attackAnticAnimation;
            case ATTACK: return attackAnimation;
            case ATTACK_RECOVER: return attackRecoverAnimation;
            case JUMP_ANTIC: return jumpAnticAnimation;
            case JUMP: return jumpAnimation;
            case JUMP_ATTACK: return jumpAttackAnimation;
            case LAND: return landAnimation;
            case STUN_FALL: return deathLandAnimation;
            case BODY: return bodyAnimation;
            case DEATH_HIT: return deathHitAnimation;
            case STUN_RECOVER: return stunRecoverAnimation;
            case DEATH_FALL: return deathFallAnimation;
            case DEATH_LAND: return deathLandAnimation;
            default: return idleAnimation;
        }
    }

    private boolean isLooping(State state) {
        switch (state) {
            case IDLE:
            case RUN:
                return true;
            default:
                return false;
        }
    }

    public void dispose() {
        for (Texture texture : ownedTextures) {
            texture.dispose();
        }
        ownedTextures.clear();
    }
}
