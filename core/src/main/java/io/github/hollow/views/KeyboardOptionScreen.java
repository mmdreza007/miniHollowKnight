package io.github.hollow.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.ParticleEffect;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.*;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import io.github.hollow.Controllers.AudioController;
import io.github.hollow.Controllers.LanguageController;
import io.github.hollow.Controllers.OptionsMenuController;
import io.github.hollow.models.AppModel;
import io.github.hollow.models.ButtonMenuModel;
import io.github.hollow.ui.MenuPointer;
import io.github.hollow.ui.TopMenuDivider;
import io.github.hollow.ui.UiManager;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public class KeyboardOptionScreen implements Screen {
    private final ButtonMenuModel model;
    private final OptionsMenuController controller;
    private final AudioController audioController;
    private final LanguageController languageController;

    private Texture blankTexture;
    private float blackOverlayAlpha = 0;

    private Stage stage;
    private Texture backgroundTexture;
    private BitmapFont font;
    private BitmapFont titleFont;

    private ParticleEffect particleEffect;

    private RebindInputProcessor processor;

    private Label menuTitle;
    private TextButton[] buttons;

    private MenuPointer[] leftPointers;
    private MenuPointer[] rightPointers;

    private TopMenuDivider divider;

    private final Vector2 stageCoords = new Vector2();

    private final Map<String, TextButton> buttonMap = new HashMap<>();

    private final String[][] leftColumns = {
        {"upKey", "KEY_UP"}, {"downKey", "KEY_DOWN"}, {"jumpKey", "KEY_JUMP"}, {"superDashKey", "KEY_SUPER_DASH"},
        {"dreamNailKey", "KEY_DREAM_NAIL"}, {"quickCastKey", "KEY_QUICK_CAST"}
    };

    private final String[][] rightColumns = {
        {"leftKey", "KEY_LEFT"}, {"rightKey", "KEY_RIGHT"}, {"attackKey", "KEY_ATTACK"},
        {"dashKey", "KEY_DASH"}, {"focusCastKey", "KEY_FOCUS_CAST"}, {"inventoryKey", "KEY_INVENTORY"}
    };

    private final String[][] buttonsKey = {
        {"upKey", "KEY_UP"}, {"leftKey", "KEY_LEFT"}, {"downKey", "KEY_DOWN"},
        {"rightKey", "KEY_RIGHT"}, {"jumpKey", "KEY_JUMP"}, {"attackKey", "KEY_ATTACK"},
        {"superDashKey", "KEY_SUPER_DASH"}, {"dashKey", "KEY_DASH"}, {"dreamNailKey", "KEY_DREAM_NAIL"},
        {"focusCastKey", "KEY_FOCUS_CAST"}, {"quickCastKey", "KEY_QUICK_CAST"}, {"inventoryKey", "KEY_INVENTORY"}
    };

    public KeyboardOptionScreen() {
        this.model = new ButtonMenuModel(
            Arrays.asList("upKey", "leftKey", "downKey", "rightKey", "jumpKey", "attackKey",
                "superDashKey", "dashKey", "dreamNailKey", "focusCastKey", "quickCastKey", "inventoryKey",
                "resetBtn", "backBtn")
        );
        this.controller = new OptionsMenuController(this.model);
        this.audioController = new AudioController();
        this.languageController = new LanguageController();
    }

    @Override
    public void show() {
        audioController.run();
        font = new BitmapFont(Gdx.files.internal("font/tarjan.fnt"));
        titleFont = new BitmapFont(Gdx.files.internal("font/titleFont.fnt"));
        KeybindManager.loadKeybinds();

        stage = new Stage(new ScreenViewport());
        processor = new RebindInputProcessor() {
            @Override
            public boolean keyDown(int keycode) {
                if(super.keyDown(keycode)) {
                    refreshButtons();
                    return true;
                }
                return false;
            }

            @Override
            public boolean touchDown(int screenX, int screenY, int pointer, int button) {
                if(super.touchDown(screenX, screenY, pointer, button)) {
                    refreshButtons();
                    return true;
                }
                return false;
            }
        };
        Gdx.input.setInputProcessor(new InputMultiplexer(processor, stage));

        Stack stack = new Stack();
        stack.setFillParent(true);

        backgroundTexture = new Texture(Gdx.files.internal("background/blue.jpg"));
        Image background = new Image(backgroundTexture);

        stack.add(background);

        TextButton.TextButtonStyle buttonStyle = new TextButton.TextButtonStyle();
        buttonStyle.font = font;
        buttonStyle.fontColor = Color.WHITE;
        buttonStyle.overFontColor = Color.LIGHT_GRAY;
        buttonStyle.downFontColor = Color.DARK_GRAY;

        Table menuTable = new Table();
        menuTable.setFillParent(true);
        menuTable.center().top().padTop(100);
        menuTable.defaults().spaceBottom(40);

        Label.LabelStyle labelStyle = new Label.LabelStyle();
        labelStyle.font = titleFont;
        labelStyle.fontColor = Color.WHITE;
        menuTitle = new Label(languageController.getText("keyboardTitle"), labelStyle);
        menuTable.add(menuTitle).center().row();

        divider = new TopMenuDivider("decorations", 9, 0.03f);
        menuTable.add(divider).size(1000, 64).center().row();

        Table gridTable = new Table();
        gridTable.defaults().pad(10, 60, 10, 60).align(Align.left);

        labelStyle = new Label.LabelStyle();
        labelStyle.font = font;
        labelStyle.fontColor = Color.WHITE;

        java.util.List<String> buttonNames = model.getMenuNames();
        buttons = new TextButton[buttonNames.size()];
        leftPointers = new MenuPointer[buttonNames.size()];
        rightPointers = new MenuPointer[buttonNames.size()];

        for (int i = 0; i < buttonNames.size(); i++) {
            final int id = i;

            if(i >= 12) {
                buttons[i] = new TextButton(languageController.getText(buttonNames.get(i)), buttonStyle);
            }
            else {
                buttons[i] = new TextButton("", buttonStyle);

                buttons[i].clearChildren();
                buttons[i].pad(10, 20, 10, 20);

                Label.LabelStyle labelInsideOfButton = new Label.LabelStyle(font, Color.WHITE);
                Label actionLabel = new Label(languageController.getText(buttonNames.get(i)), labelInsideOfButton);
                actionLabel.setTouchable(Touchable.disabled);

                Label keybindLabel = new Label(KeybindManager.getControlString(buttonsKey[i][1]), labelInsideOfButton);
                keybindLabel.setTouchable(Touchable.disabled);

                buttons[i].add(actionLabel).left().expandX();
                buttons[i].add(keybindLabel).right();
            }

            buttons[i].addListener(new InputListener() {
                @Override
                public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {
                    if(pointer == -1) controller.handleHover(id);
                }
            });

            if(i < 12) {
                buttons[i].addListener(new ClickListener() {
                    @Override
                    public void clicked(InputEvent event, float x, float y) {
                        Label kLabel = (Label) buttons[id].getChildren().get(1);
                        kLabel.setText("...");
                        processor.startWaiting(buttonsKey[id][1]);
                    }
                });

                buttonMap.put(buttonsKey[i][1], buttons[i]);
                gridTable.add(buttons[i]).width(600);
                if (i % 2 == 1)
                    gridTable.row();
            }

            leftPointers[i] = new MenuPointer("pointer", 10, 0.02f);
            leftPointers[i].setSize(32, 32);

            rightPointers[i] = new MenuPointer("pointer", 10, 0.02f);
            rightPointers[i].setSize(32, 32);
            rightPointers[i].setFlipX(true);
        }

        Table bottomWrapper = new Table();
        bottomWrapper.center().bottom().padBottom(70);
        bottomWrapper.defaults().padBottom(30);

        buttons[12].addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                KeybindManager.resetDefault();
                refreshButtons();
            }
        });
        bottomWrapper.add(buttons[12]).row();

        buttons[13].addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                for (int i = 0; i < buttons.length; i++) {
                    leftPointers[i].setVisible(false);
                    rightPointers[i].setVisible(false);

                    buttons[i].addAction(Actions.fadeOut(0.2f));
                }
                menuTitle.addAction(Actions.fadeOut(0.2f));

                divider.setReverse(new Runnable() {
                    @Override
                    public void run() {
                        UiManager.setScreen(new OptionsMenuScreen());
                    }
                });
            }
        });
        bottomWrapper.add(buttons[13]);

        stack.add(menuTable);
        stack.add(gridTable);
        stack.add(bottomWrapper);
        stage.addActor(stack);

        for (int i = 0; i < buttonNames.size(); i++) {
            stage.addActor(leftPointers[i]);
            stage.addActor(rightPointers[i]);
        }

        particleEffect = new ParticleEffect();
        particleEffect.load(
            Gdx.files.internal("particles/void_particles.p"),
            Gdx.files.internal("particles")
        );
        particleEffect.setPosition(Gdx.graphics.getWidth() / 2f, Gdx.graphics.getHeight() / 2f);
        particleEffect.start();

        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        blankTexture = new Texture(pixmap);
        pixmap.dispose();
    }

    private void makeKeybind(Table table, String textId, String prefKey,
                             Label.LabelStyle labelStyle, TextButton.TextButtonStyle btnStyle) {
        Label textLabel = new Label(languageController.getText(textId), labelStyle);

        String label = KeybindManager.getControlString(prefKey);
        final TextButton bindBtn = new TextButton(label, btnStyle);

        buttonMap.put(prefKey, bindBtn);

        bindBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                bindBtn.setText("...");
                processor.startWaiting(prefKey);
            }
        });

        table.add(textLabel).width(220).left();
        table.add(bindBtn).width(120).right();
    }

    private void refreshButtons() {
        java.util.List<String> buttonNames = model.getMenuNames();
        for(int i = 0; i < buttonNames.size() - 2; i++) {
            TextButton button = buttonMap.get(buttonsKey[i][1]);
            if(button != null && button.getChildren().size >= 2) {
                Label keybindLabel = (Label) button.getChildren().get(1);
                keybindLabel.setText(KeybindManager.getControlString(buttonsKey[i][1]));
            }
        }
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        particleEffect.update(delta);
        stage.act(delta);

        stage.draw();

        stage.getBatch().setProjectionMatrix(stage.getCamera().combined);
        stage.getBatch().begin();
        particleEffect.draw(stage.getBatch());

        blackOverlayAlpha = 1 - AppModel.getInstance().getBrightness();

        stage.getBatch().setColor(0, 0, 0, blackOverlayAlpha);
        stage.getBatch().draw(blankTexture, 0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        stage.getBatch().setColor(Color.WHITE);

        stage.getBatch().end();

        int activeId = model.getHoveredButton();

        for(int i = 0; i < buttons.length; i++) {
            TextButton button = buttons[i];

            stageCoords.set(0, 0);
            button.localToStageCoordinates(stageCoords);

            leftPointers[i].setPosition(
                stageCoords.x - leftPointers[i].getWidth() - 15,
                stageCoords.y + button.getHeight() / 2 - leftPointers[i].getHeight() / 2
            );

            rightPointers[i].setPosition(
                stageCoords.x + button.getWidth() + 15,
                stageCoords.y + button.getHeight() / 2 - rightPointers[i].getHeight() / 2
            );

            if(i == activeId) {
                leftPointers[i].animateIn();
                rightPointers[i].animateIn();
            }
            else {
                leftPointers[i].animateOut();
                rightPointers[i].animateOut();
            }
        }
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
        if(particleEffect != null) {
            particleEffect.setPosition(width / 2f, height / 2f);
        }
    }

    @Override
    public void pause() {

    }

    @Override
    public void resume() {

    }

    @Override
    public void hide() {

    }

    @Override
    public void dispose() {
        stage.dispose();
        if (backgroundTexture != null)
            backgroundTexture.dispose();
        if (font != null)
            font.dispose();
        if (titleFont != null)
            titleFont.dispose();
        if (particleEffect != null)
            particleEffect.dispose();
        if (blankTexture != null)
            blankTexture.dispose();
        if (divider != null)
            divider.dispose();
    }
}
