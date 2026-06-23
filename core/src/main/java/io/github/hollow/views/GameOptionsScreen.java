package io.github.hollow.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.ParticleEffect;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import io.github.hollow.Controllers.AudioController;
import io.github.hollow.Controllers.GameOptionsController;
import io.github.hollow.Controllers.LanguageController;
import io.github.hollow.models.AppModel;
import io.github.hollow.models.ButtonMenuModel;
import io.github.hollow.ui.MenuPointer;
import io.github.hollow.ui.TopMenuDivider;

import java.util.Arrays;

public class GameOptionsScreen implements Screen {
    private final ButtonMenuModel model;
    private final GameOptionsController controller;
    private final AudioController audioController;
    private final LanguageController languageController;

    private Texture blankTexture;
    private float blackOverlayAlpha = 0;

    private Stage stage;
    private Texture backgroundTexture;
    private BitmapFont font;
    private BitmapFont titleFont;

    private ParticleEffect particleEffect;

    private Label menuTitle;
    private TextButton[] buttons;

    private MenuPointer[] leftPointers;
    private MenuPointer[] rightPointers;

    private TopMenuDivider divider;

    private final Vector2 stageCoords = new Vector2();

    public GameOptionsScreen() {
        this.model = new ButtonMenuModel(
            Arrays.asList("languageBtn", "showAchievementBtn", "resetBtn", "backBtn")
        );
        this.controller = new GameOptionsController(this.model);
        this.audioController = new AudioController();
        this.languageController = new LanguageController();
    }

    @Override
    public void show() {
        audioController.run();
        font = new BitmapFont(Gdx.files.internal("font/tarjan.fnt"));
        titleFont = new BitmapFont(Gdx.files.internal("font/titleFont.fnt"));

        stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);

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

        Table bottomWrapper = new Table();
        bottomWrapper.center().bottom().padBottom(70);
        bottomWrapper.defaults().padBottom(30);

        Label.LabelStyle labelStyle = new Label.LabelStyle();
        labelStyle.font = titleFont;
        labelStyle.fontColor = Color.WHITE;
        menuTitle = new Label(languageController.getText("gameOptionsTitle"), labelStyle);
        menuTable.add(menuTitle).center().row();

        divider = new TopMenuDivider("decorations", 9, 0.03f);
        menuTable.add(divider).size(1000, 64).center().row();

        java.util.List<String> buttonNames = model.getMenuNames();
        buttons = new TextButton[buttonNames.size()];
        leftPointers = new MenuPointer[buttonNames.size()];
        rightPointers = new MenuPointer[buttonNames.size()];

        for (int i = 0; i < buttonNames.size(); i++) {
            final int id = i;

            String buttonText = languageController.getText(buttonNames.get(i));
            if(i == 0) {
                buttonText += AppModel.getInstance().getCurrentLanguage().getName();
            }
            if(i == 1) {
                String onText = languageController.getText("onText");
                String offText = languageController.getText("offText");
                buttonText += AppModel.getInstance().isShowAchievement() ? onText : offText;
            }

            buttons[i] = new TextButton(buttonText, buttonStyle);

            buttons[i].addListener(new InputListener() {
                @Override
                public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {
                    if(pointer == -1) controller.handleHover(id);
                }
            });

            buttons[i].addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    if(id != 3) {
                        controller.handleClicking(id);
                        refreshTexts();
                        return;
                    }

                    for (int j = 0; j < buttons.length; j++) {
                        leftPointers[j].setVisible(false);
                        rightPointers[j].setVisible(false);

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

            if(i > 1) {
                bottomWrapper.add(buttons[i]).row();
            }
            else {
                menuTable.add(buttons[i]).row();
            }

            leftPointers[i] = new MenuPointer("pointer", 10, 0.02f);
            leftPointers[i].setSize(32, 32);

            rightPointers[i] = new MenuPointer("pointer", 10, 0.02f);
            rightPointers[i].setSize(32, 32);
            rightPointers[i].setFlipX(true);
        }

        stack.add(menuTable);
        stack.add(bottomWrapper);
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

    private void refreshTexts() {
        menuTitle.setText(languageController.getText("gameOptionsTitle"));

        buttons[0].setText(languageController.getText("languageBtn") +
            AppModel.getInstance().getCurrentLanguage().getName());


        String onText = languageController.getText("onText");
        String offText = languageController.getText("offText");
        buttons[1].setText(languageController.getText("showAchievementBtn") +
            (AppModel.getInstance().isShowAchievement() ? onText : offText));

        buttons[2].setText(languageController.getText("resetBtn"));
        buttons[3].setText(languageController.getText("backBtn"));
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
        if(particleEffect != null)
            particleEffect.dispose();
        if(blankTexture != null)
            blankTexture.dispose();
        for (int i = 0; i < buttons.length; i++) {
            leftPointers[i].dispose();
            rightPointers[i].dispose();
        }
        if(divider != null)
            divider.dispose();
    }
}
