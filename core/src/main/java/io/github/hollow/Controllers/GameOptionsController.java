package io.github.hollow.Controllers;

import io.github.hollow.models.AppModel;
import io.github.hollow.models.ButtonMenuModel;
import io.github.hollow.models.enums.Language;
import io.github.hollow.models.enums.Theme;
import io.github.hollow.navigation.ScreenRouter;

public class GameOptionsController {
    private final ButtonMenuModel model;
    private final AppModel appModel;
    private final ScreenRouter router;

    public GameOptionsController(ButtonMenuModel model, AppModel appModel, ScreenRouter router) {
        this.model = model;
        this.appModel = appModel;
        this.router = router;
    }

    public void handleHover(int buttonId) {
        model.setHoveredButton(buttonId);
    }

    public void handleClicking(int buttonId) {
        switch (buttonId) {
            case 0:
                appModel.setCurrentLanguage(appModel.getCurrentLanguage().nextLanguage());
                break;
            case 1:
                appModel.setShowAchievement(!appModel.isShowAchievement());
                break;
            case 2:
                appModel.setCurrentTheme(appModel.getCurrentTheme().nextTheme());
                break;
            case 3:
                appModel.setCurrentLanguage(Language.ENGLISH);
                appModel.setShowAchievement(true);
                appModel.setCurrentTheme(Theme.DARK_BLUE);
                break;
            case 4:
                router.navigateToOptions();
                return;
        }

        appModel.save();
    }

    public int getHovered() {
        return model.getHoveredButton();
    }

    public ButtonMenuModel getModel() {
        return model;
    }
}
