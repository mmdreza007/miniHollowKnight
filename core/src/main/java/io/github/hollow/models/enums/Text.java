package io.github.hollow.models.enums;

import java.util.Arrays;
import java.util.List;

public enum Text {
    START_BTN("startBtn", Arrays.asList("START GAME", "INICIAR PARTIDA")),
    OPTIONS_BTN("optionsBtn", Arrays.asList("OPTIONS", "OPCIONES")),
    GUIDE_BTN("guideBtn", Arrays.asList("GUIDE", "GUIA")),
    ACHIEVEMENT_BTN("achievementBtn", Arrays.asList("ACHIEVEMENTS", "LOGROS")),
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
    OFF_TEXT("offText", Arrays.asList("OFF", "DESACTIVADO")),
    THEME_BTN("themeBtn", Arrays.asList("THEME:    ", "TEMA:    ")),
    DARK_BLUE_TEXT("themeDarkBlue", Arrays.asList("BLUE", "AZUL")),
    DARK_GRAY_TEXT("themeDarkGray", Arrays.asList("GRAY", "GRIS")),

    VIDEO_OPTIONS_TITLE("videoOptionsTitle", Arrays.asList("VIDEO OPTIONS", "VIDEO")),
    BRIGHTNESS_TEXT("brightnessText", Arrays.asList("BRIGHTNESS", "BRILLO")),

    AUDIO_OPTIONS_TITLE("audioOptionsTitle", Arrays.asList("AUDIO", "AUDIO")),
    MASTER_VOLUME_TEXT("masterVolumeText", Arrays.asList("MASTER VOLUME", "VOLUMEN GLOBAL")),
    MUSIC_VOLUME_TEXT("musicVolumeText", Arrays.asList("MUSIC VOLUME", "VOLUMEN DE MUSICA")),
    SOUND_VOLUME_TEXT("soundVolumeText", Arrays.asList("SOUND VOLUME", "VOLUMEN DE SONIDO")),

    START_GAME_TITLE("startGameTitle", Arrays.asList("SELECT PROFILE", "SELECCIONAR PERFIL")),
    NEW_GAME("newGame", Arrays.asList("NEW GAME", "NUEVA PARTIDA")),
    CLEAR_SAVE("clearSaveBtn", Arrays.asList("CLEAR SAVE", "BORRAR PARTIDA")),

    CHARMS_TITLE("charmTitle", Arrays.asList("CHARMS", "AMULETOS")),
    EQUIPPED_CHARMS("equippedCharms", Arrays.asList("EQUIPPED CHARMS", "AMULETOS EQUIPADOS")),
    CHARM_INFO_NAME("charmInfoName", Arrays.asList("SELECT A CHARM", "SELECCIONA UN AMULETO")),
    NOTCH_NEEDED_TEXT("notchNeededText", Arrays.asList("Notch Needed", "Muescas Necesarias")),

    QUICK_SLASH_NAME("quickSlashName", Arrays.asList("Quick Slash", "Corte Rapido")),
    QUICK_SLASH_DESCRIPTION("quickSlashDescription", Arrays.asList("""
        Born from imperfect, discarded nail that have \
        fused together. the nails still long to be wielded.

        Allows the bearer to slash much more rapidly with \
        their nail.""", """
        Nace de clavos imperfectos y desechados que se han \
        fusionado entre si. los clavos aun anhelan ser empuñados.

        Permite a quien lo porta asestar tajos mucho mas rapido \
        con su clavo.""")),

    UNBREAKABLE_STRENGTH_NAME("unbreakableStrengthName", Arrays.asList("Unbreakable Strength", "Fuerza Inquebrantable")),
    UNBREAKABLE_STRENGTH_DESCRIPTION("unbreakableStrengthDescription", Arrays.asList("""
        Strengthens the bearer, \
        increasing the damage they deal to enemies with their nail.

        This Charm is unbreakable.""", """
        Fortalece a quien lo porta, \
        aumentando el daño que inflige a los enemigos con su clavo.

        Este amuleto es irrompible.""")),

    DASHMASTER_NAME("dashmasterName", Arrays.asList("Dashmaster", "Maestro del Avance")),
    DASHMASTER_DESCRIPTION("dashmasterDescription", Arrays.asList("""
        Bears the likeness of an eccentric bug known \
        only as 'The Dashmaster'.

        The bearer will be able to dash more often. Perfect \
        for those who want to move around as quickly as possible""", """
        Lleva la semejanza de un insecto excentrico conocido \
        solo como 'El Maestro del Avance'.

        Quien lo porta podra avanzar rapidamente con mas frecuencia. Perfecto \
        para quienes desean moverse lo mas rapido posible""")),

    SOUL_CATCHER_NAME("soulCatcherName", Arrays.asList("Soul Catcher", "Cazador de Almas")),
    SOUL_CATCHER_DESCRIPTION("soulCatcherDescription", Arrays.asList("""
        Used bt shamans to draw more SOUL from \
        the world around them.

        Increase the amount of SOUL gained when striking an enemy with the nail""", """
        Usado por chamanes para extraer mas ALMA \
        del mundo que los rodea.

        Aumenta la cantidad de ALMA obtenida al golpear a un enemigo con el clavo""")),

    VOID_HEART_NAME("voidHeartName", Arrays.asList("Void Heart", "Corazon del Vacio")),
    VOID_HEART_DESCRIPTION("voidHeartDescription", Arrays.asList("""
        An emptiness what was hidden within, now \
        unconstrained. Unifies the void under the bearer's will.

        This charm can be unequipped.""", """
        Un vacio que estaba oculto en su interior, ahora \
        sin restricciones. Unifica el vacio bajo la voluntad de quien lo porta.

        Este amuleto puede desequiparse.""")),

