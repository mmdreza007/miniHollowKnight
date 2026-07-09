package io.github.hollow.Controllers;

import com.badlogic.gdx.Gdx;
import io.github.hollow.models.AppModel;
import io.github.hollow.models.ButtonMenuModel;
import io.github.hollow.models.enums.Music;
import io.github.hollow.ui.UiManager;
import io.github.hollow.views.OptionsMenuScreen;
import io.github.hollow.views.StartGameScreen;

import java.util.List;

public class MainMenuController {
    private final ButtonMenuModel model;

    public MainMenuController(ButtonMenuModel model) {
        this.model = model;
    }

    public void initializeMenu() {
        AppModel.getInstance().setCurrentMusic(Music.MAIN_MENU_MUSIC);
        AppModel.getInstance().getCurrentMusic().getPlayer().run();
    }

    public void setHovered(int buttonId) {
        model.setHoveredButton(buttonId);
    }

    public int getHovered() {
        return model.getHoveredButton();
    }

    public void onStartGameClicked() {
        UiManager.setScreen(new StartGameScreen());
    }

    public void onOptionsClicked() {
        UiManager.setScreen(new OptionsMenuScreen());
    }

    public void onQuitClicked() {
        Gdx.app.exit();
    }

    public String getLocalizedButtonName(int index) {
        String key = model.getMenuNames().get(index);
        return LanguageController.getText(key);
    }

    public void handleClicking(int buttonId) {
        switch (buttonId) {
            case 0:
                onStartGameClicked();
                break;
            case 1:
                onOptionsClicked();
                break;
            case 2:
                break;
            case 3:
                break;
            case 4:
                onQuitClicked();
                break;
        }
    }

    public List<String> getMenuNames() {
        return model.getMenuNames();
    }
}
