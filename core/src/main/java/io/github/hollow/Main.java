package io.github.hollow;

import com.badlogic.gdx.Game;
import io.github.hollow.models.AppModel;
import io.github.hollow.ui.UiManager;
import io.github.hollow.views.MainMenuScreen;

public class Main extends Game {
    @Override
    public void create() {
        AppModel.getInstance().load();
        UiManager.init(this);
        UiManager.setScreen(new MainMenuScreen());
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