    SHARP_SHADOW_NAME("sharpShadowName", Arrays.asList("Sharp Shadow", "Sombra Afilada")),
    SHARP_SHADOW_DESCRIPTION("sharpShadowDescription", Arrays.asList("""
            Contains a forbidden spell that transform \
            shadow into deadly weapons

            When using Shadow Dash, the bearer's body will sharpen and damage enemies.""", """
            Contiene un hechizo prohibido que transforma \
            la sombra en armas mortales

            Al usar el Avance Sombrio, el cuerpo de quien lo porta se afila y daña a los enemigos.""")),

    HEAVY_BLOW_NAME("heavyBlowName", Arrays.asList("Heavy Blow", "Golpe Pesado")),
    HEAVY_BLOW_DESCRIPTION("heavyBlowDescription", Arrays.asList("""
        Forward from the nails of fallen warriors.

        Increase the force of the bearer's nail, causing enemies to recoil further when hit.""", """
        Forjado a partir de los clavos de guerreros caidos.

        Aumenta la fuerza del clavo de quien lo porta, haciendo que los enemigos retrocedan mas al ser golpeados.""")),

    QUICK_FOCUS_NAME("quickFocusName", Arrays.asList("Quick Focus", "Enfoque Rapido")),
    QUICK_FOCUS_DESCRIPTION("quickFocusDescription", Arrays.asList("""
        A charm containing a crystal lens.

        Increase the speed of focusing SOUL, allowing the bearer to heal damage faster""", """
        Un amuleto que contiene una lente de cristal.

        Aumenta la velocidad al enfocar el ALMA, permitiendo a quien lo porta curar daño mas rapido""")),

    RESET_BTN("resetBtn", Arrays.asList("RESET", "RESTABLECER")),

    BACK("backBtn", Arrays.asList("BACK", "ATRAS")),

    PAUSED_TEXT("pausedText", Arrays.asList("PAUSED", "PAUSADO")),
    RESUME_BTN("resumeBtn", Arrays.asList("RESUME", "REANUDAR")),
    QUIT_TO_MENU_BTN("quitToMenuBtn", Arrays.asList("QUIT TO MENU", "SALIR AL MENU")),

    KEY_LABEL_PREFIX("keyLabelPrefix", Arrays.asList("Key: ", "Tecla: ")),

    GUIDE_TITLE("guideTitle", Arrays.asList("GUIDE", "GUIA")),
    GUIDE_KEY_LABEL("guideKeyLabel", Arrays.asList("KEY: ", "TECLA: ")),
    GUIDE_NO_KEY_LABEL("guideNoKeyLabel", Arrays.asList("MENU ONLY", "SOLO EN MENU")),
    GUIDE_ACTIVATE_HINT("guideActivateHint", Arrays.asList("PRESS CONFIRM TO ACTIVATE", "PULSA CONFIRMAR PARA ACTIVAR")),

    MOVE_LEFT_NAME("moveLeftName", Arrays.asList("Move Left", "Moverse a la Izquierda")),
    MOVE_LEFT_DESCRIPTION("moveLeftDescription", Arrays.asList(
        "A step taken west is still a step taken. Moves the knight along the ground to the left.",
        "Un paso hacia el oeste sigue siendo un paso. Mueve al caballero por el suelo hacia la izquierda.")),

    MOVE_RIGHT_NAME("moveRightName", Arrays.asList("Move Right", "Moverse a la Derecha")),
    MOVE_RIGHT_DESCRIPTION("moveRightDescription", Arrays.asList(
        "The road onward rarely waits. Moves the knight along the ground to the right.",
        "El camino hacia adelante rara vez espera. Mueve al caballero por el suelo hacia la derecha.")),

    JUMP_ABILITY_NAME("jumpAbilityName", Arrays.asList("Jump", "Saltar")),
    JUMP_ABILITY_DESCRIPTION("jumpAbilityDescription", Arrays.asList(
        "A single leap, carried by nothing but resolve. Launches the knight up and over the dangers below.",
        "Un solo salto, sostenido solo por la determinacion. Impulsa al caballero por encima de los peligros de abajo.")),

    DOUBLE_JUMP_NAME("doubleJumpName", Arrays.asList("Monarch Wings", "Alas del Monarca")),
    DOUBLE_JUMP_DESCRIPTION("doubleJumpDescription", Arrays.asList(
        "Wings borrowed from a fallen monarch. Grants a second jump while already airborne.",
        "Alas prestadas de un monarca caido. Otorga un segundo salto mientras aun se esta en el aire.")),

    ATTACK_ABILITY_NAME("attackAbilityName", Arrays.asList("Nail Strike", "Golpe de Clavo")),
    ATTACK_ABILITY_DESCRIPTION("attackAbilityDescription", Arrays.asList(
        "A honed nail, swung with practiced precision. Deals damage to any foe within its short arc.",
        "Un clavo afilado, blandido con precision. Inflige daño a cualquier enemigo dentro de su corto arco.")),

    HEAL_ABILITY_NAME("healAbilityName", Arrays.asList("Focus", "Concentracion")),
    HEAL_ABILITY_DESCRIPTION("healAbilityDescription", Arrays.asList(
        "Gathered SOUL, drawn inward and spent on mending wounds. Hold to restore a mask of health.",
        "SOUL acumulada, atraida hacia adentro y usada para sanar heridas. Manten pulsado para restaurar una mascara de vida.")),

    DASH_ABILITY_NAME("dashAbilityName", Arrays.asList("Mothwing Cloak", "Manto de Ala de Polilla")),
    DASH_ABILITY_DESCRIPTION("dashAbilityDescription", Arrays.asList(
        "A cloak light as moth silk. Propels the knight in a swift dash, briefly outrunning danger.",
        "Un manto ligero como seda de polilla. Impulsa al caballero en un rapido avance, escapando brevemente del peligro.")),

