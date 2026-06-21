package io.github.hollow.models.enums;

import java.lang.reflect.Array;
import java.util.ArrayList;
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
