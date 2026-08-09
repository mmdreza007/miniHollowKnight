package io.github.hollow.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import io.github.hollow.Controllers.StartGameController;
import io.github.hollow.models.AppModel;
import io.github.hollow.models.Save;
import io.github.hollow.ui.TopMenuDivider;

public class StartGameScreen extends BaseMenuScreen {
    private final StartGameController controller;

    private BitmapFont font;
    private BitmapFont titleFont;
    private BitmapFont smallFont;

    private Label menuTitle;
    private TopMenuDivider divider;

    public StartGameScreen(StartGameController controller, AppModel appModel) {
        super(appModel);
        this.controller = controller;
    }

    @Override
    protected void buildUI() {
        font = new BitmapFont(Gdx.files.internal("font/tarjan.fnt"));
        titleFont = new BitmapFont(Gdx.files.internal("font/titleFont.fnt"));
        smallFont = new BitmapFont(Gdx.files.internal("font/smallFont.fnt"));

        Table topWrapper = new Table();
        topWrapper.setFillParent(true);
        topWrapper.center().top().padTop(100);
        topWrapper.defaults().padBottom(10);

        Label.LabelStyle labelStyle = new Label.LabelStyle();
        labelStyle.font = titleFont;
        labelStyle.fontColor = Color.WHITE;

        menuTitle = new Label(controller.getLocalizedTitle(), labelStyle);
        topWrapper.add(menuTitle).center().row();

        divider = new TopMenuDivider("decorations", 9, 0.03f);
        topWrapper.add(divider).size(1000, 64).center().row();

        Table bottomWrapper = new Table();
        bottomWrapper.center().bottom().padBottom(50);

        TextButton.TextButtonStyle backBtnStyle = new TextButton.TextButtonStyle();
        backBtnStyle.font = font;
        backBtnStyle.fontColor = Color.WHITE;
        backBtnStyle.overFontColor = Color.LIGHT_GRAY;
        backBtnStyle.downFontColor = Color.DARK_GRAY;

        Save[] saves = controller.getSaves();

        buttons = new Button[saves.length * 2 + 1];

        Table savesTable = new Table();
        savesTable.center().top().padTop(250);
        savesTable.defaults().pad(10, 60, 10, 60).size(800, 130);

        for (int i = 0; i < saves.length; i++) {
            Button.ButtonStyle buttonStyle = new Button.ButtonStyle();

            if (saves[i] != null) {
                var texture = controller.getBackgroundTexture(i);
                if (texture != null) {
                    buttonStyle.up = new TextureRegionDrawable(new TextureRegion(texture));
                }
            }

            final int id = i * 2;
            buttons[id] = new Button(buttonStyle);
            buttons[id].left().pad(20);

            Label slotNumber = new Label((i + 1) + ".", new Label.LabelStyle(titleFont, Color.WHITE));
            buttons[id].add(slotNumber).padRight(20);

            if (saves[i] == null) {
                slotNumber.setText((i + 1) + ".   " + controller.getLocalizedNewGame());
            }
            else {
                Label topLeft = new Label(controller.getBiomeName(i), new Label.LabelStyle(smallFont, Color.WHITE));
                Table topLeftTable = new Table();
                topLeftTable.add(topLeft).left().top();

                Label bottomRight = new Label(controller.getTime(i), new Label.LabelStyle(smallFont, Color.WHITE));
                Table bottomRightTable = new Table();
                bottomRightTable.add(bottomRight).right().bottom();

                buttons[id].add(topLeftTable).expandX().expandY().left().top();
                buttons[id].add(bottomRightTable).expandY().right().bottom();
            }

            buttons[id].addListener(new InputListener() {
                @Override
                public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {
                    if (pointer == -1) controller.handleHover(id);
                }
            });

            buttons[id].addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    fadeOutUI();
                    divider.setReverse(() -> controller.handleClicking(id));
                }
            });

            savesTable.add(buttons[id]);

            if (saves[i] != null) {
                buttons[id + 1] = new TextButton(controller.getLocalizedClearSave(), backBtnStyle);
                savesTable.add(buttons[id + 1]).size(220, 50);

                buttons[id + 1].addListener(new InputListener() {
                    @Override
                    public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {
                        if (pointer == -1) controller.handleHover(id + 1);
                    }
                });

                buttons[id + 1].addListener(new ClickListener() {
                    @Override
                    public void clicked(InputEvent event, float x, float y) {
                        fadeOutUI();
                        divider.setReverse(() -> controller.handleClicking(id + 1));
                    }
                });
            }
            savesTable.row();
        }

        buttons[8] = new TextButton(controller.getLocalizedBack(), backBtnStyle);
        buttons[8].addListener(new InputListener() {
            @Override
            public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {
                if (pointer == -1) controller.handleHover(8);
            }
        });
        buttons[8].addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                fadeOutUI();
                divider.setReverse(() -> controller.handleClicking(8));
            }
        });

        bottomWrapper.add(buttons[8]);

        stack.add(topWrapper);
        stack.add(savesTable);
        stack.add(bottomWrapper);
    }

    private void fadeOutUI() {
        for (Button button : buttons) {
            if (button != null) button.addAction(Actions.fadeOut(0.2f));
        }
        if (leftPointers != null && rightPointers != null) {
            for (int j = 0; j < buttons.length; j++) {
                if (leftPointers[j] != null) leftPointers[j].setVisible(false);
                if (rightPointers[j] != null) rightPointers[j].setVisible(false);
            }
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
        if (smallFont != null) smallFont.dispose();
        if (divider != null) divider.dispose();
    }
}
