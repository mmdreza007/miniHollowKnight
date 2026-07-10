package io.github.hollow.Controllers;

import io.github.hollow.models.AppModel;
import io.github.hollow.models.ButtonMenuModel;
import io.github.hollow.navigation.ScreenRouter;

public class KeyboardOptionsController {
    private final ButtonMenuModel model;
    private final AppModel appModel;
    private final ScreenRouter router;

    public KeyboardOptionsController(ButtonMenuModel model, AppModel appModel, ScreenRouter router) {
        this.model = model;
        this.appModel = appModel;
        this.router = router;
    }

    public void handleHover(int buttonId) {
        model.setHoveredButton(buttonId);
    }

    public void handleClicking(int buttonId) {
        if (buttonId == 12) {
            KeybindManager.resetDefault();
        } else if (buttonId == 13) {
            appModel.save();
            router.navigateToOptions();
        }
    }

    public int getHovered() {
        return model.getHoveredButton();
    }

    public ButtonMenuModel getModel() {
        return model;
    }
}
