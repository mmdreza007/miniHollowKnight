package io.github.hollow.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Preferences;
import io.github.hollow.Controllers.LanguageController;

public class KeybindManager {
    private static final String PREF_NAME = "gameKeybinds";
    private static Preferences preferences;

    public static int MOVE_UP = Input.Keys.UP;
    public static boolean MOVE_UP_IS_MOUSE = false;

    public static int MOVE_DOWN = Input.Keys.DOWN;
    public static boolean MOVE_DOWN_IS_MOUSE = false;

    public static int MOVE_LEFT = Input.Keys.LEFT;
    public static boolean MOVE_LEFT_IS_MOUSE = false;

    public static int MOVE_RIGHT = Input.Keys.RIGHT;
    public static boolean MOVE_RIGHT_IS_MOUSE = false;

    public static int JUMP = Input.Keys.Z;
    public static boolean JUMP_IS_MOUSE = false;

    public static int ATTACK = Input.Keys.X;
    public static boolean ATTACK_IS_MOUSE = false;

    public static int SUPER_DASH = Input.Keys.S;
    public static boolean SUPER_DASH_IS_MOUSE = false;

    public static int DASH = Input.Keys.C;
    public static boolean DASH_IS_MOUSE = false;

    public static int DREAM_NAIL = Input.Keys.D;
    public static boolean DREAM_NAIL_IS_MOUSE = false;

    public static int FOCUS_CAST = Input.Keys.A;
    public static boolean FOCUS_CAST_IS_MOUSE = false;

    public static int QUICK_CAST = Input.Keys.F;
    public static boolean QUICK_CAST_IS_MOUSE = false;

    public static int INVENTORY = Input.Keys.I;
    public static boolean INVENTORY_IS_MOUSE = false;

    public static void loadKeybinds() {
        if(preferences == null) {
            preferences = Gdx.app.getPreferences(PREF_NAME);
        }

        MOVE_UP = preferences.getInteger("KEY_UP", Input.Keys.UP);
        MOVE_UP_IS_MOUSE = preferences.getBoolean("KEY_UP_IS_MOUSE", false);

        MOVE_DOWN = preferences.getInteger("KEY_DOWN", Input.Keys.DOWN);
        MOVE_DOWN_IS_MOUSE = preferences.getBoolean("KEY_DOWN_IS_MOUSE", false);

        MOVE_LEFT = preferences.getInteger("KEY_LEFT", Input.Keys.LEFT);
        MOVE_LEFT_IS_MOUSE = preferences.getBoolean("KEY_LEFT_IS_MOUSE", false);

        MOVE_RIGHT = preferences.getInteger("KEY_RIGHT", Input.Keys.RIGHT);
        MOVE_RIGHT_IS_MOUSE = preferences.getBoolean("KEY_RIGHT_IS_MOUSE", false);

        JUMP = preferences.getInteger("KEY_JUMP", Input.Keys.Z);
        JUMP_IS_MOUSE = preferences.getBoolean("KEY_JUMP_IS_MOUSE", false);

        ATTACK = preferences.getInteger("KEY_ATTACK", Input.Keys.X);
        ATTACK_IS_MOUSE = preferences.getBoolean("KEY_ATTACK_IS_MOUSE", false);

        SUPER_DASH = preferences.getInteger("KEY_SUPER_DASH", Input.Keys.S);
        SUPER_DASH_IS_MOUSE = preferences.getBoolean("KEY_SUPER_DASH_IS_MOUSE", false);

        DASH = preferences.getInteger("KEY_DASH", Input.Keys.C);
        DASH_IS_MOUSE = preferences.getBoolean("KEY_DASH_IS_MOUSE", false);

        DREAM_NAIL = preferences.getInteger("KEY_DREAM_NAIL", Input.Keys.D);
        DREAM_NAIL_IS_MOUSE = preferences.getBoolean("KEY_DREAM_NAIL_IS_MOUSE", false);

        FOCUS_CAST = preferences.getInteger("KEY_FOCUS_CAST", Input.Keys.A);
        FOCUS_CAST_IS_MOUSE = preferences.getBoolean("KEY_FOCUS_CAST_IS_MOUSE", false);

        QUICK_CAST = preferences.getInteger("KEY_QUICK_CAST", Input.Keys.F);
        QUICK_CAST_IS_MOUSE = preferences.getBoolean("KEY_QUICK_CAST_IS_MOUSE", false);

        INVENTORY = preferences.getInteger("KEY_INVENTORY", Input.Keys.I);
        INVENTORY_IS_MOUSE = preferences.getBoolean("KEY_INVENTORY_IS_MOUSE", false);
    }

