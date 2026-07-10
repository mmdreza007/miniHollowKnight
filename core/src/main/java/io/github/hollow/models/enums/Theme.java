package io.github.hollow.models.enums;

import com.badlogic.gdx.graphics.Color;

public enum Theme {
    DARK_BLUE("themeDarkBlue", "background/blue.jpg"),
    DARK_GRAY("themeDarkGray", "background/gray.jpg");

    private final String nameKey;
    private final String colorPath;

    Theme(String nameKey, String colorPath) {
        this.nameKey = nameKey;
        this.colorPath = colorPath;
    }

    public String getNameKey() {
        return nameKey;
    }

    public String getColorPath() {
        return colorPath;
    }

    public Theme nextTheme() {
        Theme[] values = Theme.values();
        return values[(this.ordinal() + 1) % values.length];
    }
}
