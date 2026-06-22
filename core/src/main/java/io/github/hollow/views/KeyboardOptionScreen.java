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
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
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

    public KeyboardOptionScreen() {
        this.model = new ButtonMenuModel(
            Arrays.asList("gameOptionsBtn", "audioOptionsBtn", "videoOptionsBtn", "keyboardOptionsBtn", "backBtn")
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
        gridTable.defaults().pad(10, 40, 10, 40).align(Align.left);

        labelStyle = new Label.LabelStyle();
        labelStyle.font = font;
        labelStyle.fontColor = Color.WHITE;

        for (int i = 0; i < leftColumns.length; i++) {
            makeKeybind(gridTable, leftColumns[i][0], leftColumns[i][1], labelStyle, buttonStyle);
            makeKeybind(gridTable, rightColumns[i][0], rightColumns[i][1], labelStyle, buttonStyle);
            gridTable.row();
        }
        menuTable.add(gridTable);

        Table bottomWrapper = new Table();
        bottomWrapper.center().bottom().padBottom(50);

        TextButton resetBtn = new TextButton(languageController.getText("resetBtn"), buttonStyle);
        resetBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                KeybindManager.resetDefault();
                refreshButtons();
            }
        });
        bottomWrapper.add(resetBtn).row();

        TextButton backBtn = new TextButton(languageController.getText("backBtn"), buttonStyle);
        backBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                UiManager.setScreen(new OptionsMenuScreen());
            }
        });
        bottomWrapper.add(backBtn);

        stack.add(menuTable);
        stack.add(bottomWrapper);
        stage.addActor(stack);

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
        for (Map.Entry<String, TextButton> entry : buttonMap.entrySet()) {
            String label = KeybindManager.getControlString(entry.getKey());
            entry.getValue().setText(label);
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
