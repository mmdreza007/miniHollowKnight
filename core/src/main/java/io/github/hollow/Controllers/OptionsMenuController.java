package io.github.hollow.Controllers;

import io.github.hollow.models.ButtonMenuModel;
import io.github.hollow.ui.UiManager;
import io.github.hollow.views.*;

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
                UiManager.setScreen(new GameOptionsScreen());
                break;
            case 1:
                UiManager.setScreen(new AudioOptionsScreen());
                break;
            case 2:
                UiManager.setScreen(new VideoOptionsScreen());
                break;
            case 3:
                UiManager.setScreen(new KeyboardOptionScreen());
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
