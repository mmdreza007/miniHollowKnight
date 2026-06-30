package io.github.hollow.views;

import com.badlogic.gdx.Gdx;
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
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import io.github.hollow.Controllers.LanguageController;
import io.github.hollow.Controllers.OptionsMenuController;
import io.github.hollow.models.AppModel;
import io.github.hollow.models.ButtonMenuModel;
import io.github.hollow.models.enums.Music;
import io.github.hollow.ui.MenuPointer;
import io.github.hollow.ui.TopMenuDivider;
import io.github.hollow.ui.UiManager;

import java.util.Arrays;

public class AudioOptionsScreen implements Screen {
    private final ButtonMenuModel model;
    private final OptionsMenuController controller;
    private final LanguageController languageController;

    private Texture blankTexture;
    private Texture blankTextureInactive;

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

    private Slider masterSlider;
    private Label masterText;

    private Slider soundSlider;
    private Label soundText;

    private Slider musicSlider;
    private Label musicText;

    private final Vector2 stageCoords = new Vector2();

    public AudioOptionsScreen() {
        this.model = new ButtonMenuModel(
            Arrays.asList("resetBtn", "backBtn")
        );
        this.controller = new OptionsMenuController(this.model);
        this.languageController = new LanguageController();
    }

    @Override
    public void show() {
        AppModel.getInstance().setCurrentMusic(Music.MAIN_MENU_MUSIC);
        AppModel.getInstance().getCurrentMusic().getPlayer().run();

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
        menuTable.defaults().spaceBottom(30);

        Label.LabelStyle labelStyle = new Label.LabelStyle();
        labelStyle.font = titleFont;
        labelStyle.fontColor = Color.WHITE;

        menuTitle = new Label(languageController.getText("audioOptionsTitle"), labelStyle);
        menuTable.add(menuTitle).center().row();

        divider = new TopMenuDivider("decorations", 9, 0.03f);
        menuTable.add(divider).size(1000, 64).center().row();

        Pixmap pixmapActive = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmapActive.setColor(Color.WHITE);
        pixmapActive.fill();
        blankTexture = new Texture(pixmapActive);
        pixmapActive.dispose();

        Pixmap pixmapInactive = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmapInactive.setColor(new Color(1, 1, 1, 0.25f));
        pixmapInactive.fill();
        blankTextureInactive = new Texture(pixmapInactive);
        pixmapInactive.dispose();

        Slider.SliderStyle sliderStyle = new Slider.SliderStyle();
        sliderStyle.background = new TextureRegionDrawable(new TextureRegion(blankTextureInactive));
        sliderStyle.knobBefore = new TextureRegionDrawable(new TextureRegion(blankTexture));
        sliderStyle.background.setMinHeight(3);
        sliderStyle.knobBefore.setMinHeight(3);

        Table masterVolume = buildSlider("masterVolumeText", sliderStyle, 0);
        menuTable.add(masterVolume).width(900).center().row();

        Table musicVolume = buildSlider("musicVolumeText", sliderStyle, 1);
        menuTable.add(musicVolume).width(900).center().row();

        Table soundVolume = buildSlider("soundVolumeText", sliderStyle, 2);
        menuTable.add(soundVolume).width(900).center().row();

        Table bottomWrapper = new Table();
        bottomWrapper.center().bottom().padBottom(70);
        bottomWrapper.defaults().padBottom(30);

        java.util.List<String> buttonNames = model.getMenuNames();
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
                    if(id == 0) {
                        AppModel.getInstance().setMasterVolume(1.0f);
                        masterSlider.setValue(1.0f);

                        AppModel.getInstance().setMusicVolume(1.0f);
                        musicSlider.setValue(1.0f);

                        AppModel.getInstance().setSoundVolume(1.0f);
                        soundSlider.setValue(1.0f);

                        AppModel.getInstance().save();

                        return;
                    }

                    for (int j = 0; j < buttons.length; j++) {
                        leftPointers[j].setVisible(false);
                        rightPointers[j].setVisible(false);
                        buttons[j].addAction(Actions.fadeOut(0.2f));
                    }
                    menuTitle.addAction(Actions.fadeOut(0.2f));
                    masterVolume.setVisible(false);
                    musicVolume.setVisible(false);
                    soundVolume.setVisible(false);

                    divider.setReverse(new Runnable() {
                        @Override
                        public void run() {
                            UiManager.setScreen(new OptionsMenuScreen());
                        }
                    });
                }
            });

            bottomWrapper.add(buttons[i]).row();

            leftPointers[i] = new MenuPointer("pointer", 10, 0.02f);
            leftPointers[i].setSize(32, 32);

            rightPointers[i] = new MenuPointer("pointer", 10, 0.02f);
            rightPointers[i].setSize(32, 32);
            rightPointers[i].setFlipX(true);
        }

        stack.add(menuTable);
        stack.add(bottomWrapper);
        stage.addActor(stack);

        for(int i = 0; i < buttonNames.size(); i++) {
            stage.addActor(leftPointers[i]);
            stage.addActor(rightPointers[i]);
        }

        particleEffect = new ParticleEffect();
        particleEffect.load(Gdx.files.internal("particles/void_particles.p"), Gdx.files.internal("particles"));
        particleEffect.setPosition(Gdx.graphics.getWidth() / 2f, Gdx.graphics.getHeight() / 2f);
        particleEffect.start();
    }

    private Table buildSlider(String text, Slider.SliderStyle sliderStyle, int audioType) {
        Table row = new Table();
        row.defaults().space(40);

        Label.LabelStyle labelStyle = new Label.LabelStyle();
        labelStyle.font = font;
        labelStyle.fontColor = Color.WHITE;

        Label label = new Label(languageController.getText(text), labelStyle);
        row.add(label).left().width(250);

        Slider volumeSlider = new Slider(0.0f, 1.0f, 0.01f, false, sliderStyle);
        Label showedVolume = new Label("", labelStyle);

        float volume;
        if(audioType == 0) {
            masterSlider = volumeSlider;
            masterText = showedVolume;
            volume = AppModel.getInstance().getMasterVolume();
        }
        else if(audioType == 1) {
            musicSlider = volumeSlider;
            musicText = showedVolume;
            volume = AppModel.getInstance().getMusicVolume();
        }
        else {
            soundSlider = volumeSlider;
            soundText = showedVolume;
            volume = AppModel.getInstance().getSoundVolume();
        }

        volumeSlider.setValue(volume);
        showedVolume.setText(Math.round(volume * 100) + "%");

        volumeSlider.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                float val = volumeSlider.getValue();
                int percent = Math.round(val * 100);
                showedVolume.setText(percent + "%");

                if (audioType == 0) {
                    AppModel.getInstance().setMasterVolume(val);
                    AppModel.getInstance().save();
                } else if (audioType == 1) {
                    AppModel.getInstance().setMusicVolume(val);
                    AppModel.getInstance().save();
                } else if (audioType == 2) {
                    AppModel.getInstance().setSoundVolume(val);
                    AppModel.getInstance().save();
                }
                AppModel.getInstance().getCurrentMusic().getPlayer().run();
            }
        });

        row.add(volumeSlider).growX().padTop(10).padRight(20);
        row.add(showedVolume).width(80).right();

        return row;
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

        float blackOverlayAlpha = 1 - AppModel.getInstance().getBrightness();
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
        if (particleEffect != null) {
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
        if (backgroundTexture != null) backgroundTexture.dispose();
        if (blankTexture != null) blankTexture.dispose();
        if (blankTextureInactive != null) blankTextureInactive.dispose();
        if (font != null) font.dispose();
        if (titleFont != null) titleFont.dispose();
        if (particleEffect != null) particleEffect.dispose();
        if (divider != null) divider.dispose();
    }
}
