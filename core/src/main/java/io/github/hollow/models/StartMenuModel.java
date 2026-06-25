package io.github.hollow.models;

public class StartMenuModel {
    private int hoveredButton = -1;
    private Save[] saves;

    public StartMenuModel(Save[] saves) {
        this.saves = saves;
    }

    public Save getSave(int i) {
        return saves[i];
    }

    public Save[] getSaves() {
        return saves;
    }

    public int getHoveredButton() {
        return hoveredButton;
    }

    public void setHoveredButton(int hoveredButton) {
        this.hoveredButton = hoveredButton;
    }

}
