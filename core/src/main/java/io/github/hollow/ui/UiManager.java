package io.github.hollow.ui;

import com.badlogic.gdx.Screen;
import io.github.hollow.Main;

public class UiManager {
    private static Main main;

    public static void init(Main main) {
        UiManager.main = main;
    }

    public static void setScreen(Screen screen) {
        main.setScreen(screen);
    }
}
