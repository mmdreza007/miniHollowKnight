package io.github.hollow.Controllers;

import io.github.hollow.models.AppModel;
import io.github.hollow.models.ButtonMenuModel;
import io.github.hollow.navigation.ScreenRouter;

public class VideoOptionsController {
    private final ButtonMenuModel model;
    private final AppModel appModel;
    private final ScreenRouter router;

    public VideoOptionsController(ButtonMenuModel model, AppModel appModel, ScreenRouter router) {
        this.model = model;
        this.appModel = appModel;
        this.router = router;
    }

    public void handleHover(int buttonId) {
        model.setHoveredButton(buttonId);
    }

    public void handleBrightnessChange(float sliderValue) {
        float actualBrightness = sliderValue * 0.8f + 0.2f;
        appModel.setBrightness(actualBrightness);
        appModel.save();
    }

    public void handleClicking(int buttonId) {
        switch (buttonId) {
            case 0:
                appModel.setBrightness(1.0f);
                appModel.save();
                break;
            case 1:
                router.navigateToOptions();
                break;
        }
    }

    public int getHovered() {
        return model.getHoveredButton();
    }

    public ButtonMenuModel getModel() {
        return model;
    }
}