    SHADOW_DASH_NAME("shadowDashName", Arrays.asList("Shade Cloak", "Manto de Sombra")),
    SHADOW_DASH_DESCRIPTION("shadowDashDescription", Arrays.asList(
        "The cloak, remade in shadow and void. Dashes through the air and through any foe caught in its path.",
        "El manto, rehecho en sombra y vacio. Avanza por el aire y a traves de cualquier enemigo en su camino.")),

    SOUL_BALL_NAME("soulBallName", Arrays.asList("Vengeful Spirit", "Espiritu Vengativo")),
    SOUL_BALL_DESCRIPTION("soulBallDescription", Arrays.asList(
        "SOUL given shape and hurled forward as a bolt of spectral energy, striking foes at range.",
        "SOUL con forma, lanzada hacia adelante como un proyectil de energia espectral que golpea enemigos a distancia.")),

    SHADOW_BALL_NAME("shadowBallName", Arrays.asList("Shade Soul", "Alma de Sombra")),
    SHADOW_BALL_DESCRIPTION("shadowBallDescription", Arrays.asList(
        "The Vengeful Spirit steeped in void, grown larger and far more dangerous. Requires a full reserve of SOUL.",
        "El Espiritu Vengativo impregnado de vacio, mas grande y mucho mas peligroso. Requiere la reserva de SOUL al maximo.")),

    SCREAM_NAME("screamName", Arrays.asList("Howling Wraiths", "Espectros Aulladores")),
    SCREAM_DESCRIPTION("screamDescription", Arrays.asList(
        "A cry of SOUL unleashed skyward, summoning wraiths that rise up around the knight. Hold up while casting.",
        "Un grito de SOUL liberado hacia el cielo, invocando espectros que se alzan alrededor del caballero. Manten arriba mientras se lanza.")),

    SHADOW_SCREAM_NAME("shadowScreamName", Arrays.asList("Abyss Shriek", "Chillido del Abismo")),
    SHADOW_SCREAM_DESCRIPTION("shadowScreamDescription", Arrays.asList(
        "The Howling Wraiths given voice by the void itself, tearing through anything nearby. Hold up while casting.",
        "Los Espectros Aulladores con la voz del vacio mismo, desgarrando todo lo cercano. Manten arriba mientras se lanza.")),


    CHEAT_TELEPORT_BOSS_NAME("cheatTeleportBossName", Arrays.asList("Teleport to Boss Room", "Teletransporte a Sala de Jefe")),
    CHEAT_TELEPORT_BOSS_DESCRIPTION("cheatTeleportBossDescription", Arrays.asList(
        "A developer's shortcut through Hollownest's winding halls. Instantly moves the knight to the current boss arena.",
        "Un atajo de desarrollador por los pasillos sinuosos de Hollownest. Mueve al instante al caballero a la arena del jefe actual.")),

    CHEAT_FLY_NAME("cheatFlyName", Arrays.asList("Flying", "Vuelo")),
    CHEAT_FLY_DESCRIPTION("cheatFlyDescription", Arrays.asList(
        "Gravity, politely ignored. Lets the knight drift freely through the air, ignoring pits and platforming hazards.",
        "La gravedad, cortesmente ignorada. Permite al caballero flotar libremente por el aire, ignorando fosos y obstaculos de plataformas.")),

    CHEAT_EMERGENCY_HEAL_NAME("cheatEmergencyHealName", Arrays.asList("Emergency Heal", "Curacion de Emergencia")),
    CHEAT_EMERGENCY_HEAL_DESCRIPTION("cheatEmergencyHealDescription", Arrays.asList(
        "A burst of borrowed vitality. Instantly restores the knight's health to full, no SOUL required.",
        "Un estallido de vitalidad prestada. Restaura al instante la vida del caballero al maximo, sin necesitar SOUL.")),

    CHEAT_FILL_SOUL_NAME("cheatFillSoulName", Arrays.asList("Fulfill Soul Ball", "Llenar Esfera de Alma")),
    CHEAT_FILL_SOUL_DESCRIPTION("cheatFillSoulDescription", Arrays.asList(
        "Fills the SOUL vessel to its brim, ready for spells and healing alike, without a single strike landed.",
        "Llena la vasija de SOUL hasta el borde, lista para hechizos y curacion, sin haber asestado un solo golpe.")),

    CHEAT_GOD_MODE_NAME("cheatGodModeName", Arrays.asList("God Mode", "Modo Dios")),
    CHEAT_GOD_MODE_DESCRIPTION("cheatGodModeDescription", Arrays.asList(
        "Makes the knight immune to all damage. Useful for testing, less useful for bragging rights.",
        "Hace al caballero inmune a todo daño. Util para pruebas, menos util para presumir.")),

    CHEAT_KILL_ALL_NAME("cheatKillAllName", Arrays.asList("Kill All Enemies in Room", "Eliminar Enemigos de la Sala")),
    CHEAT_KILL_ALL_DESCRIPTION("cheatKillAllDescription", Arrays.asList(
        "A silent verdict passed on every foe in the current room. Removes all active enemies at once.",
        "Un veredicto silencioso sobre cada enemigo de la sala actual. Elimina a todos los enemigos activos de una vez.")),

