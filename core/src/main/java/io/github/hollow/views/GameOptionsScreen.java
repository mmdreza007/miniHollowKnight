package io.github.hollow.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import io.github.hollow.Controllers.GameOptionsController;
import io.github.hollow.Controllers.LanguageController;
import io.github.hollow.models.AppModel;
import io.github.hollow.ui.TopMenuDivider;

import java.util.List;

public class GameOptionsScreen extends BaseMenuScreen {
    private final GameOptionsController controller;

    private BitmapFont font;
    private BitmapFont titleFont;

    private Label menuTitle;
    private TopMenuDivider divider;

    public GameOptionsScreen(GameOptionsController controller, AppModel appModel) {
        super(appModel);
        this.controller = controller;
    }

    @Override
    protected void buildUI() {
        font = new BitmapFont(Gdx.files.internal("font/tarjan.fnt"));
        titleFont = new BitmapFont(Gdx.files.internal("font/titleFont.fnt"));

        TextButton.TextButtonStyle buttonStyle = new TextButton.TextButtonStyle();
        buttonStyle.font = font;
        buttonStyle.fontColor = Color.WHITE;
        buttonStyle.overFontColor = Color.LIGHT_GRAY;
        buttonStyle.downFontColor = Color.DARK_GRAY;

        Table menuTable = new Table();
        menuTable.setFillParent(true);
        menuTable.center().top().padTop(100);
        menuTable.defaults().spaceBottom(40);

        Table bottomWrapper = new Table();
        bottomWrapper.center().bottom().padBottom(70);
        bottomWrapper.defaults().padBottom(30);

        Label.LabelStyle labelStyle = new Label.LabelStyle();
        labelStyle.font = titleFont;
        labelStyle.fontColor = Color.WHITE;
        menuTitle = new Label(LanguageController.getText("gameOptionsTitle"), labelStyle);
        menuTable.add(menuTitle).center().row();

        divider = new TopMenuDivider("decorations", 9, 0.03f);
        menuTable.add(divider).size(1000, 64).center().row();

        List<String> buttonNames = controller.getModel().getMenuNames();
        buttons = new TextButton[buttonNames.size()];

        for (int i = 0; i < buttonNames.size(); i++) {
            final int id = i;

            buttons[id] = new TextButton("", buttonStyle);

            buttons[id].addListener(new InputListener() {
                @Override
                public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {
                    if (pointer == -1) controller.handleHover(id);
                }
            });

            buttons[id].addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    if (id != buttons.length - 1) {
                        controller.handleClicking(id);
                        refreshTexts();
                        applyTheme();
                        return;
                    }

                    fadeOutUI();
                    divider.setReverse(() -> controller.handleClicking(id));
                }
            });

            if (i > 2) {
                bottomWrapper.add(buttons[i]).row();
            } else {
                menuTable.add(buttons[i]).row();
            }
        }

        refreshTexts();

        stack.add(menuTable);
        stack.add(bottomWrapper);
    }

    private void refreshTexts() {
        menuTitle.setText(LanguageController.getText("gameOptionsTitle"));

        ((TextButton)buttons[0]).setText(LanguageController.getText("languageBtn") +
            appModel.getCurrentLanguage().getName());

        String onText = LanguageController.getText("onText");
        String offText = LanguageController.getText("offText");
        ((TextButton)buttons[1]).setText(LanguageController.getText("showAchievementBtn") +
            (appModel.isShowAchievement() ? onText : offText));

        ((TextButton)buttons[2]).setText(LanguageController.getText("themeBtn") +
            LanguageController.getText(appModel.getCurrentTheme().getNameKey()));

        ((TextButton)buttons[3]).setText(LanguageController.getText("resetBtn"));
        ((TextButton)buttons[4]).setText(LanguageController.getText("backBtn"));
    }

    private void fadeOutUI() {
        for (int j = 0; j < buttons.length; j++) {
            if (leftPointers != null && leftPointers[j] != null) leftPointers[j].setVisible(false);
            if (rightPointers != null && rightPointers[j] != null) rightPointers[j].setVisible(false);
            if (buttons[j] != null) buttons[j].addAction(Actions.fadeOut(0.2f));
        }
        menuTitle.addAction(Actions.fadeOut(0.2f));
    }

    @Override
    protected int getHoveredButtonId() {
        return controller.getHovered();
    }

    @Override
    public void dispose() {
        super.dispose();
        if (font != null) font.dispose();
        if (titleFont != null) titleFont.dispose();
        if (divider != null) divider.dispose();
    }
}
