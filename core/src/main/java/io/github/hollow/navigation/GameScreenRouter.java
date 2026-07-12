package io.github.hollow.navigation;

import io.github.hollow.Controllers.*;
import io.github.hollow.models.*;
import io.github.hollow.ui.UiManager;
import io.github.hollow.views.*;

import java.util.Arrays;

public class GameScreenRouter implements ScreenRouter {
    private final AppModel appModel = AppModel.getInstance();

    @Override
    public void navigateToMainMenu() {
        ButtonMenuModel menuModel = new ButtonMenuModel(
            Arrays.asList("startBtn", "optionsBtn", "guideBtn", "achievementBtn", "quitBtn")
        );
        MainMenuController menuController = new MainMenuController(menuModel, appModel, this);
        menuController.initializeMenu();

        MainMenuScreen menuScreen = new MainMenuScreen(menuController, appModel);
        UiManager.setScreen(menuScreen);
    }

    @Override
    public void navigateToGameOptions() {
        ButtonMenuModel model = new ButtonMenuModel(
            Arrays.asList("languageBtn", "showAchievementBtn", "themeBtn", "resetBtn", "backBtn")
        );
        GameOptionsController controller = new GameOptionsController(model, appModel, this);

        GameOptionsScreen screen = new GameOptionsScreen(controller, appModel);
        UiManager.setScreen(screen);
    }

    @Override
    public void navigateToAudioOptions() {
        ButtonMenuModel model = new ButtonMenuModel(
            Arrays.asList("resetBtn", "backBtn")
        );
        AudioOptionsController controller = new AudioOptionsController(model, appModel, this);
        AudioOptionsScreen screen = new AudioOptionsScreen(controller, appModel);
        UiManager.setScreen(screen);
    }

    @Override
    public void navigateToVideoOptions() {
        ButtonMenuModel model = new ButtonMenuModel(
            Arrays.asList("resetBtn", "backBtn")
        );
        VideoOptionsController controller = new VideoOptionsController(model, appModel, this);
        VideoOptionsScreen screen = new VideoOptionsScreen(controller, appModel);
        UiManager.setScreen(screen);
    }

    @Override
    public void navigateToKeyboardOptions() {
        ButtonMenuModel model = new ButtonMenuModel(
            Arrays.asList("upKey", "leftKey", "downKey", "rightKey", "jumpKey", "attackKey",
                "superDashKey", "dashKey", "dreamNailKey", "focusCastKey", "quickCastKey", "inventoryKey",
                "resetBtn", "backBtn")
        );
        KeyboardOptionsController controller = new KeyboardOptionsController(model, appModel, this);
        UiManager.setScreen(new KeyboardOptionScreen(controller, appModel));
    }

    @Override
    public void navigateToOptions() {
        ButtonMenuModel optionsMenuModel = new ButtonMenuModel(Arrays.asList("gameOptionsBtn", "audioOptionsBtn",
            "videoOptionsBtn", "keyboardOptionsBtn", "backBtn"));
        OptionsMenuController optionsController = new OptionsMenuController(optionsMenuModel, appModel, this);

        optionsController.initializeMenu();

        OptionsMenuScreen optionsScreen = new OptionsMenuScreen(optionsController, appModel);
        UiManager.setScreen(optionsScreen);
    }

    @Override
    public void navigateToStartGame() {
        StartMenuModel startMenuModel = new StartMenuModel(appModel.getSaves());
        StartGameController startController = new StartGameController(startMenuModel, appModel, this);

        startController.initializeMenu();

        StartGameScreen startScreen = new StartGameScreen(startController, appModel);
        UiManager.setScreen(startScreen);
    }

    @Override
    public void navigateToPlayScreen(Save save, int slotId) {
        UiManager.setScreen(new PlayScreen(save, slotId, save.getLastBench().getRoom(),
            save.getLastBench().getName()));
    }

    @Override
    public void navigateToGuide() {
        GuideController controller = new GuideController(
            GuideModel.createDefault(), this, new CheatManager());
        UiManager.setScreen(new GuideMenuScreen(controller, AppModel.getInstance()));
    }

    @Override
    public void navigateToAchievements() {
        AchievementController controller = new AchievementController(appModel, this);
        UiManager.setScreen(new AchievementScreen(controller));
    }
}
