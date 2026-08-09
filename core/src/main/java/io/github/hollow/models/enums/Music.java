package io.github.hollow.models.enums;

import com.badlogic.gdx.Gdx;
import io.github.hollow.Controllers.AudioPlayer;

public enum Music {
    MAIN_MENU_MUSIC(new AudioPlayer(Gdx.audio.newMusic(Gdx.files.internal("music/mainMenuSong.wav")),
        true, false)),
    CROSSROADS(new AudioPlayer(Gdx.audio.newMusic(Gdx.files.internal("music/crossroads.wav")),
        true, false)),
    CITY(new AudioPlayer(Gdx.audio.newMusic(Gdx.files.internal("music/city.mp3")),
        true, false)),

    HERO_DASH(new AudioPlayer(Gdx.audio.newMusic(Gdx.files.internal("music/hero_dash.wav")),
        false, true)),
    HERO_JUMP(new AudioPlayer(Gdx.audio.newMusic(Gdx.files.internal("music/hero_jump.wav")),
        false, true)),
    HERO_DAMAGE(new AudioPlayer(Gdx.audio.newMusic(Gdx.files.internal("music/hero_damage.wav")),
        false, true)),
    HERO_FALLING(new AudioPlayer(Gdx.audio.newMusic(Gdx.files.internal("music/hero_falling.wav")),
        true, true)),
    HERO_MANTIS_CLAW(new AudioPlayer(Gdx.audio.newMusic(Gdx.files.internal("music/hero_mantis_claw.wav")),
        false, true)),
    HERO_WALK_STONE(new AudioPlayer(Gdx.audio.newMusic(Gdx.files.internal("music/hero_walk_footsteps_stone.wav")),
        true, true)),
    HERO_WALL_JUMP(new AudioPlayer(Gdx.audio.newMusic(Gdx.files.internal("music/hero_wall_jump.wav")),
        false, true)),
    HERO_WALL_SLIDE(new AudioPlayer(Gdx.audio.newMusic(Gdx.files.internal("music/hero_wall_slide.wav")),
        true, true)),
    HERO_WINGS(new AudioPlayer(Gdx.audio.newMusic(Gdx.files.internal("music/hero_wings.wav")),
        false,true)),
    HERO_EVADE(new AudioPlayer(Gdx.audio.newMusic(Gdx.files.internal("music/hero_evade.wav")),
        false, true)),
    HERO_DEATH(new AudioPlayer(Gdx.audio.newMusic(Gdx.files.internal("music/hero_death.wav")),
        false, true)),
    HERO_FIREBALL(new AudioPlayer(Gdx.audio.newMusic(Gdx.files.internal("music/hero_fireball.wav")),
        false, true)),
    HERO_SCREAM(new AudioPlayer(Gdx.audio.newMusic(Gdx.files.internal("music/hero_scream_spell.wav")),
        false, true)),
    HERO_SOUL_GAINING(new AudioPlayer(Gdx.audio.newMusic(Gdx.files.internal("music/soul_pickup_1.wav")),
        false, true)),
    HERO_FOCUS_CHARGING(new AudioPlayer(Gdx.audio.newMusic(Gdx.files.internal("music/focus_health_charging.wav")),
        true, true)),
    HERO_FOCUS_HEAL(new AudioPlayer(Gdx.audio.newMusic(Gdx.files.internal("music/focus_health_heal.wav")),
        false, true)),

    BREAKABLE_WALL_HIT1(new AudioPlayer(Gdx.audio.newMusic(Gdx.files.internal("music/breakable_wall_hit_1.wav")),
        false, true)),
    BREAKABLE_WALL_HIT2(new AudioPlayer(Gdx.audio.newMusic(Gdx.files.internal("music/breakable_wall_hit_2.wav")),
        false, true)),
    BREAKABLE_WALL_DEATH(new AudioPlayer(Gdx.audio.newMusic(Gdx.files.internal("music/breakable_wall_death.wav")),
        false, true)),

    MOSQUITO_CHARGE_CHARGE(new AudioPlayer(Gdx.audio.newMusic(
        Gdx.files.internal("music/mosquito_charge_charge.wav")), false, true)),
    MOSQUITO_CHARGE_PREPARE(new AudioPlayer(Gdx.audio.newMusic(
        Gdx.files.internal("music/mosquito_charge_prepare.wav")), false, true)),
    MOSQUITO_FLY_LOOP(new AudioPlayer(Gdx.audio.newMusic(Gdx.files.internal("music/mosquito_fly_loop.wav")),
        true, true)),
    MOSQUITO_WALL_HIT(new AudioPlayer(Gdx.audio.newMusic(Gdx.files.internal("music/mosquito_wall_hit.wav")),
        false, true)),

    ENEMY_DAMAGE(new AudioPlayer(Gdx.audio.newMusic(Gdx.files.internal("music/enemy_damage.wav")),
        false, true)),

    ZOTE_TALK(new AudioPlayer(Gdx.audio.newMusic(Gdx.files.internal("music/Zote.wav")),
        false, true));
    ;

    private final AudioPlayer player;

    Music(AudioPlayer player) {
        this.player = player;
    }

    public AudioPlayer getPlayer() {
        return player;
    }
}
