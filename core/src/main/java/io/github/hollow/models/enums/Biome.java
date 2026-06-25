package io.github.hollow.models.enums;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import io.github.hollow.Controllers.AudioController;

public enum Biome {
    FORGOTTEN_CROSSROADS("FORGOTTEN CROSSROADS",
        new Texture(Gdx.files.internal("pictures/saves/Forgotten_Crossroads.png")),
        Musics.CROSSROADS),


    CRYSTAL_MINES("CRYSTAL MINES",
        new Texture(Gdx.files.internal("pictures/saves/Crystal_Mines.png")),
        Musics.CROSSROADS),
    ;

    private final String name;
    private final Texture saveSlotBackground;
    private final Musics music;

    Biome(String name, Texture saveSlotBackground, Musics music) {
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

    public Musics getMusic() {
        return music;
    }
}
