package io.github.hollow.Controllers;

import com.badlogic.gdx.Gdx;
import io.github.hollow.models.AppModel;
import io.github.hollow.models.ButtonMenuModel;
import io.github.hollow.models.enums.Music;
import io.github.hollow.navigation.ScreenRouter;
import io.github.hollow.ui.UiManager;
import io.github.hollow.views.OptionsMenuScreen;
import io.github.hollow.views.StartGameScreen;

import java.util.Arrays;
import java.util.List;

public class MainMenuController {
    private final ButtonMenuModel model;
    private final AppModel appModel;
    private final ScreenRouter router;

    public MainMenuController(ButtonMenuModel model, AppModel appModel, ScreenRouter router) {
        this.model = model;
        this.appModel = appModel;
        this.router = router;
    }

    public void initializeMenu() {
        appModel.setCurrentMusic(Music.MAIN_MENU_MUSIC);
        appModel.getCurrentMusic().getPlayer().run();
    }

    public void setHovered(int buttonId) {
        model.setHoveredButton(buttonId);
    }

    public int getHovered() {
        return model.getHoveredButton();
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
                router.navigateToStartGame();
                break;
            case 1:
                router.navigateToOptions();
                break;
            case 2:
                router.navigateToGuide();
                break;
            case 3:
                router.navigateToAchievements();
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
