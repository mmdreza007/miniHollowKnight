package io.github.hollow.models;

import com.badlogic.gdx.Gdx;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.hollow.database.DatabaseManager;
import io.github.hollow.models.enums.Language;
import io.github.hollow.models.enums.Music;

import java.io.File;
import java.io.IOException;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AppModel {
    private Save[] saves = new Save[4];

    private float musicVolume;
    private float soundVolume;
    private float masterVolume;
    private Music currentMusic;

    private boolean showAchievement;

    private float brightness = 1f;

    private Language currentLanguage;

    @JsonIgnore
    private static AppModel instance;

    public AppModel() {
        musicVolume = 1;
        soundVolume = 1;
        masterVolume = 1;

        showAchievement = true;

        currentMusic = Music.MAIN_MENU_MUSIC;
        currentLanguage = Language.ENGLISH;
    }

    public Save[] getSaves() {
        return saves;
    }

    public void setSaves(Save save, int id) {
        saves[id] = save;
    }

    public float getMasterVolume() {
        return masterVolume;
    }

    public boolean isShowAchievement() {
        return showAchievement;
    }

    public void setShowAchievement(boolean showAchievement) {
        this.showAchievement = showAchievement;
    }

    public float getBrightness() {
        return brightness;
    }

    public void setBrightness(float brightness) {
        this.brightness = brightness;
    }

    public void setMusicVolume(float musicVolume) {
        this.musicVolume = musicVolume;
    }

    public void setSoundVolume(float soundVolume) {
        this.soundVolume = soundVolume;
    }

    public void setMasterVolume(float masterVolume) {
        this.masterVolume = masterVolume;
    }

    public float getSoundVolume() {
        return soundVolume;
    }

    public float getMusicVolume() {
        return musicVolume;
    }

    public Language getCurrentLanguage() {
        return currentLanguage;
    }

    public void setCurrentLanguage(Language currentLanguage) {
        this.currentLanguage = currentLanguage;
    }

    public Music getCurrentMusic() {
        return currentMusic;
    }

    public void setCurrentMusic(Music currentMusic) {
        if(this.currentMusic == currentMusic)
            return;
        this.currentMusic.getPlayer().dispose();
        this.currentMusic = currentMusic;
    }

    public void load() {
        AppModel loadedData = DatabaseManager.loadFromDatabase();

        if(loadedData == null) {
            File file = new File("saves.json");
            if (!file.exists()) {
                Gdx.app.error("LOAD", "No database or local JSON file found.");
                return;
            }
            try {
                ObjectMapper mapper = new ObjectMapper();
                loadedData = mapper.readValue(file, AppModel.class);
            } catch (IOException e) {
                Gdx.app.error("LOAD", "Error reading local JSON file: " + e.getMessage());
                return;
            }
        }

        this.musicVolume = loadedData.musicVolume;
        this.soundVolume = loadedData.soundVolume;
        this.masterVolume = loadedData.masterVolume;
        this.currentMusic = loadedData.currentMusic;

        this.showAchievement = loadedData.showAchievement;

        this.brightness = loadedData.brightness;

        this.currentLanguage = loadedData.currentLanguage;

        this.saves = loadedData.saves;
    }

    public void save() {
        try {
            ObjectMapper mapper = new ObjectMapper();
            mapper.writerWithDefaultPrettyPrinter().writeValue(new File("saves.json"), this);
        }
        catch (IOException e) {
            Gdx.app.error("SAVE", "error in saving data " + e.getMessage());
        }

        DatabaseManager.saveToDatabase(this);
    }

    public static AppModel getInstance() {
        if(instance == null)
            instance = new AppModel();
        return instance;
    }

    public void setSave(int i, Save save) {
        saves[i] = save;
    }
}
