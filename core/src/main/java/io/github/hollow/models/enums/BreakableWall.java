package io.github.hollow.models.enums;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

public enum BreakableWall {
    CROSSROADS_ROOM0("CrossRoadRoom0breakableWall0", 0,
        new TextureRegion(new Texture(Gdx.files.internal("map/assets/crossroad/walls/breakableWall00.png")))),
    ;

    private final String name;
    private final int id;
    private final TextureRegion textureRegion;

    BreakableWall(String name, int id, TextureRegion textureRegion) {
        this.name = name;
        this.id = id;
        this.textureRegion = textureRegion;
    }

    public String getName() {
        return name;
    }

    public int getId() {
        return id;
    }

    public TextureRegion getTextureRegion() {
        return textureRegion;
    }

    public static BreakableWall getBreakableWallWith(String name) {
        for(BreakableWall breakableWall : values()) {
            if(breakableWall.getName().equals(name))
                return breakableWall;
        }
        return null;
    }
}
