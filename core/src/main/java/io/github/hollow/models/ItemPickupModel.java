package io.github.hollow.models;

import com.badlogic.gdx.math.Circle;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import io.github.hollow.models.enums.Charm;

public class ItemPickupModel {
    private static final float RADIUS = 20;
    private static final float INTERACT_PADDING = 15;

    private final Vector2 position;
    private final Charm charm;
    private final Rectangle bounds;
    private final Rectangle interactBounds;

    public ItemPickupModel(float x, float y, Charm charm) {
        position = new Vector2(x, y);
        this.charm = charm;
        bounds = new Rectangle(x - RADIUS, y - RADIUS, 2 * RADIUS, 2 * RADIUS);
        interactBounds = new Rectangle(bounds.x - INTERACT_PADDING, bounds.y - INTERACT_PADDING,
            bounds.width + 2 * INTERACT_PADDING, bounds.height + 2 * INTERACT_PADDING);
    }

    public Vector2 getPosition() {
        return position;
    }

    public Charm getCharm() {
        return charm;
    }

    public Rectangle getBounds() {
        return bounds;
    }

    public Rectangle getInteractBounds() {
        return interactBounds;
    }

    public static float getRadius() {
        return RADIUS;
    }
}
