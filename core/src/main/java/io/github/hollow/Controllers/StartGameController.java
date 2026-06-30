package io.github.hollow.Controllers;

import com.badlogic.gdx.graphics.Texture;
import io.github.hollow.models.AppModel;
import io.github.hollow.models.Save;
import io.github.hollow.models.StartMenuModel;
import io.github.hollow.models.enums.Bench;
import io.github.hollow.ui.UiManager;
import io.github.hollow.views.*;

public class StartGameController {
    private final StartMenuModel model;
    private int hovered;

    public StartGameController(StartMenuModel model) {
        this.model = model;
    }

    public Texture getBackgroundTexture(int i) {
        return model.getSave(i).getLastBench().getRoom().getBiome().getSaveSlotBackground();
    }

    public void handleClicking(int buttonId) {
        switch (buttonId) {
            case 0:
                if(AppModel.getInstance().getSaves()[0] == null)
                    AppModel.getInstance().setSave(0, new Save(Bench.SPAWN));
                AppModel.getInstance().save();
                UiManager.setScreen(new PlayScreen(AppModel.getInstance().getSaves()[0], 0,
                    AppModel.getInstance().getSaves()[0].getLastBench().getRoom(),
                    AppModel.getInstance().getSaves()[0].getLastBench().getName()));
                break;
            case 1:
                AppModel.getInstance().setSave(0, null);
                AppModel.getInstance().save();
                break;
            case 2:
                if(AppModel.getInstance().getSaves()[1] == null)
                    AppModel.getInstance().setSave(1, new Save(Bench.SPAWN));
                AppModel.getInstance().save();
                UiManager.setScreen(new PlayScreen(AppModel.getInstance().getSaves()[1], 1,
                    AppModel.getInstance().getSaves()[1].getLastBench().getRoom(),
                    AppModel.getInstance().getSaves()[1].getLastBench().getName()));
                break;
            case 3:
                AppModel.getInstance().setSave(1, null);
                AppModel.getInstance().save();
                break;
            case 4:
                if(AppModel.getInstance().getSaves()[2] == null)
                    AppModel.getInstance().setSave(2, new Save(Bench.SPAWN));
                AppModel.getInstance().save();
                UiManager.setScreen(new PlayScreen(AppModel.getInstance().getSaves()[2], 2,
                    AppModel.getInstance().getSaves()[2].getLastBench().getRoom(),
                    AppModel.getInstance().getSaves()[2].getLastBench().getName()));
                break;
            case 5:
                AppModel.getInstance().setSave(2, null);
                AppModel.getInstance().save();
                break;
            case 6:
                if(AppModel.getInstance().getSaves()[3] == null)
                    AppModel.getInstance().setSave(3, new Save(Bench.SPAWN));
                AppModel.getInstance().save();
                UiManager.setScreen(new PlayScreen(AppModel.getInstance().getSaves()[3], 3,
                    AppModel.getInstance().getSaves()[3].getLastBench().getRoom(),
                    AppModel.getInstance().getSaves()[3].getLastBench().getName()));
                break;
            case 7:
                AppModel.getInstance().setSave(3, null);
                AppModel.getInstance().save();
                break;
            case 8:
                UiManager.setScreen(new MainMenuScreen());
                break;
        }
    }

    public String getBiomeName(int i) {
        return model.getSave(i).getLastBench().getRoom().getBiome().getName();
    }

    public CharSequence getTime(int i) {
        return "0s";
    }

    public void handleHover(int buttonId) {
        model.setHoveredButton(buttonId);
    }
}
