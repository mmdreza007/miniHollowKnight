package io.github.hollow.Controllers;

import io.github.hollow.models.AppModel;
import io.github.hollow.models.ButtonMenuModel;
import io.github.hollow.navigation.ScreenRouter;

public class AudioOptionsController {
    private final ButtonMenuModel model;
    private final AppModel appModel;
    private final ScreenRouter router;

    public AudioOptionsController(ButtonMenuModel model, AppModel appModel, ScreenRouter router) {
        this.model = model;
        this.appModel = appModel;
        this.router = router;
    }

    public void handleHover(int buttonId) {
        model.setHoveredButton(buttonId);
    }

    public void handleVolumeChange(int audioType, float value) {
        if (audioType == 0) {
            appModel.setMasterVolume(value);
        } else if (audioType == 1) {
            appModel.setMusicVolume(value);
        } else if (audioType == 2) {
            appModel.setSoundVolume(value);
        }

        float masterVolume = appModel.getMasterVolume();
        if (appModel.getCurrentMusic().getPlayer().isSfx()) {
            appModel.getCurrentMusic().getPlayer().updateVolume(appModel.getSoundVolume() * masterVolume);
        }
        else {
            appModel.getCurrentMusic().getPlayer().updateVolume(appModel.getMusicVolume() * masterVolume);
        }
    }

    public void saveAudioSettings() {
        appModel.save();
    }

    public void handleClicking(int buttonId) {
        switch (buttonId) {
            case 0:
                appModel.setMasterVolume(1.0f);
                appModel.setMusicVolume(1.0f);
                appModel.setSoundVolume(1.0f);
                appModel.save();
                appModel.getCurrentMusic().getPlayer().run();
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
