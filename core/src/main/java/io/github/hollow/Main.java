package io.github.hollow;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.ScreenUtils;
import io.github.hollow.ui.UiManager;
import io.github.hollow.views.MainMenuScreen;

public class Main extends Game {
    @Override
    public void create() {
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
