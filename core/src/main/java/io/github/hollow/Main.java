package io.github.hollow;

import com.badlogic.gdx.Game;
import io.github.hollow.Controllers.MainMenuController;
import io.github.hollow.models.AppModel;
import io.github.hollow.models.ButtonMenuModel;
import io.github.hollow.navigation.GameScreenRouter;
import io.github.hollow.navigation.ScreenRouter;
import io.github.hollow.ui.UiManager;
import io.github.hollow.views.MainMenuScreen;

import java.util.Arrays;

public class Main extends Game {
    @Override
    public void create() {
        AppModel.getInstance().load();
        UiManager.init(this);
        ScreenRouter router = new GameScreenRouter();
        router.navigateToMainMenu();
    }

    @Override
    public void render() {
        super.render();
    }

    @Override
    public void dispose() {
        super.dispose();
    }
}
