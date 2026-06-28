package io.github.hollow.models;

import io.github.hollow.models.enums.Language;
import io.github.hollow.models.enums.Music;

public class AppModel {
    private Save[] saves = new Save[4];

    private float musicVolume;
    private float soundVolume;
    private float masterVolume;
    private Music currentMusic;

    private boolean showAchievement;

    private float brightness = 1f;

    private Language currentLanguage;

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
        return soundVolume * masterVolume;
    }

    public float getMusicVolume() {
        return musicVolume * masterVolume;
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

    }

    public void save() {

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
