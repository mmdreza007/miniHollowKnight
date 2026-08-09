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

    public GuideController(GuideModel model, ScreenRouter router) {
        this.model = model;
        this.router = router;

        KeybindManager.loadKeybinds();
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

    /**
     * Returns a display string for the entry's keybind(s), e.g. "Z" for a single key,
     * or "UP + F" for a combo ability like Scream. Returns "" for entries with no keybind
     * (e.g. cheats, which are activated directly rather than bound to a key).
     */
    public String getKeybindDisplay(int index) {
        GuideEntry entry = model.getEntries().get(index);
        if (!entry.hasKeybind()) return "";

        String display = KeybindManager.getControlString(entry.getPrimaryKeybindPrefKey());
        if (entry.isComboKeybind()) {
            display += " + " + KeybindManager.getControlString(entry.getSecondaryKeybindPrefKey());
        }
        return display;
    }

    public boolean isCheat(int index) {
        return model.getEntries().get(index).getCategory() == GuideCategory.CHEAT;
    }

    public void activateSelected() {
        GuideEntry entry = model.getSelectedEntry();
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
