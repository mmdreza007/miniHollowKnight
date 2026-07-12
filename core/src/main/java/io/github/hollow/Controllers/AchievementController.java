package io.github.hollow.Controllers;

import io.github.hollow.models.AppModel;
import io.github.hollow.models.enums.Achievement;
import io.github.hollow.navigation.ScreenRouter;

public class AchievementController {
    private final AppModel appModel;
    private final ScreenRouter router;

    public AchievementController(AppModel appModel, ScreenRouter router) {
        this.appModel = appModel;
        this.router = router;
    }

    public Achievement[] getAchievements() {
        return Achievement.values();
    }

    public boolean isUnlocked(Achievement achievement) {
        return appModel.isAchievementUnlocked(achievement);
    }

    public void onBackClicked() {
        router.navigateToMainMenu();
    }
}