    public static void saveKey(String keyName, int keyCode, boolean mouse) {
        if(preferences == null) {
            preferences = Gdx.app.getPreferences(PREF_NAME);
        }

        preferences.putInteger(keyName, keyCode);
        preferences.putBoolean(keyName + "_IS_MOUSE", mouse);
        preferences.flush();

        loadKeybinds();
    }

    public static boolean isMouseControl(String prefKey) {
        switch(prefKey) {
            case "KEY_UP": return MOVE_UP_IS_MOUSE;
            case "KEY_DOWN": return MOVE_DOWN_IS_MOUSE;
            case "KEY_LEFT": return MOVE_LEFT_IS_MOUSE;
            case "KEY_RIGHT": return MOVE_RIGHT_IS_MOUSE;
            case "KEY_JUMP": return JUMP_IS_MOUSE;
            case "KEY_ATTACK": return ATTACK_IS_MOUSE;
            case "KEY_SUPER_DASH": return SUPER_DASH_IS_MOUSE;
            case "KEY_DASH": return DASH_IS_MOUSE;
            case "KEY_DREAM_NAIL": return DREAM_NAIL_IS_MOUSE;
            case "KEY_FOCUS_CAST": return FOCUS_CAST_IS_MOUSE;
            case "KEY_QUICK_CAST": return QUICK_CAST_IS_MOUSE;
            case "KEY_INVENTORY": return INVENTORY_IS_MOUSE;
            default: return false;
        }
    }

    public static int getCodeByName(String prefKey) {
        switch(prefKey) {
            case "KEY_UP": return MOVE_UP;
            case "KEY_DOWN": return MOVE_DOWN;
            case "KEY_LEFT": return MOVE_LEFT;
            case "KEY_RIGHT": return MOVE_RIGHT;
            case "KEY_JUMP": return JUMP;
            case "KEY_ATTACK": return ATTACK;
            case "KEY_SUPER_DASH": return SUPER_DASH;
            case "KEY_DASH": return DASH;
            case "KEY_DREAM_NAIL": return DREAM_NAIL;
            case "KEY_FOCUS_CAST": return FOCUS_CAST;
            case "KEY_QUICK_CAST": return QUICK_CAST;
            case "KEY_INVENTORY": return INVENTORY;
            default: return Input.Keys.UNKNOWN;
        }
    }

    public static String getControlString(String prefKey) {
        int code = getCodeByName(prefKey);
        if (isMouseControl(prefKey)) {
            switch (code) {
                case Input.Buttons.LEFT: return "L-CLICK";
                case Input.Buttons.RIGHT: return "R-CLICK";
                case Input.Buttons.MIDDLE: return "M-CLICK";
                case Input.Buttons.BACK: return "MOUSE-4";
                case Input.Buttons.FORWARD: return "MOUSE-5";
                default: return "MOUSE-" + code;
            }
        }
        if(code == Input.Keys.UNKNOWN)
            return new LanguageController().getText("unmapped");
        return Input.Keys.toString(code);
    }

    public static void resetDefault() {
        if(preferences == null) {
            preferences = Gdx.app.getPreferences(PREF_NAME);
        }

        preferences.clear();
        preferences.flush();

        MOVE_UP = Input.Keys.UP;
        MOVE_UP_IS_MOUSE = false;

        MOVE_DOWN = Input.Keys.DOWN;
        MOVE_DOWN_IS_MOUSE = false;

        MOVE_LEFT = Input.Keys.LEFT;
        MOVE_LEFT_IS_MOUSE = false;

        MOVE_RIGHT = Input.Keys.RIGHT;
        MOVE_RIGHT_IS_MOUSE = false;

        JUMP = Input.Keys.Z;
        JUMP_IS_MOUSE = false;

        ATTACK = Input.Keys.X;
        ATTACK_IS_MOUSE = false;

        SUPER_DASH = Input.Keys.S;
        SUPER_DASH_IS_MOUSE = false;

        DASH = Input.Keys.C;
        DASH_IS_MOUSE = false;

        DREAM_NAIL = Input.Keys.D;
        DREAM_NAIL_IS_MOUSE = false;

        FOCUS_CAST = Input.Keys.A;
        FOCUS_CAST_IS_MOUSE = false;

        QUICK_CAST = Input.Keys.F;
        QUICK_CAST_IS_MOUSE = false;

        INVENTORY = Input.Keys.I;
        INVENTORY_IS_MOUSE = false;
    }
}
