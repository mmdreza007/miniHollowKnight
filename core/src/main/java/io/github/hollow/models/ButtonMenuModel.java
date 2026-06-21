package io.github.hollow.models;

import java.util.List;

public class ButtonMenuModel {
    private int hoveredButton = -1;
    private final List<String> menuNames;

    public ButtonMenuModel(List<String> menuNames) {
        this.menuNames = menuNames;
    }

    public int getHoveredButton() {
        return hoveredButton;
    }

    public void setHoveredButton(int hoveredButton) {
        this.hoveredButton = hoveredButton;
    }

    public List<String> getMenuNames() {
        return menuNames;
    }
}
