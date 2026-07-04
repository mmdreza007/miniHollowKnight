package io.github.hollow.Controllers;

import com.badlogic.gdx.audio.Music;
import io.github.hollow.models.AppModel;

public class AudioPlayer {
    private final Music music;
    private final boolean sfx;
    private boolean playing = false;

    public AudioPlayer(Music music, boolean looping, boolean sfx) {
        this.music = music;
        this.sfx = sfx;

        this.music.setLooping(looping);
    }

    public void stop() {
        music.stop();
        playing = false;
    }

    public boolean isPlaying() {
        return playing;
    }

    public boolean isSfx() {
        return sfx;
    }

    public void updateVolume(float value) {
        if (music != null)
            music.setVolume(value);
    }

    public void run() {
        float masterVolume = AppModel.getInstance().getMasterVolume();

        if(sfx)
            music.setVolume(AppModel.getInstance().getSoundVolume() * masterVolume);
        else
            music.setVolume(AppModel.getInstance().getMusicVolume() * masterVolume);

        music.play();
        playing = true;
    }

    public void pause() {
        music.pause();
        playing = false;
    }

    public void dispose() {
        if(music == null)
            return;

        music.stop();
        music.dispose();
    }
}