    ACHIEVEMENT_SCREEN_TITLE("achievement.screenTitle", Arrays.asList("ACHIEVEMENTS", "LOGROS")),
    COMPLETION_ACHIEVEMENT_TITLE("achievement.completion.title", Arrays.asList("Completion", "Finalizacion")),
    COMPLETION_ACHIEVEMENT_DESCRIPTION("achievement.completion.description", Arrays.asList("End the game.", "Termina el juego.")),
    SPEEDRUN_ACHIEVEMENT_TITLE("achievement.speedrun.title", Arrays.asList("Speedrun", "Carrera Rapida")),
    SPEEDRUN_ACHIEVEMENT_DESCRIPTION("achievement.speedrun.description", Arrays.asList("End the game in under 3 minutes.", "Termina el juego en menos de 3 minutos.")),
    TRUE_HUNTER_ACHIEVEMENT_TITLE("achievement.trueHunter.title", Arrays.asList("True Hunter", "Autentico Cazador")),
    TRUE_HUNTER_ACHIEVEMENT_DESCRIPTION("achievement.trueHunter.description", Arrays.asList("Kill every enemy type.", "Elimina a todos los tipos de enemigos.")),
    DEFEAT_FALSE_KNIGHT_ACHIEVEMENT_TITLE("achievement.defeatFalseKnight.title", Arrays.asList("Defeat False Knight", "Derrota al Falso Caballero")),
    DEFEAT_FALSE_KNIGHT_ACHIEVEMENT_DESCRIPTION("achievement.defeatFalseKnight.description", Arrays.asList("Defeat the False Knight boss.", "Derrota al jefe Falso Caballero.")),
    BIG_FAN_ACHIEVEMENT_TITLE("achievement.bigFan.title", Arrays.asList("Big Fan", "Gran Admirador")),
    BIG_FAN_ACHIEVEMENT_DESCRIPTION("achievement.bigFan.description", Arrays.asList("Take all of Zote's precepts.", "Recibe todos los preceptos de Zote.")),

    FORGOTTEN_CROSSROADS_NAME("biome.forgottenCrossroads", Arrays.asList("FORGOTTEN CROSSROADS", "CRUCE OLVIDADO")),
    CITY_OF_TEARS_NAME("biome.cityOfTears", Arrays.asList("CITY OF TEARS", "CIUDAD DE LAGRIMAS")),

    BOSS_DEFEATED_TITLE("bossDefeatedTitle", Arrays.asList("BOSS DEFEATED", "JEFE DERROTADO")),
    DEATHS_LABEL("deathsLabel", Arrays.asList("Deaths: ", "Muertes: ")),
    KILLS_LABEL("killsLabel", Arrays.asList("Kills: ", "Bajas: ")),
    TIME_LABEL("timeLabel", Arrays.asList("Time: ", "Tiempo: ")),
    MAIN_MENU_BTN("mainMenuBtn", Arrays.asList("MAIN MENU", "MENU PRINCIPAL")),

