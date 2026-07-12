package io.github.hollow.navigation;

import io.github.hollow.models.Save;

public interface ScreenRouter {
    void navigateToGameOptions();
    void navigateToAudioOptions();
    void navigateToVideoOptions();
    void navigateToKeyboardOptions();
    void navigateToMainMenu();
    void navigateToOptions();
    void navigateToStartGame();
    void navigateToPlayScreen(Save save, int slotId);
    void navigateToGuide();
    void navigateToAchievements();
}
