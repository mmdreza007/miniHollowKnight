package io.github.hollow.Controllers;

import com.badlogic.gdx.graphics.Texture;
import io.github.hollow.models.AppModel;
import io.github.hollow.models.Save;
import io.github.hollow.models.StartMenuModel;
import io.github.hollow.models.enums.Bench;
import io.github.hollow.models.enums.Music;
import io.github.hollow.navigation.ScreenRouter;

public class StartGameController {
    private final StartMenuModel model;
    private final AppModel appModel;
    private final ScreenRouter router;

    public StartGameController(StartMenuModel model, AppModel appModel, ScreenRouter router) {
        this.model = model;
        this.appModel = appModel;
        this.router = router;
    }

    public void initializeMenu() {
        appModel.setCurrentMusic(Music.MAIN_MENU_MUSIC);
        appModel.getCurrentMusic().getPlayer().run();
    }

    public Texture getBackgroundTexture(int slotIndex) {
        Save save = model.getSave(slotIndex);
        if (save == null) return null;
        return save.getLastBench().getRoom().getBiome().getSaveSlotBackground();
    }

    public void handleClicking(int buttonId) {
        if (buttonId == 8) {
            router.navigateToMainMenu();
            return;
        }

        int slotIndex = buttonId / 2;
        boolean isClearAction = (buttonId % 2 != 0);

        if (isClearAction) {
            appModel.setSave(slotIndex, null);
            appModel.save();
            router.navigateToStartGame();
        }
        else {
            Save[] saves = appModel.getSaves();
            Save currentSave = saves[slotIndex];
            if (currentSave == null) {
                currentSave = new Save(Bench.SPAWN);
                appModel.setSave(slotIndex, currentSave);
            }
            appModel.save();
            router.navigateToPlayScreen(currentSave, slotIndex);
        }
    }

    public int getHovered() {
        return model.getHoveredButton();
    }

    public String getBiomeName(int slotIndex) {
        Save save = model.getSave(slotIndex);
        if (save == null) return "";
        return save.getLastBench().getRoom().getBiome().getName();
    }

    public String getTime(int slotIndex) {
        return appModel.getSaves()[slotIndex].getDurationStr();
    }

    public void handleHover(int buttonId) {
        model.setHoveredButton(buttonId);
    }

    public Save[] getSaves() {
        return model.getSaves();
    }

    public String getLocalizedTitle() {
        return LanguageController.getText("startGameTitle");
    }

    public String getLocalizedNewGame() {
        return LanguageController.getText("newGame");
    }

    public String getLocalizedClearSave() {
        return LanguageController.getText("clearSaveBtn");
    }

    public String getLocalizedBack() {
        return LanguageController.getText("backBtn");
    }
}
