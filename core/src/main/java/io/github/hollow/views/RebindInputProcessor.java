package io.github.hollow.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;

public class RebindInputProcessor extends InputAdapter {
    private String keyName;
    private boolean waiting;

    public void startWaiting(String keyName) {
        this.keyName = keyName;
        this.waiting = true;
    }

    @Override
    public boolean keyDown(int keycode) {
        if(!waiting)
            return false;

        if(keycode == Input.Keys.ESCAPE) {
            waiting = false;
            return true;
        }

        KeybindManager.saveKey(keyName, keycode, false);
        waiting = false;
        return true;
    }

    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {
        if(!waiting)
            return false;

        KeybindManager.saveKey(keyName, button, true);
        waiting = false;
        return true;
    }
}
