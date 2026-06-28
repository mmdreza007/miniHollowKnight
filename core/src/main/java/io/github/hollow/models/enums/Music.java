package io.github.hollow.models.enums;

import com.badlogic.gdx.Gdx;
import io.github.hollow.Controllers.AudioPlayer;

public enum Music {
    MAIN_MENU_MUSIC(new AudioPlayer(Gdx.audio.newMusic(Gdx.files.internal("music/mainMenuSong.wav")),
        true, false)),
    CROSSROADS(new AudioPlayer(Gdx.audio.newMusic(Gdx.files.internal("music/crossroads.wav")),
        true, false)),

    HERO_DASH(new AudioPlayer(Gdx.audio.newMusic(Gdx.files.internal("music/hero_dash.wav")),
        false, true)),
    HERO_JUMP(new AudioPlayer(Gdx.audio.newMusic(Gdx.files.internal("music/hero_jump.wav")),
        false, true)),
    HERO_DAMAGE(new AudioPlayer(Gdx.audio.newMusic(Gdx.files.internal("music/hero_damage.wav")),
        false, true)),
    HERO_FALLING(new AudioPlayer(Gdx.audio.newMusic(Gdx.files.internal("music/hero_falling.wav")),
        false, true)),
    HERO_MANTIS_CLAW(new AudioPlayer(Gdx.audio.newMusic(Gdx.files.internal("music/hero_mantis_claw.wav")),
        false, true)),
    HERO_WALK_STONE(new AudioPlayer(Gdx.audio.newMusic(Gdx.files.internal("music/hero_walk_footsteps_stone.wav")),
        false, true)),
    HERO_WALL_JUMP(new AudioPlayer(Gdx.audio.newMusic(Gdx.files.internal("music/hero_wall_jump.wav")),
        false, true)),
    HERO_WALL_SLIDE(new AudioPlayer(Gdx.audio.newMusic(Gdx.files.internal("music/hero_wall_slide.wav")),
        false, true)),
    HERO_WALL_WINGS(new AudioPlayer(Gdx.audio.newMusic(Gdx.files.internal("music/hero_wings.wav")),
        false,true)),
    ;

    private final AudioPlayer player;

    Music(AudioPlayer player) {
        this.player = player;
    }

    public AudioPlayer getPlayer() {
        return player;
    }
}
