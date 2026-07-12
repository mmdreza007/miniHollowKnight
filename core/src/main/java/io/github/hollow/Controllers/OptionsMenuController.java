package io.github.hollow.Controllers;

import io.github.hollow.models.AppModel;
import io.github.hollow.models.ButtonMenuModel;
import io.github.hollow.models.Save;
import io.github.hollow.models.enums.Music;
import io.github.hollow.navigation.PauseReturnState;
import io.github.hollow.navigation.ScreenRouter;
import io.github.hollow.ui.UiManager;
import io.github.hollow.views.*;

import java.util.Arrays;
import java.util.List;

public class OptionsMenuController {
    private final ButtonMenuModel model;
    private final AppModel appModel;
    private final ScreenRouter router;

    public OptionsMenuController(ButtonMenuModel model, AppModel appModel, ScreenRouter router) {
        this.model = model;
        this.appModel = appModel;
        this.router = router;
    }

    public void initializeMenu() {
        appModel.setCurrentMusic(Music.MAIN_MENU_MUSIC);
        appModel.getCurrentMusic().getPlayer().run();
    }

    public void handleHover(int buttonId) {
        model.setHoveredButton(buttonId);
    }

    public void handleClicking(int buttonId) {
        switch (buttonId) {
            case 0:
                router.navigateToGameOptions();
                break;
            case 1:
                router.navigateToAudioOptions();
                break;
            case 2:
                router.navigateToVideoOptions();
                break;
            case 3:
                router.navigateToKeyboardOptions();
                break;
            case 4:
                if (PauseReturnState.isActive()) {
                    Save returnSave = PauseReturnState.getSave();
                    int returnSlotId = PauseReturnState.getSlotId();
                    PauseReturnState.clear();
                    router.navigateToPlayScreen(returnSave, returnSlotId);
                } else {
                    router.navigateToMainMenu();
                }
                break;
        }
    }

    public int getHovered() {
        return model.getHoveredButton();
    }

    public List<String> getMenuNames() {
        return model.getMenuNames();
    }

    public String getLocalizedButtonName(int index) {
        String key = model.getMenuNames().get(index);
        return LanguageController.getText(key);
    }

    public String getLocalizedTitle() {
        return LanguageController.getText("optionsTitle");
    }
}
