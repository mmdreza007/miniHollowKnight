package io.github.hollow.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import io.github.hollow.Controllers.AudioOptionsController;
import io.github.hollow.Controllers.LanguageController;
import io.github.hollow.models.AppModel;
import io.github.hollow.models.enums.Music;
import io.github.hollow.ui.TopMenuDivider;

import java.util.List;

public class AudioOptionsScreen extends BaseMenuScreen {
    private final AudioOptionsController controller;

    private Texture blankTextureActive;
    private Texture blankTextureInactive;
    private BitmapFont font;
    private BitmapFont titleFont;

    private Label menuTitle;
    private TopMenuDivider divider;

    private Slider masterSlider;
    private Label masterText;
    private Slider musicSlider;
    private Label musicText;
    private Slider soundSlider;
    private Label soundText;

    public AudioOptionsScreen(AudioOptionsController controller, AppModel appModel) {
        super(appModel);
        this.controller = controller;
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
        menuTable.defaults().spaceBottom(30);

        Label.LabelStyle labelStyle = new Label.LabelStyle(titleFont, Color.WHITE);
        menuTitle = new Label(LanguageController.getText("audioOptionsTitle"), labelStyle);
        menuTable.add(menuTitle).center().row();

        divider = new TopMenuDivider("decorations", 9, 0.03f);
        menuTable.add(divider).size(1000, 64).center().row();

        Pixmap pixmapActive = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmapActive.setColor(Color.WHITE);
        pixmapActive.fill();
        blankTextureActive = new Texture(pixmapActive);
        pixmapActive.dispose();

        Pixmap pixmapInactive = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmapInactive.setColor(new Color(1, 1, 1, 0.25f));
        pixmapInactive.fill();
        blankTextureInactive = new Texture(pixmapInactive);
        pixmapInactive.dispose();

        Slider.SliderStyle sliderStyle = new Slider.SliderStyle();
        sliderStyle.background = new TextureRegionDrawable(new TextureRegion(blankTextureInactive));
        sliderStyle.knobBefore = new TextureRegionDrawable(new TextureRegion(blankTextureActive));
        sliderStyle.background.setMinHeight(3);
        sliderStyle.knobBefore.setMinHeight(3);

        Table masterVolumeRow = buildSlider("masterVolumeText", sliderStyle, 0);
        menuTable.add(masterVolumeRow).width(900).center().row();

        Table musicVolumeRow = buildSlider("musicVolumeText", sliderStyle, 1);
        menuTable.add(musicVolumeRow).width(900).center().row();

        Table soundVolumeRow = buildSlider("soundVolumeText", sliderStyle, 2);
        menuTable.add(soundVolumeRow).width(900).center().row();

        Table bottomWrapper = new Table();
        bottomWrapper.center().bottom().padBottom(70);
        bottomWrapper.defaults().padBottom(30);

        List<String> buttonNames = controller.getModel().getMenuNames();
        buttons = new TextButton[buttonNames.size()];

        for (int i = 0; i < buttonNames.size(); i++) {
            final int id = i;
            buttons[i] = new TextButton(LanguageController.getText(buttonNames.get(i)), buttonStyle);

            buttons[i].addListener(new InputListener() {
                @Override
                public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {
                    if (pointer == -1) controller.handleHover(id);
                }
            });

            buttons[i].addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    if (id == 0) {
                        controller.handleClicking(id);
                        refreshSliderPositions();
                        return;
                    }

                    fadeOutUI();
                    masterVolumeRow.setVisible(false);
                    musicVolumeRow.setVisible(false);
                    soundVolumeRow.setVisible(false);

                    divider.setReverse(() -> controller.handleClicking(id));
                }
            });

            bottomWrapper.add(buttons[i]).row();
        }

        stack.add(menuTable);
        stack.add(bottomWrapper);
    }

    private Table buildSlider(String text, Slider.SliderStyle sliderStyle, int audioType) {
        Table row = new Table();
        row.defaults().space(40);

        Label.LabelStyle labelStyle = new Label.LabelStyle(font, Color.WHITE);
        Label label = new Label(LanguageController.getText(text), labelStyle);
        row.add(label).left().width(250);

        Slider volumeSlider = new Slider(0.0f, 1.0f, 0.01f, false, sliderStyle);
        Label showedVolume = new Label("", labelStyle);

        if (audioType == 0) {
            masterSlider = volumeSlider;
            masterText = showedVolume;
        } else if (audioType == 1) {
            musicSlider = volumeSlider;
            musicText = showedVolume;
        } else {
            soundSlider = volumeSlider;
            soundText = showedVolume;
        }

        volumeSlider.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                float val = volumeSlider.getValue();
                showedVolume.setText(Math.round(val * 100) + "%");
                controller.handleVolumeChange(audioType, val);
            }
        });

        volumeSlider.addListener(new InputListener() {
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                return true;
            }

            @Override
            public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
                controller.saveAudioSettings();
                super.touchUp(event, x, y, pointer, button);
            }
        });

        row.add(volumeSlider).growX().padTop(10).padRight(20);
        row.add(showedVolume).width(80).right();

        float baseVol = (audioType == 0) ? appModel.getMasterVolume() : (audioType == 1) ? appModel.getMusicVolume() : appModel.getSoundVolume();
        volumeSlider.setValue(baseVol);
        showedVolume.setText(Math.round(baseVol * 100) + "%");

        return row;
    }

    private void refreshSliderPositions() {
        masterSlider.setValue(appModel.getMasterVolume());
        masterText.setText(Math.round(appModel.getMasterVolume() * 100) + "%");

        musicSlider.setValue(appModel.getMusicVolume());
        musicText.setText(Math.round(appModel.getMusicVolume() * 100) + "%");

        soundSlider.setValue(appModel.getSoundVolume());
        soundText.setText(Math.round(appModel.getSoundVolume() * 100) + "%");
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
        if (blankTextureActive != null) blankTextureActive.dispose();
        if (blankTextureInactive != null) blankTextureInactive.dispose();
    }
}
