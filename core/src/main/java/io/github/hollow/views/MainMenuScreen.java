package io.github.hollow.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.ParticleEffect;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Stack;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import io.github.hollow.Controllers.AudioController;
import io.github.hollow.Controllers.LanguageController;
import io.github.hollow.Controllers.MainMenuController;
import io.github.hollow.models.AppModel;
import io.github.hollow.models.ButtonMenuModel;
import io.github.hollow.ui.MenuPointer;

import java.util.Arrays;
import java.util.List;

public class MainMenuScreen implements Screen {
    private final ButtonMenuModel model;
    private final MainMenuController controller;
    private final AudioController audioController;
    private final LanguageController languageController;

    private Texture blankTexture;
    private float blackOverlayAlpha = 0;

    private Stage stage;
    private Texture backgroundTexture;
    private BitmapFont font;

    private ParticleEffect particleEffect;

    private Texture logoTexture;
    private Image logo;

    private TextButton[] buttons;

    private MenuPointer[] leftPointers;
    private MenuPointer[] rightPointers;

    private final Vector2 stageCoords = new Vector2();

    public MainMenuScreen() {
        this.model = new ButtonMenuModel(
            Arrays.asList("startBtn", "optionsBtn", "guideBtn", "achievementsBtn", "quitBtn")
        );
        this.controller = new MainMenuController(model);
        this.audioController = new AudioController();
        this.languageController = new LanguageController();
    }

    @Override
    public void show() {
        audioController.run();

        stage = new Stage(new ScreenViewport());

        InputMultiplexer multiplexer = new InputMultiplexer();
        Gdx.input.setInputProcessor(stage);

        Stack stack = new Stack();
        stack.setFillParent(true);

        backgroundTexture = new Texture(Gdx.files.internal("background/blue.jpg"));
        Image background = new Image(backgroundTexture);

        stack.add(background);

        Table topTable = new Table();
        topTable.setFillParent(true);
        topTable.center().top().padTop(80);

        logoTexture = new Texture(Gdx.files.internal("logo/logo.png"));

        int regionX = 35;
        int regionY = 1500;
        int regionWidth = 1200;
        int regionHeight = 548;

        TextureRegion logoRegion = new TextureRegion(logoTexture, regionX, regionY, regionWidth, regionHeight);

        logo = new Image(logoRegion);

        topTable.add(logo).size(900, 411);

        stack.add(topTable);

        font = new BitmapFont(Gdx.files.internal("font/tarjan.fnt"));

        TextButton.TextButtonStyle buttonStyle = new TextButton.TextButtonStyle();
        buttonStyle.font = font;
        buttonStyle.fontColor = Color.WHITE;
        buttonStyle.overFontColor = Color.LIGHT_GRAY;
        buttonStyle.downFontColor = Color.DARK_GRAY;

        Table menuTable = new Table();
        menuTable.setFillParent(true);
        menuTable.center().bottom().padBottom(120);
        menuTable.defaults().spaceBottom(30);

        List<String> buttonNames = model.getMenuNames();
        buttons = new TextButton[buttonNames.size()];
        leftPointers = new MenuPointer[buttonNames.size()];
        rightPointers = new MenuPointer[buttonNames.size()];

        for (int i = 0; i < buttonNames.size(); i++) {
            final int id = i;
            buttons[i] = new TextButton(languageController.getText(buttonNames.get(i)), buttonStyle);

            buttons[i].addListener(new InputListener() {
                @Override
                public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {
                    if(pointer == -1) controller.handleHover(id);
                }
            });

            buttons[i].addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    controller.handleClicking(id);
                }
            });

            menuTable.add(buttons[i]).center().bottom().row();

            leftPointers[i] = new MenuPointer("pointer", 10, 0.02f);
            leftPointers[i].setSize(32, 32);

            rightPointers[i] = new MenuPointer("pointer", 10, 0.02f);
            rightPointers[i].setSize(32, 32);
            rightPointers[i].setFlipX(true);
        }

        stack.add(menuTable);
        stage.addActor(stack);

        for (int i = 0; i < buttonNames.size(); i++) {
            stage.addActor(leftPointers[i]);
            stage.addActor(rightPointers[i]);
        }

        stage.act(0);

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

        for (int i = 0; i < buttons.length; i++) {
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
        if(logoTexture != null)
            logoTexture.dispose();
        if (font != null)
            font.dispose();
        if(particleEffect != null)
            particleEffect.dispose();
        if(blankTexture != null)
            blankTexture.dispose();
        for(int i = 0; i < model.getMenuNames().size(); i++) {
            leftPointers[i].dispose();
            rightPointers[i].dispose();
        }
    }
}
