package io.github.hollow.models.enums;

import java.util.Arrays;
import java.util.List;

public enum Text {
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
    THEME_BTN("themeBtn", Arrays.asList("THEME:    ", "")),
    DARK_BLUE_TEXT("themeDarkBlue", Arrays.asList("BLUE", "")),
    DARK_GRAY_TEXT("themeDarkGray", Arrays.asList("GRAY", "")),

    VIDEO_OPTIONS_TITLE("videoOptionsTitle", Arrays.asList("VIDEO OPTIONS", "VIDEO")),
    BRIGHTNESS_TEXT("brightnessText", Arrays.asList("BRIGHTNESS", "BRILLO")),

    AUDIO_OPTIONS_TITLE("audioOptionsTitle", Arrays.asList("AUDIO", "AUDIO")),
    MASTER_VOLUME_TEXT("masterVolumeText", Arrays.asList("MASTER VOLUME", "VOLUMEN GLOBAL")),
    MUSIC_VOLUME_TEXT("musicVolumeText", Arrays.asList("MUSIC VOLUME", "VOLUMEN DE MUSICA")),
    SOUND_VOLUME_TEXT("soundVolumeText", Arrays.asList("SOUND VOLUME", "VOLUMEN DE SONIDO")),

    START_GAME_TITLE("startGameTitle", Arrays.asList("SELECT PROFILE", "")),
    NEW_GAME("newGame", Arrays.asList("NEW GAME", "")),
    CLEAR_SAVE("clearSaveBtn", Arrays.asList("CLEAR SAVE", "")),

    CHARMS_TITLE("charmTitle", Arrays.asList("CHARMS", "")),
    EQUIPPED_CHARMS("equippedCharms", Arrays.asList("EQUIPPED CHARMS", "")),
    CHARM_INFO_NAME("charmInfoName", Arrays.asList("SELECT A CHARM", "")),
    NOTCH_NEEDED_TEXT("notchNeededText", Arrays.asList("Notch Needed", "")),

    QUICK_SLASH_NAME("quickSlashName", Arrays.asList("Quick Slash", "")),
    QUICK_SLASH_DESCRIPTION("quickSlashDescription", Arrays.asList("""
        Born from imperfect, discarded nail that have \
        fused together. the nails still long to be wielded.

        Allows the bearer to slash much more rapidly with \
        their nail.""", "")),

    UNBREAKABLE_STRENGTH_NAME("unbreakableStrengthName", Arrays.asList("Unbreakable Strength", "")),
    UNBREAKABLE_STRENGTH_DESCRIPTION("unbreakableStrengthDescription", Arrays.asList("""
        Strengthens the bearer, \
        increasing the damage they deal to enemies with their nail.

        This Charm is unbreakable.""", "")),

    DASHMASTER_NAME("dashmasterName", Arrays.asList("Dashmaster", "")),
    DASHMASTER_DESCRIPTION("dashmasterDescription", Arrays.asList("""
        Bears the likeness of an eccentric bug known \
        only as 'The Dashmaster'.

        The bearer will be able to dash more often. Perfect \
        for those who want to move around as quickly as possible""", "")),

    SOUL_CATCHER_NAME("soulCatcherName", Arrays.asList("Soul Catcher", "")),
    SOUL_CATCHER_DESCRIPTION("soulCatcherDescription", Arrays.asList("""
        Used bt shamans to draw more SOUL from \
        the world around them.

        Increase the amount of SOUL gained when striking an enemy with the nail""", "")),

    VOID_HEART_NAME("voidHeartName", Arrays.asList("Void Heart", "")),
    VOID_HEART_DESCRIPTION("voidHeartDescription", Arrays.asList("""
        An emptiness what was hidden within, now \
        unconstrained. Unifies the void under the bearer's will.

        This charm can be unequipped.""", "")),

    SHARP_SHADOW_NAME("sharpShadowName", Arrays.asList("Sharp Shadow", "")),
    SHARP_SHADOW_DESCRIPTION("sharpShadowDescription", Arrays.asList("""
            Contains a forbidden spell that transform \
            shadow into deadly weapons

            When using Shadow Dash, the bearer's body will sharpen and damage enemies.""", "")),

    HEAVY_BLOW_NAME("heavyBlowName", Arrays.asList("Heavy Blow", "")),
    HEAVY_BLOW_DESCRIPTION("heavyBlowDescription", Arrays.asList("""
        Forward from the nails of fallen warriors.

        Increase the force of the bearer's nail, causing enemies to recoil further when hit.""", "")),

    QUICK_FOCUS_NAME("quickFocusName", Arrays.asList("Quick Focus", "")),
    QUICK_FOCUS_DESCRIPTION("quickFocusDescription", Arrays.asList("""
        A charm containing a crystal lens.

        Increase the speed of focusing SOUL, allowing the bearer to heal damage faster""", "")),

    RESET_BTN("resetBtn", Arrays.asList("RESET", "RESTABLECER")),

    BACK("backBtn", Arrays.asList("BACK", "ATRAS")),
    ;

    private final String id;
    private final List<String> textInLanguage;

    Text(String id, List<String> textInLanguage) {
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
