package io.github.hollow.Controllers;

import io.github.hollow.models.AppModel;
import io.github.hollow.models.ButtonMenuModel;
import io.github.hollow.models.enums.Language;
import io.github.hollow.ui.UiManager;
import io.github.hollow.views.OptionsMenuScreen;

public class GameOptionsController {
    private final ButtonMenuModel model;

    public GameOptionsController(ButtonMenuModel model) {
        this.model = model;
    }

    public void handleHover(int buttonId) {
        model.setHoveredButton(buttonId);
    }

    public void handleClicking(int buttonId) {
        switch (buttonId) {
            case 0:
                AppModel.getInstance().setCurrentLanguage(AppModel.getInstance().getCurrentLanguage().nextLanguage());
                break;
            case 1:
                AppModel.getInstance().setShowAchievement(!AppModel.getInstance().isShowAchievement());
                break;
            case 2:
                AppModel.getInstance().setCurrentLanguage(Language.ENGLISH);
                AppModel.getInstance().setShowAchievement(true);
                break;
            case 3:
                UiManager.setScreen(new OptionsMenuScreen());
                break;
        }

        AppModel.getInstance().save();
    }

    public int getHovered() {
        return model.getHoveredButton();
    }
}
