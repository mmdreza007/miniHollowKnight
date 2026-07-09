package io.github.hollow.views;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import io.github.hollow.Controllers.KeybindManager;

public class RebindInputProcessor extends InputAdapter {
    private String keyName;
    private boolean waiting;

    private final String[] prefKeys = {
        "KEY_UP", "KEY_DOWN", "KEY_LEFT", "KEY_RIGHT", "KEY_JUMP", "KEY_ATTACK",
        "KEY_SUPER_DASH", "KEY_DASH", "KEY_DREAM_NAIL", "KEY_FOCUS_CAST", "KEY_QUICK_CAST", "KEY_INVENTORY"
    };

    public void startWaiting(String keyName) {
        this.keyName = keyName;
        this.waiting = true;
    }

    private void handleDuplication(int keyCode, boolean mouse) {
        for (String prefKey : prefKeys) {
            if (prefKey.equals(keyName))
                continue;

            if(KeybindManager.getCodeByName(prefKey) == keyCode && KeybindManager.isMouseControl(prefKey) == mouse) {
                KeybindManager.saveKey(prefKey, Input.Keys.UNKNOWN, false);
            }
        }
    }

    @Override
    public boolean keyDown(int keycode) {
        if(!waiting)
            return false;

        if(keycode == Input.Keys.ESCAPE) {
            waiting = false;
            return true;
        }

        handleDuplication(keycode, false);

        KeybindManager.saveKey(keyName, keycode, false);
        waiting = false;
        return true;
    }

    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {
        if(!waiting)
            return false;

        handleDuplication(button, true);

        KeybindManager.saveKey(keyName, button, true);
        waiting = false;
        return true;
    }
}