    PRESS_ENTER_TEXT("pressEnter", Arrays.asList("[Press Enter]", "[Presiona Enter]")),
    ZOTE_MAIN_DIALOGUE_1("zote.dialogue.main1", Arrays.asList(
        "Curse this miserable kingdom. Its inhabitants are mad, and its roads are ruins.",
        "Maldito sea este miserable reino. Sus habitantes estan locos, y sus caminos son ruinas.")),
    ZOTE_MAIN_DIALOGUE_2("zote.dialogue.main2", Arrays.asList(
        "You there! Do not presume to interfere with a knight of my caliber.",
        "¡Tu, ahi! No te atrevas a interferir con un caballero de mi calibre.")),
    ZOTE_MAIN_DIALOGUE_3("zote.dialogue.main3", Arrays.asList(
        "I am Zote the Mighty! Remember the name.",
        "¡Soy Zote el Poderoso! Recuerda el nombre.")),
    ZOTE_PRECEPT_1("zote.precept1", Arrays.asList(
        "Precept One: 'Always Win Your Battles'. Losing a battle earns you nothing and teaches you nothing. Win your" +
            " battles, or don't engage in them at all!",
        "Precepto Uno: 'Gana Siempre Tus Batallas'. Perder una batalla no te reporta nada y no te enseña nada. ¡Gana" +
            " tus batallas, o no las entables en absoluto!")),
    ZOTE_PRECEPT_2("zote.precept2", Arrays.asList(
        "Precept Two: 'Never Let Them Laugh at You'. Fools laugh at everything, even at their superiors. But beware," +
            " laughter isn't harmless!",
        "Precepto Dos: 'Nunca Dejes Que Se Rian de Ti'. Los tontos se rien de todo, incluso de sus superiores. ¡Pero" +
            " cuidado, la risa no es inofensiva!")),
    ZOTE_PRECEPT_3("zote.precept3", Arrays.asList(
        "Precept Three: 'Always Be Rested'. Taking rest and relaxation is essential to maintaining your peak" +
            " condition.",
        "Precepto Tres: 'Descansa Siempre'. Tomar descanso y relajacion es esencial para mantener tu condicion" +
            " optima.")),
    ZOTE_PRECEPT_4("zote.precept4", Arrays.asList(
        "Precept Four: 'Never Fall In Love'. Love makes a bug soft, and soft bugs die first. Save your heart" +
            " for glory alone.",
        "Precepto Cuatro: 'Nunca Te Enamores'. El amor vuelve blando a un bicho, y los bichos blandos mueren" +
            " primero. Guarda tu corazon solo para la gloria.")),
    ZOTE_PRECEPT_5("zote.precept5", Arrays.asList(
        "Precept Five: 'Always Trust Your Strength'. Doubt is for the weak. The mighty never question their" +
            " own power, only the power of others.",
        "Precepto Cinco: 'Confia Siempre en Tu Fuerza'. La duda es para los debiles. Los poderosos nunca" +
            " cuestionan su propio poder, solo el de los demas.")),
    ZOTE_PRECEPT_6("zote.precept6", Arrays.asList(
        "Precept Six: 'Never Waste A Good Insult'. A sharp word can wound deeper than a nail. Save your best" +
            " insults for those who truly deserve them.",
        "Precepto Seis: 'Nunca Desperdicies Un Buen Insulto'. Una palabra afilada puede herir mas profundo" +
            " que un clavo. Guarda tus mejores insultos para quienes realmente los merecen.")),
    ZOTE_PRECEPT_7("zote.precept7", Arrays.asList(
        "Precept Seven: 'Always Take The Glory'. When a battle is won, the glory belongs to the mightiest bug" +
            " present. Modesty is for lesser warriors.",
        "Precepto Siete: 'Toma Siempre La Gloria'. Cuando se gana una batalla, la gloria pertenece al bicho" +
            " mas poderoso presente. La modestia es para guerreros inferiores.")),
    ZOTE_PRECEPT_8("zote.precept8", Arrays.asList(
        "Precept Eight: 'Never Ask For Help'. Asking for help is an admission of weakness. Struggle alone," +
            " and let others marvel at your suffering.",
        "Precepto Ocho: 'Nunca Pidas Ayuda'. Pedir ayuda es admitir debilidad. Sufre solo, y deja que los" +
            " demas se maravillen con tu sufrimiento.")),
    ZOTE_PRECEPT_9("zote.precept9", Arrays.asList(
        "Precept Nine: 'Always Have The Last Word'. In any argument, the one who speaks last is remembered as" +
            " the winner. Never let a conversation end without your voice upon it.",
        "Precepto Nueve: 'Ten Siempre La Ultima Palabra'. En cualquier discusion, quien habla al final es" +
            " recordado como el ganador. Nunca dejes que una conversacion termine sin tu voz.")),
    ZOTE_PRECEPT_10("zote.precept10", Arrays.asList(
        "Precept Ten: 'Never Underestimate Yourself'. Others will underestimate you plenty. Do not join them" +
            " in this foolishness.",
        "Precepto Diez: 'Nunca Te Subestimes'. Los demas ya te subestimaran bastante. No te unas a esa" +
            " tonteria.")),
    ZOTE_PRECEPT_11("zote.precept11", Arrays.asList(
        "Precept Eleven: 'Always Look Superior'. A confident posture fools friend and foe alike. Stand tall," +
            " even when your legs tremble.",
        "Precepto Once: 'Luce Siempre Superior'. Una postura confiada engaña tanto a amigos como a enemigos." +
            " Mantente erguido, incluso cuando tus piernas tiemblen.")),
    ZOTE_PRECEPT_12("zote.precept12", Arrays.asList(
        "Precept Twelve: 'Never Share Your Nail'. A weapon lent is a weapon lost, and glory shared is glory" +
            " halved.",
        "Precepto Doce: 'Nunca Compartas Tu Clavo'. Un arma prestada es un arma perdida, y la gloria" +
            " compartida es gloria reducida a la mitad.")),
    ZOTE_PRECEPT_13("zote.precept13", Arrays.asList(
        "Precept Thirteen: 'Always Blame Others For Failure'. Failure is never the fault of the mighty." +
            " Somewhere, someone else is always responsible.",
        "Precepto Trece: 'Culpa Siempre a Otros del Fracaso'. El fracaso nunca es culpa de los poderosos. En" +
            " algun lugar, siempre hay otro responsable.")),
    ZOTE_PRECEPT_14("zote.precept14", Arrays.asList(
        "Precept Fourteen: 'Never Trust A Small Bug'. Size deceives. The smallest bugs often hide the" +
            " sharpest schemes.",
        "Precepto Catorce: 'Nunca Confies en un Bicho Pequeño'. El tamaño engaña. Los bichos mas pequeños a" +
            " menudo esconden los planes mas astutos.")),
    ZOTE_PRECEPT_15("zote.precept15", Arrays.asList(
        "Precept Fifteen: 'Always Finish What You Start'. Unless, of course, it proves too difficult. Then it" +
            " was never worth finishing at all.",
        "Precepto Quince: 'Termina Siempre Lo Que Empiezas'. A menos, claro, que resulte demasiado dificil." +
            " Entonces nunca valio la pena terminarlo.")),
    ZOTE_PRECEPT_16("zote.precept16", Arrays.asList(
        "Precept Sixteen: 'Never Admit You Are Lost'. A true warrior is never lost, only exploring with great" +
            " purpose and no particular destination.",
        "Precepto Dieciseis: 'Nunca Admitas Que Estas Perdido'. Un verdadero guerrero nunca esta perdido, solo" +
            " explora con gran proposito y sin destino particular.")),
    ZOTE_PRECEPT_17("zote.precept17", Arrays.asList(
        "Precept Seventeen: 'Always Take Credit'. If a plan succeeds, it was your plan. If it fails, see" +
            " Precept Thirteen.",
        "Precepto Diecisiete: 'Toma Siempre El Credito'. Si un plan tiene exito, fue tu plan. Si fracasa, ve" +
            " el Precepto Trece.")),
    ZOTE_PRECEPT_18("zote.precept18", Arrays.asList(
        "Precept Eighteen: 'Never Fear The Dark'. The dark fears nothing because it has no eyes to see the" +
            " mighty within it. Let it learn.",
        "Precepto Dieciocho: 'Nunca Temas a la Oscuridad'. La oscuridad no teme nada porque no tiene ojos para" +
            " ver al poderoso que hay en ella. Que aprenda.")),
    ZOTE_PRECEPT_19("zote.precept19", Arrays.asList(
        "Precept Nineteen: 'Always Speak Loudly'. A loud voice carries authority, even when the words carry" +
            " none.",
        "Precepto Diecinueve: 'Habla Siempre Fuerte'. Una voz fuerte transmite autoridad, incluso cuando las" +
            " palabras no la tienen.")),
    ZOTE_PRECEPT_20("zote.precept20", Arrays.asList(
        "Precept Twenty: 'Never Doubt Your Own Legend'. Legends are written by the mighty, about the mighty," +
            " for the mighty. Doubt nothing you have said about yourself.",
        "Precepto Veinte: 'Nunca Dudes de Tu Propia Leyenda'. Las leyendas son escritas por los poderosos," +
            " sobre los poderosos, para los poderosos. No dudes de nada que hayas dicho sobre ti mismo.")),
    ZOTE_PRECEPT_21("zote.precept21", Arrays.asList(
        "Precept Twenty-One: 'Always Carry A Spare Nail'. A broken weapon is no excuse for a broken warrior.",
        "Precepto Veintiuno: 'Lleva Siempre Un Clavo de Repuesto'. Un arma rota no es excusa para un guerrero" +
            " roto.")),
    ZOTE_PRECEPT_22("zote.precept22", Arrays.asList(
        "Precept Twenty-Two: 'Never Trust Someone Who Smiles Too Much'. A grin that wide is hiding something," +
            " likely a plot against your greatness.",
        "Precepto Veintidos: 'Nunca Confies en Quien Sonrie Demasiado'. Una sonrisa tan amplia esconde algo," +
            " probablemente un complot contra tu grandeza.")),
    ZOTE_PRECEPT_23("zote.precept23", Arrays.asList(
        "Precept Twenty-Three: 'Always Walk With Purpose'. Even when wandering aimlessly, walk as though the" +
            " fate of the kingdom depends on your next step.",
        "Precepto Veintitres: 'Camina Siempre Con Proposito'. Incluso cuando deambules sin rumbo, camina como" +
            " si el destino del reino dependiera de tu proximo paso.")),
    ZOTE_PRECEPT_24("zote.precept24", Arrays.asList(
        "Precept Twenty-Four: 'Never Let A Grub Distract You'. The small and helpless are beneath your" +
            " concern, no matter how they cry out.",
        "Precepto Veinticuatro: 'Nunca Dejes Que Una Larva Te Distraiga'. Los pequeños e indefensos estan por" +
            " debajo de tu atencion, sin importar cuanto clamen.")),
    ZOTE_PRECEPT_25("zote.precept25", Arrays.asList(
        "Precept Twenty-Five: 'Always Claim The Best Reward'. The mighty deserve the finest spoils. Let the" +
            " others fight over what remains.",
        "Precepto Veinticinco: 'Reclama Siempre La Mejor Recompensa'. Los poderosos merecen el mejor botin." +
            " Que los demas peleen por lo que queda.")),
    ZOTE_PRECEPT_26("zote.precept26", Arrays.asList(
        "Precept Twenty-Six: 'Never Trust A Map'. Paper cannot know the road as well as instinct and stubborn" +
            " pride.",
        "Precepto Veintiseis: 'Nunca Confies en un Mapa'. El papel no puede conocer el camino tan bien como el" +
            " instinto y el orgullo terco.")),
    ZOTE_PRECEPT_27("zote.precept27", Arrays.asList(
        "Precept Twenty-Seven: 'Always Be The Hero Of The Story'. Every tale worth telling has a hero. Make" +
            " certain it is always you.",
        "Precepto Veintisiete: 'Se Siempre El Heroe de la Historia'. Toda historia que vale la pena contar" +
            " tiene un heroe. Asegurate de que siempre seas tu.")),
    ZOTE_PRECEPT_28("zote.precept28", Arrays.asList(
        "Precept Twenty-Eight: 'Never Retreat, Only Reposition'. A strategic withdrawal at great speed is not" +
            " fleeing. It is tactics.",
        "Precepto Veintiocho: 'Nunca Te Retires, Solo Reposiciona'. Una retirada estrategica a gran velocidad" +
            " no es huir. Es tactica.")),
    ZOTE_PRECEPT_29("zote.precept29", Arrays.asList(
        "Precept Twenty-Nine: 'Always Have A Witty Comeback'. Silence in the face of mockery is defeat." +
            " Prepare your words before you need them.",
        "Precepto Veintinueve: 'Ten Siempre Una Respuesta Ingeniosa'. El silencio ante la burla es derrota." +
            " Prepara tus palabras antes de necesitarlas.")),
    ZOTE_PRECEPT_30("zote.precept30", Arrays.asList(
        "Precept Thirty: 'Never Trust A Deal That Sounds Too Good'. Unless it benefits you greatly, in which" +
            " case, trust it completely.",
        "Precepto Treinta: 'Nunca Confies en un Trato Demasiado Bueno'. A menos que te beneficie enormemente," +
            " en cuyo caso, confia en el por completo.")),
    ZOTE_PRECEPT_31("zote.precept31", Arrays.asList(
        "Precept Thirty-One: 'Always Look Your Enemy In The Eye'. It unnerves them, and besides, a mighty" +
            " warrior fears no gaze but his own reflection.",
        "Precepto Treinta y Uno: 'Mira Siempre a Los Ojos a Tu Enemigo'. Los desconcierta, y ademas, un" +
            " guerrero poderoso no teme ninguna mirada salvo su propio reflejo.")),
    ZOTE_PRECEPT_32("zote.precept32", Arrays.asList(
        "Precept Thirty-Two: 'Never Let Silence Win An Argument'. If you have run out of points, simply speak" +
            " louder and faster.",
        "Precepto Treinta y Dos: 'Nunca Dejes Que El Silencio Gane Una Discusion'. Si te quedas sin" +
            " argumentos, simplemente habla mas fuerte y mas rapido.")),
    ZOTE_PRECEPT_33("zote.precept33", Arrays.asList(
        "Precept Thirty-Three: 'Always Finish Your Meal'. A warrior fights on an empty stomach only when" +
            " there is no meal left to finish.",
        "Precepto Treinta y Tres: 'Termina Siempre Tu Comida'. Un guerrero lucha con el estomago vacio solo" +
            " cuando ya no queda comida por terminar.")),
    ZOTE_PRECEPT_34("zote.precept34", Arrays.asList(
        "Precept Thirty-Four: 'Never Trust A Bug Who Doesn't Fight'. A bug with no fight in them has no honor" +
            " to speak of.",
        "Precepto Treinta y Cuatro: 'Nunca Confies en un Bicho Que No Pelea'. Un bicho sin ganas de pelear no" +
            " tiene honor del que hablar.")),
    ZOTE_PRECEPT_35("zote.precept35", Arrays.asList(
        "Precept Thirty-Five: 'Always Keep Your Boasts Consistent'. Should your story change with each" +
            " telling, write down the better version and use it forever after.",
        "Precepto Treinta y Cinco: 'Manten Siempre Tus Alardes Consistentes'. Si tu historia cambia cada vez" +
            " que la cuentas, anota la mejor version y usala para siempre.")),
    ZOTE_PRECEPT_36("zote.precept36", Arrays.asList(
        "Precept Thirty-Six: 'Never Show Weakness, Even When Hurt'. A wound is merely a mark of glory, not to" +
            " be acknowledged until the battle is won and the audience is watching.",
        "Precepto Treinta y Seis: 'Nunca Muestres Debilidad, Ni Siquiera Herido'. Una herida es solo una marca" +
            " de gloria, y no debe reconocerse hasta que la batalla se gane y el publico este mirando.")),
    ZOTE_PRECEPT_37("zote.precept37", Arrays.asList(
        "Precept Thirty-Seven: 'Always Name Your Weapon'. A nameless nail is a nail without destiny.",
        "Precepto Treinta y Siete: 'Nombra Siempre Tu Arma'. Un clavo sin nombre es un clavo sin destino.")),
    ZOTE_PRECEPT_38("zote.precept38", Arrays.asList(
        "Precept Thirty-Eight: 'Never Let A Rival Outshine You'. If another bug's tale grows too grand, it is" +
            " time to tell a grander one of your own.",
        "Precepto Treinta y Ocho: 'Nunca Dejes Que Un Rival Te Opaque'. Si la historia de otro bicho se vuelve" +
            " demasiado grande, es hora de contar una aun mas grande sobre ti mismo.")),
    ZOTE_PRECEPT_39("zote.precept39", Arrays.asList(
        "Precept Thirty-Nine: 'Always Rest Before A Big Battle'. Unless glory calls sooner, in which case," +
            " rest can wait for the songs written about you.",
        "Precepto Treinta y Nueve: 'Descansa Siempre Antes de Una Gran Batalla'. A menos que la gloria llame" +
            " antes, en cuyo caso, el descanso puede esperar hasta las canciones que se escriban sobre ti.")),
    ZOTE_PRECEPT_40("zote.precept40", Arrays.asList(
        "Precept Forty: 'Never Trust The Weather'. Rain, wind, and fog all conspire against the mighty. Curse" +
            " them and continue onward.",
        "Precepto Cuarenta: 'Nunca Confies en el Clima'. La lluvia, el viento y la niebla conspiran contra los" +
            " poderosos. Maldicelos y sigue adelante.")),
    ZOTE_PRECEPT_41("zote.precept41", Arrays.asList(
        "Precept Forty-One: 'Always Prepare An Exit Speech'. Should a battle turn poorly, a well-worded" +
            " retreat sounds far more heroic than a scream.",
        "Precepto Cuarenta y Uno: 'Prepara Siempre Un Discurso de Salida'. Si una batalla se pone mal, una" +
            " retirada bien narrada suena mucho mas heroica que un grito.")),
    ZOTE_PRECEPT_42("zote.precept42", Arrays.asList(
        "Precept Forty-Two: 'Never Let A Small Wound Slow You'. A scratch is nothing to a warrior of true" +
            " mettle, unless it stings, in which case, complain loudly.",
        "Precepto Cuarenta y Dos: 'Nunca Dejes Que Una Pequeña Herida Te Frene'. Un rasguño no es nada para un" +
            " guerrero de verdadero temple, a menos que arda, en cuyo caso, quejate en voz alta.")),
    ZOTE_PRECEPT_43("zote.precept43", Arrays.asList(
        "Precept Forty-Three: 'Always Practice Your Battle Cry'. A weak cry invites a weak battle. Roar as" +
            " though the kingdom itself might hear you.",
        "Precepto Cuarenta y Tres: 'Practica Siempre Tu Grito de Batalla'. Un grito debil invita a una batalla" +
            " debil. Ruge como si el reino entero pudiera escucharte.")),
    ZOTE_PRECEPT_44("zote.precept44", Arrays.asList(
        "Precept Forty-Four: 'Never Trust A Quiet Room'. Silence often hides an ambush, or worse, an audience" +
            " unimpressed by your entrance.",
        "Precepto Cuarenta y Cuatro: 'Nunca Confies en Una Habitacion Silenciosa'. El silencio a menudo" +
            " esconde una emboscada, o algo peor, un publico poco impresionado por tu entrada.")),
    ZOTE_PRECEPT_45("zote.precept45", Arrays.asList(
        "Precept Forty-Five: 'Always Keep Moving Forward'. Even lost and directionless, forward motion looks" +
            " far more heroic than standing still.",
        "Precepto Cuarenta y Cinco: 'Sigue Siempre Avanzando'. Incluso perdido y sin rumbo, avanzar se ve" +
            " mucho mas heroico que quedarse quieto.")),
    ZOTE_PRECEPT_46("zote.precept46", Arrays.asList(
        "Precept Forty-Six: 'Never Let Doubt Creep In'. Doubt is a parasite that feeds on the weak-willed." +
            " Starve it with boasting.",
        "Precepto Cuarenta y Seis: 'Nunca Dejes Que La Duda Se Filtre'. La duda es un parasito que se alimenta" +
            " de los debiles de voluntad. Matala de hambre con jactancia.")),
    ZOTE_PRECEPT_47("zote.precept47", Arrays.asList(
        "Precept Forty-Seven: 'Always Remember Your Own Name'. A warrior who forgets his own greatness has" +
            " forgotten everything worth remembering.",
        "Precepto Cuarenta y Siete: 'Recuerda Siempre Tu Propio Nombre'. Un guerrero que olvida su propia" +
            " grandeza ha olvidado todo lo que vale la pena recordar.")),
    ZOTE_PRECEPT_48("zote.precept48", Arrays.asList(
        "Precept Forty-Eight: 'Never Trust A Bug Who Asks Too Many Questions'. Questions are the tool of the" +
            " suspicious and the scheming. Answer none of them fully.",
        "Precepto Cuarenta y Ocho: 'Nunca Confies en un Bicho Que Hace Demasiadas Preguntas'. Las preguntas" +
            " son herramienta de los sospechosos y los astutos. No respondas ninguna por completo.")),
    ZOTE_PRECEPT_49("zote.precept49", Arrays.asList(
        "Precept Forty-Nine: 'Always Stand Tall, Even When Small'. Height matters little when the will to" +
            " conquer looms larger than any bug.",
        "Precepto Cuarenta y Nueve: 'Mantente Siempre Erguido, Incluso Siendo Pequeño'. La altura importa poco" +
            " cuando la voluntad de conquistar es mas grande que cualquier bicho.")),
    ZOTE_PRECEPT_50("zote.precept50", Arrays.asList(
        "Precept Fifty: 'Never Let Fear Choose Your Path'. Fear whispers caution. Ignore it, and let pride" +
            " choose the road instead.",
        "Precepto Cincuenta: 'Nunca Dejes Que El Miedo Elija Tu Camino'. El miedo susurra cautela. Ignoralo, y" +
            " deja que el orgullo elija el camino en su lugar.")),
    ZOTE_PRECEPT_51("zote.precept51", Arrays.asList(
        "Precept Fifty-One: 'Always Trust Your Instincts'. Even when they are wrong, for a mighty warrior" +
            " blames the instinct, never himself.",
        "Precepto Cincuenta y Uno: 'Confia Siempre en Tus Instintos'. Incluso cuando se equivocan, pues un" +
            " guerrero poderoso culpa al instinto, nunca a si mismo.")),
    ZOTE_PRECEPT_52("zote.precept52", Arrays.asList(
        "Precept Fifty-Two: 'Never Give Up A Grudge'. A grudge well kept is a fire that warms the coldest" +
            " nights of defeat.",
        "Precepto Cincuenta y Dos: 'Nunca Abandones Un Rencor'. Un rencor bien guardado es un fuego que" +
            " calienta las noches mas frias de la derrota.")),
    ZOTE_PRECEPT_53("zote.precept53", Arrays.asList(
        "Precept Fifty-Three: 'Always Save The Best Insult For Last'. An argument won without a final," +
            " crushing remark is barely a victory at all.",
        "Precepto Cincuenta y Tres: 'Guarda Siempre El Mejor Insulto Para El Final'. Una discusion ganada sin" +
            " un comentario final y contundente apenas es una victoria.")),
    ZOTE_PRECEPT_54("zote.precept54", Arrays.asList(
        "Precept Fifty-Four: 'Never Trust A Map Drawn By A Stranger'. A stranger's map leads only to a" +
            " stranger's glory, never your own.",
        "Precepto Cincuenta y Cuatro: 'Nunca Confies en un Mapa Dibujado Por Un Desconocido'. El mapa de un" +
            " desconocido solo lleva a la gloria de ese desconocido, nunca a la tuya.")),
    ZOTE_PRECEPT_55("zote.precept55", Arrays.asList(
        "Precept Fifty-Five: 'Always Finish Your Story With A Victory'. Should the truth end poorly, simply" +
            " stop the tale before that part and begin a new one.",
        "Precepto Cincuenta y Cinco: 'Termina Siempre Tu Historia Con Una Victoria'. Si la verdad termina mal," +
            " simplemente detente antes de esa parte y comienza una nueva historia.")),
    ZOTE_PRECEPT_56("zote.precept56", Arrays.asList(
        "Precept Fifty-Six: 'Never Let Them See You Sweat'. Composure is the mark of the mighty. Sweat only" +
            " where none can witness it.",
        "Precepto Cincuenta y Seis: 'Nunca Dejes Que Te Vean Sudar'. La compostura es la marca de los" +
            " poderosos. Suda solo donde nadie pueda verlo.")),
    ZOTE_PRECEPT_57("zote.precept57", Arrays.asList(
        "Precept Fifty-Seven: 'Always Be Ready For Glory'. Glory arrives without warning, and only the" +
            " prepared warrior is remembered for meeting it.",
        "Precepto Cincuenta y Siete: 'Esta Siempre Listo Para La Gloria'. La gloria llega sin aviso, y solo el" +
            " guerrero preparado es recordado por recibirla.")),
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
