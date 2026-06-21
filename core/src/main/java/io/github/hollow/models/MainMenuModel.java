package io.github.hollow.models;

public class MainMenuModel {
    private int hoveredButton = -1;
    private String[] menuNames = {"startBtn", "optionsBtn", "guideBtn", "achievementsBtn", "quitBtn"};

    public int getHoveredButton() {
        return hoveredButton;
    }

    public void setHoveredButton(int hoveredButton) {
        this.hoveredButton = hoveredButton;
    }

    public String[] getMenuNames() {
        return menuNames;
    }
}
