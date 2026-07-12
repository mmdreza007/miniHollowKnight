package io.github.hollow.models.enums;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;

public enum Biome {
    FORGOTTEN_CROSSROADS("FORGOTTEN CROSSROADS",
        new Texture(Gdx.files.internal("pictures/saves/Forgotten_Crossroads.png")),
        Music.CROSSROADS, "particles/void_particles.p"),

    CITY_OF_TEARS("CITY OF TEARS",
        new Texture(Gdx.files.internal("pictures/saves/City_of_Tears.png")),
        Music.CITY, "particles/city.p"),
    ;

    private final String name;
    private final Texture saveSlotBackground;
    private final Music music;
    private final String particlePath;

    Biome(String name, Texture saveSlotBackground, Music music, String particlePath) {
        this.name = name;
        this.saveSlotBackground = saveSlotBackground;
        this.music = music;
        this.particlePath = particlePath;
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

    public String getParticlePath() {
        return particlePath;
    }
}
