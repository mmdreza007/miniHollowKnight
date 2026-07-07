package io.github.hollow.models;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

public class CrystalLaserModel {
    public static final float WARNING_DURATION = 0.5f;

    public static final float TELEGRAPH_DURATION = 0.5f;
    public static final float DAMAGE_DURATION = 0.5f;

    public static final float BEAM_DURATION = TELEGRAPH_DURATION + DAMAGE_DURATION;

    private static final float RANGE = 1600f;
    private static final float BEAM_HEIGHT = 46f;

    private final Vector2 origin;
    private final Vector2 direction;
    private final Vector2 endPoint;
    private final float angleDeg;
    private final int facingDirection;
    private final int damage;
    private float stateTime;

    public CrystalLaserModel(float originX, float originY, float targetX, float targetY, int damage) {
        this.origin = new Vector2(originX, originY);
        this.damage = damage;
        this.stateTime = 0;

        Vector2 dir = new Vector2(targetX - originX, targetY - originY);
        if (dir.isZero()) {
            dir.set(1, 0);
        }
        dir.nor();

        this.direction = dir;
        this.angleDeg = dir.angleDeg();
        this.facingDirection = dir.x >= 0 ? 1 : -1;
        this.endPoint = new Vector2(origin).mulAdd(direction, RANGE);
    }

    public void update(float delta) {
        stateTime += delta;
    }

    public boolean isWarning() {
        return stateTime < WARNING_DURATION;
    }

    public boolean isTelegraphing() {
        return !isWarning() && getBeamStateTime() < TELEGRAPH_DURATION;
    }

    public boolean isDamaging() {
        return !isWarning() && !isTelegraphing();
    }

    public boolean isFinished() {
        return stateTime >= WARNING_DURATION + BEAM_DURATION;
    }

    public float getBeamStateTime() {
        return Math.max(0, stateTime - WARNING_DURATION);
    }

    public Vector2 getOrigin() {
        return origin;
    }

    public Vector2 getDirection() {
        return direction;
    }

    public Vector2 getEndPoint() {
        return endPoint;
    }

    public float getAngleDeg() {
        return angleDeg;
    }

    public int getFacingDirection() {
        return facingDirection;
    }

    public float getStateTime() {
        return stateTime;
    }

    public int getDamage() {
        return damage;
    }

    public float getRange() {
        return RANGE;
    }

    public float getBeamHeight() {
        return BEAM_HEIGHT;
    }

    public boolean overlapsPlayer(Rectangle playerBounds) {
        Vector2 segPoint = new Vector2(origin);
        float rectX = origin.x;
        float rectY = origin.y;

        for (int i = 0; i < 4; i++) {
            rectX = MathUtils.clamp(segPoint.x, playerBounds.x, playerBounds.x + playerBounds.width);
            rectY = MathUtils.clamp(segPoint.y, playerBounds.y, playerBounds.y + playerBounds.height);

            segPoint = closestPointOnSegment(rectX, rectY);
        }

        float dx = segPoint.x - rectX;
        float dy = segPoint.y - rectY;
        float halfHeight = BEAM_HEIGHT / 2f;

        return (dx * dx + dy * dy) <= (halfHeight * halfHeight);
    }

    private Vector2 closestPointOnSegment(float px, float py) {
        float abx = endPoint.x - origin.x;
        float aby = endPoint.y - origin.y;
        float lengthSq = abx * abx + aby * aby;

        float t = lengthSq > 0
            ? ((px - origin.x) * abx + (py - origin.y) * aby) / lengthSq
            : 0;
        t = MathUtils.clamp(t, 0, 1);

        return new Vector2(origin.x + abx * t, origin.y + aby * t);
    }
}
