package io.github.hollow.Controllers;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import io.github.hollow.models.AppModel;
import io.github.hollow.models.ButtonMenuModel;
import io.github.hollow.models.Save;
import io.github.hollow.models.StartMenuModel;
import io.github.hollow.models.enums.Benches;
import io.github.hollow.ui.UiManager;
import io.github.hollow.views.*;

public class StartGameController {
    private final StartMenuModel model;
    private int hovered;

    public StartGameController(StartMenuModel model) {
        this.model = model;
    }

    public Texture getBackgroundTexture(int i) {
        return model.getSave(i).getLastBench().getBiome().getSaveSlotBackground();
    }

    public void handleClicking(int buttonId) {
        switch (buttonId) {
            case 0:
                if(AppModel.getInstance().getSaves()[0] == null)
                    AppModel.getInstance().setSave(0, new Save(Benches.SPAWN));
                UiManager.setScreen(new PlayScreen(AppModel.getInstance().getSaves()[0]));
                break;
            case 1:
                AppModel.getInstance().setSave(0, null);
                break;
            case 2:
                if(AppModel.getInstance().getSaves()[1] == null)
                    AppModel.getInstance().setSave(1, new Save(Benches.SPAWN));
                UiManager.setScreen(new PlayScreen(AppModel.getInstance().getSaves()[1]));
                break;
            case 3:
                AppModel.getInstance().setSave(1, null);
                break;
            case 4:
                if(AppModel.getInstance().getSaves()[2] == null)
                    AppModel.getInstance().setSave(2, new Save(Benches.SPAWN));
                UiManager.setScreen(new PlayScreen(AppModel.getInstance().getSaves()[2]));
                break;
            case 5:
                AppModel.getInstance().setSave(2, null);
                break;
            case 6:
                if(AppModel.getInstance().getSaves()[3] == null)
                    AppModel.getInstance().setSave(3, new Save(Benches.SPAWN));
                UiManager.setScreen(new PlayScreen(AppModel.getInstance().getSaves()[3]));
                break;
            case 7:
                AppModel.getInstance().setSave(3, null);
                break;
            case 8:
                UiManager.setScreen(new MainMenuScreen());
                break;
        }
    }

    public String getBiomeName(int i) {
        return model.getSave(i).getLastBench().getBiome().getName();
    }

    public CharSequence getTime(int i) {
        return "0s";
    }

    public void handleHover(int buttonId) {
        model.setHoveredButton(buttonId);
    }
}
