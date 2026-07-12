package io.github.hollow.Controllers;

import io.github.hollow.models.GuideEntry;
import io.github.hollow.models.GuideModel;
import io.github.hollow.models.Save;
import io.github.hollow.models.enums.GuideCategory;
import io.github.hollow.navigation.PauseReturnState;
import io.github.hollow.navigation.ScreenRouter;

import java.util.List;

public class GuideController {
    private final GuideModel model;
    private final ScreenRouter router;
    private final CheatManager cheatManager;

    public GuideController(GuideModel model, ScreenRouter router, CheatManager cheatManager) {
        this.model = model;
        this.router = router;
        this.cheatManager = cheatManager;
    }

    public List<GuideEntry> getEntries() {
        return model.getEntries();
    }

    public void selectEntry(int index) {
        model.setSelectedIndex(index);
    }

    public int getSelectedIndex() {
        return model.getSelectedIndex();
    }

    public String getLocalizedName(int index) {
        return LanguageController.getText(model.getEntries().get(index).getNameKey());
    }

    public String getLocalizedDescription(int index) {
        return LanguageController.getText(model.getEntries().get(index).getDescriptionKey());
    }

    public String getKeybindDisplay(int index) {
        String prefKey = model.getEntries().get(index).getKeybindPrefKey();
        if (prefKey == null) return "";
        return KeybindManager.getControlString(prefKey);
    }

    public boolean isCheat(int index) {
        return model.getEntries().get(index).getCategory() == GuideCategory.CHEAT;
    }

    public void activateSelected() {
        GuideEntry entry = model.getSelectedEntry();
        if (entry.getCategory() == GuideCategory.CHEAT) {
            cheatManager.execute(entry.getId());
        }
    }

    public void back() {
        if (PauseReturnState.isActive()) {
            Save returnSave = PauseReturnState.getSave();
            int returnSlotId = PauseReturnState.getSlotId();
            PauseReturnState.clear();
            router.navigateToPlayScreen(returnSave, returnSlotId);
        } else {
            router.navigateToOptions();
        }
    }
}
