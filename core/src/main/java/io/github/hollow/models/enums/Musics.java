package io.github.hollow.models.enums;

import com.badlogic.gdx.Gdx;
import io.github.hollow.Controllers.AudioPlayer;

public enum Musics {
    MAIN_MENU_MUSIC(new AudioPlayer(Gdx.audio.newMusic(Gdx.files.internal("music/mainMenuSong.wav")),
        true, false)),
    CROSSROADS(new AudioPlayer(Gdx.audio.newMusic(Gdx.files.internal("music/crossroads.wav")),
        true, false)),
    ;

    private final AudioPlayer player;

    Musics(AudioPlayer player) {
        this.player = player;
    }

    public AudioPlayer getPlayer() {
        return player;
    }
}
