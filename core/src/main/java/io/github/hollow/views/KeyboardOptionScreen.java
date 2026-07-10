package io.github.hollow.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import io.github.hollow.Controllers.KeybindManager;
import io.github.hollow.Controllers.KeyboardOptionsController;
import io.github.hollow.Controllers.LanguageController;
import io.github.hollow.models.AppModel;
import io.github.hollow.models.enums.Music;
import io.github.hollow.ui.TopMenuDivider;

import java.util.HashMap;
import java.util.Map;

public class KeyboardOptionScreen extends BaseMenuScreen {
    private final KeyboardOptionsController controller;

    private BitmapFont font;
    private BitmapFont titleFont;
    private Label menuTitle;
    private TopMenuDivider divider;

    private RebindInputProcessor processor;
    private final Map<String, TextButton> buttonMap = new HashMap<>();

    private final String[][] buttonsKey = {
        {"upKey", "KEY_UP"}, {"leftKey", "KEY_LEFT"}, {"downKey", "KEY_DOWN"},
        {"rightKey", "KEY_RIGHT"}, {"jumpKey", "KEY_JUMP"}, {"attackKey", "KEY_ATTACK"},
        {"superDashKey", "KEY_SUPER_DASH"}, {"dashKey", "KEY_DASH"}, {"dreamNailKey", "KEY_DREAM_NAIL"},
        {"focusCastKey", "KEY_FOCUS_CAST"}, {"quickCastKey", "KEY_QUICK_CAST"}, {"inventoryKey", "KEY_INVENTORY"}
    };

    public KeyboardOptionScreen(KeyboardOptionsController controller, AppModel appModel) {
        super(appModel);
        this.controller = controller;
    }

    @Override
    public void show() {
        KeybindManager.loadKeybinds();

        super.show();

        processor = new RebindInputProcessor() {
            @Override
            public boolean keyDown(int keycode) {
                if (super.keyDown(keycode)) {
                    refreshButtons();
                    return true;
                }
                return false;
            }

            @Override
            public boolean touchDown(int screenX, int screenY, int pointer, int button) {
                if (super.touchDown(screenX, screenY, pointer, button)) {
                    refreshButtons();
                    return true;
                }
                return false;
            }
        };

        Gdx.input.setInputProcessor(new InputMultiplexer(processor, stage));
    }

    @Override
    protected void buildUI() {
        appModel.setCurrentMusic(Music.MAIN_MENU_MUSIC);
        appModel.getCurrentMusic().getPlayer().run();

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

        Label.LabelStyle labelStyle = new Label.LabelStyle(titleFont, Color.WHITE);
        menuTitle = new Label(LanguageController.getText("keyboardTitle"), labelStyle);
        menuTable.add(menuTitle).center().row();

        divider = new TopMenuDivider("decorations", 9, 0.03f);
        menuTable.add(divider).size(1000, 64).center().row();

        Table gridTable = new Table();
        gridTable.defaults().pad(10, 60, 10, 60).align(Align.left);
        gridTable.center();

        java.util.List<String> buttonNames = controller.getModel().getMenuNames();
        buttons = new TextButton[buttonNames.size()];

        for (int i = 0; i < buttonNames.size(); i++) {
            final int id = i;

            if (i >= 12) {
                buttons[i] = new TextButton(LanguageController.getText(buttonNames.get(i)), buttonStyle);
            } else {
                buttons[i] = new TextButton("", buttonStyle);
                ((TextButton)buttons[i]).clearChildren();
                ((TextButton)buttons[i]).pad(10, 20, 10, 20);

                Label.LabelStyle labelInsideOfButton = new Label.LabelStyle(font, Color.WHITE);
                Label actionLabel = new Label(LanguageController.getText(buttonNames.get(i)), labelInsideOfButton);
                actionLabel.setTouchable(Touchable.disabled);

                Label keybindLabel = new Label(KeybindManager.getControlString(buttonsKey[i][1]), labelInsideOfButton);
                keybindLabel.setTouchable(Touchable.disabled);

                ((TextButton)buttons[i]).add(actionLabel).left().expandX();
                ((TextButton)buttons[i]).add(keybindLabel).right();
            }

            buttons[i].addListener(new InputListener() {
                @Override
                public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {
                    if (pointer == -1) controller.handleHover(id);
                }
            });

            if (i < 12) {
                buttons[i].addListener(new ClickListener() {
                    @Override
                    public void clicked(InputEvent event, float x, float y) {
                        Label kLabel = (Label) ((TextButton)buttons[id]).getChildren().get(1);
                        kLabel.setText("...");
                        processor.startWaiting(buttonsKey[id][1]);
                    }
                });

                buttonMap.put(buttonsKey[i][1], (TextButton)buttons[i]);
                gridTable.add(buttons[i]).width(600);
                if (i % 2 == 1) gridTable.row();
            }
        }

        Table bottomWrapper = new Table();
        bottomWrapper.center().bottom().padBottom(70);
        bottomWrapper.defaults().padBottom(30);

        buttons[12].addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                controller.handleClicking(12);
                refreshButtons();
            }
        });
        bottomWrapper.add(buttons[12]).row();

        buttons[13].addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                fadeOutUI();
                gridTable.setVisible(false);
                divider.setReverse(() -> controller.handleClicking(13));
            }
        });
        bottomWrapper.add(buttons[13]);

        stack.add(menuTable);
        stack.add(gridTable);
        stack.add(bottomWrapper);
    }

    private void refreshButtons() {
        java.util.List<String> buttonNames = controller.getModel().getMenuNames();
        for (int i = 0; i < buttonNames.size() - 2; i++) {
            TextButton button = buttonMap.get(buttonsKey[i][1]);
            if (button != null && button.getChildren().size >= 2) {
                Label keybindLabel = (Label) button.getChildren().get(1);
                keybindLabel.setText(KeybindManager.getControlString(buttonsKey[i][1]));
            }
        }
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
        if (divider != null) divider.dispose();
    }
}
