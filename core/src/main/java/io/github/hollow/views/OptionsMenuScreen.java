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
import io.github.hollow.Controllers.OptionsMenuController;
import io.github.hollow.models.AppModel;
import io.github.hollow.ui.TopMenuDivider;

import java.util.List;

public class OptionsMenuScreen extends BaseMenuScreen {
    private final OptionsMenuController controller;

    private BitmapFont font;
    private BitmapFont titleFont;
    private Label menuTitle;
    private TopMenuDivider divider;

    public OptionsMenuScreen(OptionsMenuController controller, AppModel appModel) {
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

        Table backBtnWrapper = new Table();
        backBtnWrapper.center().bottom().padBottom(50);

        Label.LabelStyle labelStyle = new Label.LabelStyle();
        labelStyle.font = titleFont;
        labelStyle.fontColor = Color.WHITE;

        menuTitle = new Label(controller.getLocalizedTitle(), labelStyle);
        menuTable.add(menuTitle).center().row();

        divider = new TopMenuDivider("decorations", 9, 0.03f);
        menuTable.add(divider).size(1000, 64).center().row();

        List<String> buttonNames = controller.getMenuNames();
        buttons = new TextButton[buttonNames.size()];

        for (int i = 0; i < buttonNames.size(); i++) {
            final int id = i;

            buttons[i] = new TextButton(controller.getLocalizedButtonName(id), buttonStyle);

            buttons[i].addListener(new InputListener() {
                @Override
                public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {
                    if(pointer == -1) controller.handleHover(id);
                }
            });

            buttons[i].addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    for (int j = 0; j < buttons.length; j++) {
                        if (leftPointers != null && leftPointers[j] != null) leftPointers[j].setVisible(false);
                        if (rightPointers != null && rightPointers[j] != null) rightPointers[j].setVisible(false);

                        buttons[j].addAction(Actions.fadeOut(0.2f));
                    }
                    menuTitle.addAction(Actions.fadeOut(0.2f));

                    divider.setReverse(new Runnable() {
                        @Override
                        public void run() {
                            controller.handleClicking(id);
                        }
                    });
                }
            });

            if(i == 4) {
                backBtnWrapper.add(buttons[i]).center().bottom().padBottom(100);
            } else {
                menuTable.add(buttons[i]).center().bottom().row();
            }
        }

        stack.add(menuTable);
        stack.add(backBtnWrapper);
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
