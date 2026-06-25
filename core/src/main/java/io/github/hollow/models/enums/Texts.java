package io.github.hollow.models.enums;

import java.util.Arrays;
import java.util.List;

public enum Texts {
    // Main Menu Buttons
    START_BTN("startBtn", Arrays.asList("START GAME", "INICIAR PARTIDA")),
    OPTIONS_BTN("optionsBtn", Arrays.asList("OPTIONS", "OPCIONES")),
    GUIDE_BTN("guideBtn", Arrays.asList("GUIDE", "GUIA")),
    ACHIEVEMENT_BTN("achievementsBtn", Arrays.asList("ACHIEVEMENTS", "LOGROS")),
    QUIT_BTN("quitBtn", Arrays.asList("QUIT GAME", "SALIR DEL JUEGO")),

    OPTIONS_TITLE("optionsTitle", Arrays.asList("OPTIONS", "OPCIONES")),
    GAME_OPTIONS_BTN("gameOptionsBtn", Arrays.asList("GAME", "OPCIONES DE JUEGO")),
    AUDIO_OPTIONS_BTN("audioOptionsBtn", Arrays.asList("AUDIO", "AUDIO")),
    VIDEO_OPTIONS_BTN("videoOptionsBtn", Arrays.asList("VIDEO", "VIDEO")),
    KEYBOARD_OPTIONS_BTN("keyboardOptionsBtn", Arrays.asList("KEYBOARD", "TECLADO")),

    KEYBOARD_OPTIONS_TITLE("keyboardTitle", Arrays.asList("KEYBOARD", "TECLADO")),
    UP_KEY("upKey", Arrays.asList("UP", "ARRIBA")),
    DOWN_KEY("downKey", Arrays.asList("DOWN", "ABAJO")),
    JUMP_KEY("jumpKey", Arrays.asList("JUMP", "SALTAR")),
    SUPER_DASH_KEY("superDashKey", Arrays.asList("SUPER DASH", "SUPERVANCE RAPIDO")),
    DREAM_NAIL_KEY("dreamNailKey", Arrays.asList("DREAM NAIL", "AGUIJON ONIRICO")),
    QUICK_CAST_KEY("quickCastKey", Arrays.asList("QUICK CAST", "HECHIZO RAPIDO")),
    LEFT_KEY("leftKey", Arrays.asList("LEFT", "IZQUIERDA")),
    RIGHT_KEY("rightKey", Arrays.asList("RIGHT", "DERECHA")),
    ATTACK_KEY("attackKey", Arrays.asList("ATTACK", "ATACAR")),
    DASH_KEY("dashKey", Arrays.asList("DASH", "AVANCE RAPIDO")),
    FOCUS_CAST_KEY("focusCastKey", Arrays.asList("FOCUS / CAST", "LANZAR HECHIZOS")),
    INVENTORY_KEY("inventoryKey", Arrays.asList("INVENTORY", "INVENTORIO")),
    UNMAPPED_KEY("unmapped", Arrays.asList("Unmapped", "No Asignado")),

    GAME_OPTIONS_TITLE("gameOptionsTitle", Arrays.asList("GAME OPTIONS", "OPCIONES DE JUEGO")),
    LANGUAGE_BTN("languageBtn", Arrays.asList("LANGUAGE:    ", "IDIOMA:    ")),
    SHOW_ACHIEVEMENTS_BTN("showAchievementBtn", Arrays.asList("SHOW ACHIEVEMENTS:    ", "MOSTRAR LOGROS:    ")),
    ON_TEXT("onText", Arrays.asList("ON", "ACTIVADO")),
    OFF_TEXT("offText", Arrays.asList("OFF", "DESACTIVATO")),

    VIDEO_OPTIONS_TITLE("videoOptionsTitle", Arrays.asList("VIDEO OPTIONS", "VIDEO")),
    BRIGHTNESS_TEXT("brightnessText", Arrays.asList("BRIGHTNESS", "BRILLO")),

    AUDIO_OPTIONS_TITLE("audioOptionsTitle", Arrays.asList("AUDIO", "AUDIO")),
    MASTER_VOLUME_TEXT("masterVolumeText", Arrays.asList("MASTER VOLUME", "VOLUMEN GLOBAL")),
    MUSIC_VOLUME_TEXT("musicVolumeText", Arrays.asList("MUSIC VOLUME", "VOLUMEN DE MUSICA")),
    SOUND_VOLUME_TEXT("soundVolumeText", Arrays.asList("SOUND VOLUME", "VOLUMEN DE SONIDO")),

    START_GAME_TITLE("startGameTitle", Arrays.asList("SELECT PROFILE", "")),
    NEW_GAME("newGame", Arrays.asList("NEW GAME", "")),
    CLEAR_SAVE("clearSaveBtn", Arrays.asList("CLEAR SAVE", "")),

    RESET_BTN("resetBtn", Arrays.asList("RESET", "RESTABLECER")),

    BACK("backBtn", Arrays.asList("BACK", "ATRAS")),
    ;

    private final String id;
    private final List<String> textInLanguage;

    Texts(String id, List<String> textInLanguage) {
        this.id = id;
        this.textInLanguage = textInLanguage;
    }

    public String getId() {
        return id;
    }

    public String getTextInLanguage(int languageId) {
        return textInLanguage.get(languageId);
    }
}
