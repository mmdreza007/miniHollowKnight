package io.github.hollow.models.enums;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;

public enum Biome {
    FORGOTTEN_CROSSROADS("FORGOTTEN CROSSROADS",
        new Texture(Gdx.files.internal("pictures/saves/Forgotten_Crossroads.png")),
        Music.CROSSROADS),


    CRYSTAL_MINES("CRYSTAL MINES",
        new Texture(Gdx.files.internal("pictures/saves/Crystal_Mines.png")),
        Music.CROSSROADS),
    ;

    private final String name;
    private final Texture saveSlotBackground;
    private final Music music;

    Biome(String name, Texture saveSlotBackground, Music music) {
        this.name = name;
        this.saveSlotBackground = saveSlotBackground;
        this.music = music;
    }

    public Texture getSaveSlotBackground() {
        return saveSlotBackground;
    }

    public String getName() {
        return name;
    }

    public Music getMusic() {
        return music;
    }
}
