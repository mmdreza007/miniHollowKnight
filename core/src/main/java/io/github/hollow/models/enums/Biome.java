package io.github.hollow.models.enums;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import io.github.hollow.Controllers.LanguageController;

public enum Biome {
    FORGOTTEN_CROSSROADS("biome.forgottenCrossroads",
        new Texture(Gdx.files.internal("pictures/saves/Forgotten_Crossroads.png")),
        Music.CROSSROADS, "particles/void_particles.p"),

    CITY_OF_TEARS("biome.cityOfTears",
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
        return LanguageController.getText(name);
    }

    public Music getMusic() {
        return music;
    }

    public String getParticlePath() {
        return particlePath;
    }
}
