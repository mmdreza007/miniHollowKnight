package io.github.hollow.Controllers;

import com.badlogic.gdx.Gdx;
import io.github.hollow.models.ButtonMenuModel;
import io.github.hollow.ui.UiManager;
import io.github.hollow.views.MainMenuScreen;
import io.github.hollow.views.OptionsMenuScreen;

public class OptionsMenuController {
    private final ButtonMenuModel model;

    public OptionsMenuController(ButtonMenuModel model) {
        this.model = model;
    }

    public void handleHover(int buttonId) {
        model.setHoveredButton(buttonId);
    }

    public void handleClicking(int buttonId) {
        switch (buttonId) {
            case 0:
                break;
            case 1:
                break;
            case 2:
                break;
            case 3:
                break;
            case 4:
                UiManager.setScreen(new MainMenuScreen());
                break;
        }
    }

    public int getHovered() {
        return model.getHoveredButton();
    }
}
