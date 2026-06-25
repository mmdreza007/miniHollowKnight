package io.github.hollow.Controllers;

import com.badlogic.gdx.Gdx;
import io.github.hollow.models.ButtonMenuModel;
import io.github.hollow.ui.UiManager;
import io.github.hollow.views.OptionsMenuScreen;
import io.github.hollow.views.StartGameScreen;

public class MainMenuController {
    private final ButtonMenuModel model;

    public MainMenuController(ButtonMenuModel model) {
        this.model = model;
    }

    public void handleHover(int buttonId) {
        model.setHoveredButton(buttonId);
    }

    public void handleClicking(int buttonId) {
        switch (buttonId) {
            case 0:
                UiManager.setScreen(new StartGameScreen());
                break;
            case 1:
                UiManager.setScreen(new OptionsMenuScreen());
                break;
            case 2:
                break;
            case 3:
                break;
            case 4:
                Gdx.app.exit();
                break;
        }
    }

    public int getHovered() {
        return model.getHoveredButton();
    }
}
