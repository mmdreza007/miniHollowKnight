package io.github.hollow.Controllers;

import com.badlogic.gdx.InputProcessor;
import io.github.hollow.views.KeybindManager;

public class GameInputProcessor implements InputProcessor {
    private boolean moveLeft = false;
    private boolean moveRight = false;
    private boolean moveUp = false;
    private boolean moveDown = false;

    private boolean jump = false;
    private boolean dash = false;
    private boolean attack = false;

    private boolean jumpHeldDown = false;
    private boolean dashHeldDown = false;
    private boolean attackHeldDown = false;

    private boolean focus = false;
    private boolean focusHeldDown = false;

    private boolean inventory = false;
    private boolean inventoryHeldDown = false;

    private boolean moveUpHeldDown = false;
    private boolean interact = false;

    public GameInputProcessor() {
        KeybindManager.loadKeybinds();
    }

    private boolean checkInput(int inputCode, boolean isMouse, int currentCode, boolean currentIsMouse) {
        return isMouse == currentIsMouse && inputCode == currentCode;
    }

    private void handleInputState(int inputCode, boolean isMouse, boolean isPressed) {
        if(checkInput(inputCode, isMouse, KeybindManager.MOVE_LEFT, KeybindManager.MOVE_LEFT_IS_MOUSE)) {
            moveLeft = isPressed;
        }
        else if(checkInput(inputCode, isMouse, KeybindManager.MOVE_RIGHT, KeybindManager.MOVE_RIGHT_IS_MOUSE)) {
            moveRight = isPressed;
        }
        else if(checkInput(inputCode, isMouse, KeybindManager.MOVE_UP, KeybindManager.MOVE_UP_IS_MOUSE)) {
            moveUp = isPressed;
            if (isPressed && !moveUpHeldDown) {
                interact = true;
            }
            moveUpHeldDown = isPressed;
        }
        else if(checkInput(inputCode, isMouse, KeybindManager.MOVE_DOWN, KeybindManager.MOVE_DOWN_IS_MOUSE)) {
            moveDown = isPressed;
        }
        else if(checkInput(inputCode, isMouse, KeybindManager.FOCUS_CAST, KeybindManager.FOCUS_CAST_IS_MOUSE)) {
            if(isPressed && !focusHeldDown) {
                focus = true;
            }
            focusHeldDown = isPressed;
        }

        if (checkInput(inputCode, isMouse, KeybindManager.JUMP, KeybindManager.JUMP_IS_MOUSE)) {
            if (isPressed && !jumpHeldDown)
                jump = true;
            jumpHeldDown = isPressed;
        }
        else if (checkInput(inputCode, isMouse, KeybindManager.DASH, KeybindManager.DASH_IS_MOUSE)) {
            if (isPressed && !dashHeldDown)
                dash = true;
            dashHeldDown = isPressed;
        }
        else if (checkInput(inputCode, isMouse, KeybindManager.ATTACK, KeybindManager.ATTACK_IS_MOUSE)) {
            if(isPressed && !attackHeldDown)
                attack = true;
            attackHeldDown = isPressed;
        }
        else if(checkInput(inputCode, isMouse, KeybindManager.INVENTORY, KeybindManager.INVENTORY_IS_MOUSE)) {
            if(isPressed && !inventoryHeldDown)
                inventory = true;
            inventoryHeldDown = isPressed;
        }
    }

    public boolean isMoveLeft() {
        return moveLeft;
    }

    public boolean isMoveRight() {
        return moveRight;
    }

    public boolean isMoveUp() {
        return moveUp;
    }

    public boolean isMoveDown() {
        return moveDown;
    }

    public boolean isJump() {
        if(jump) {
            jump = false;
            return true;
        }
        return false;
    }

    public boolean isDash() {
        if(dash) {
            dash = false;
            return true;
        }
        return false;
    }

    public boolean isJumpHeldDown() {
        return jumpHeldDown;
    }

    public boolean isAttack() {
        if(attack) {
            attack = false;
            return true;
        }
        return false;
    }

    public boolean isFocus() {
        if(focus) {
            focus = false;
            return true;
        }
        return false;
    }

    public boolean isFocusHeldDown() {
        return focusHeldDown;
    }

    public boolean isInventory() {
        if (inventory) {
            inventory = false;
            return true;
        }
        return false;
    }

    public boolean isInventoryHeldDown() {
        return inventoryHeldDown;
    }

    public boolean isInteract() {
        if (interact) {
            interact = false;
            return true;
        }
        return false;
    }

    @Override
    public boolean keyDown(int keycode) {
        handleInputState(keycode, false, true);
        return true;
    }

    @Override
    public boolean keyUp(int keycode) {
        handleInputState(keycode, false, false);
        return true;
    }

    @Override
    public boolean keyTyped(char character) {
        return false;
    }

    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {
        handleInputState(button, true, true);
        return true;
    }

    @Override
    public boolean touchUp(int screenX, int screenY, int pointer, int button) {
        handleInputState(button, true, false);
        return true;
    }

    @Override
    public boolean touchCancelled(int screenX, int screenY, int pointer, int button) {
        return false;
    }

    @Override
    public boolean touchDragged(int screenX, int screenY, int pointer) {
        return false;
    }

    @Override
    public boolean mouseMoved(int screenX, int screenY) {
        return false;
    }

    @Override
    public boolean scrolled(float amountX, float amountY) {
        return false;
    }

    public void clear() {
        moveLeft = false;
        moveRight = false;
        moveUp = false;
        moveDown = false;

        jump = false;
        dash = false;
        attack = false;

        jumpHeldDown = false;
        dashHeldDown = false;
        attackHeldDown = false;

        focus = false;
        focusHeldDown = false;

        inventory = false;
        inventoryHeldDown = false;

        moveUpHeldDown = false;
        interact = false;
    }
}
