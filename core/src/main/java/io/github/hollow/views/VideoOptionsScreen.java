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
import io.github.hollow.Controllers.LanguageController;
import io.github.hollow.Controllers.VideoOptionsController;
import io.github.hollow.models.AppModel;
import io.github.hollow.ui.TopMenuDivider;

import java.util.List;

public class VideoOptionsScreen extends BaseMenuScreen {
    private final VideoOptionsController controller;

    private Texture blankTextureInactive;
    private Texture brightnessPictureTexture;
    private BitmapFont font;
    private BitmapFont titleFont;

    private Label menuTitle;
    private TopMenuDivider divider;

    private Slider brightnessSlider;
    private Label brightnessText;

    public VideoOptionsScreen(VideoOptionsController controller, AppModel appModel) {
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

        Label.LabelStyle labelStyle = new Label.LabelStyle(titleFont, Color.WHITE);
        menuTitle = new Label(LanguageController.getText("videoOptionsTitle"), labelStyle);
        menuTable.add(menuTitle).center().row();

        divider = new TopMenuDivider("decorations", 9, 0.03f);
        menuTable.add(divider).size(1000, 64).center().row();

        brightnessPictureTexture = new Texture(Gdx.files.internal("pictures/brightness_image.png"));
        Image brightnessPicture = new Image(brightnessPictureTexture);
        menuTable.add(brightnessPicture).size(600, 270).center().padBottom(20).row();

        Table sliderRow = buildSliderRow();
        menuTable.add(sliderRow).width(900).center().row();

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
                        refreshSliderValues();
                        return;
                    }

                    fadeOutUI();
                    brightnessPicture.setVisible(false);
                    sliderRow.setVisible(false);
                    divider.setReverse(() -> controller.handleClicking(id));
                }
            });

            bottomWrapper.add(buttons[i]).row();
        }

        stack.add(menuTable);
        stack.add(bottomWrapper);
    }

    private Table buildSliderRow() {
        Table row = new Table();
        row.defaults().space(40);

        Label.LabelStyle labelStyle = new Label.LabelStyle(font, Color.WHITE);
        Label label = new Label(LanguageController.getText("brightnessText"), labelStyle);
        row.add(label).left();

        Pixmap pixmapInactive = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmapInactive.setColor(new Color(1, 1, 1, 0.25f));
        pixmapInactive.fill();
        blankTextureInactive = new Texture(pixmapInactive);
        pixmapInactive.dispose();

        Pixmap pixmapActive = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmapActive.setColor(Color.WHITE);
        pixmapActive.fill();
        Texture activeTmp = new Texture(pixmapActive);
        pixmapActive.dispose();

        TextureRegionDrawable activeDraw = new TextureRegionDrawable(new TextureRegion(activeTmp));
        TextureRegionDrawable inactiveDraw = new TextureRegionDrawable(new TextureRegion(blankTextureInactive));

        Slider.SliderStyle sliderStyle = new Slider.SliderStyle();
        sliderStyle.background = inactiveDraw;
        sliderStyle.knobBefore = activeDraw;
        sliderStyle.background.setMinHeight(3);
        sliderStyle.knobBefore.setMinHeight(3);

        brightnessSlider = new Slider(0.0f, 1.0f, 0.01f, false, sliderStyle);
        brightnessText = new Label("", labelStyle);

        refreshSliderValues();

        brightnessSlider.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                float val = brightnessSlider.getValue();
                int percent = Math.round((val * 0.8f + 0.2f) * 100);
                brightnessText.setText(percent + "%");
                controller.handleBrightnessChange(val);
            }
        });

        row.add(brightnessSlider).growX().padTop(10).padRight(20);
        row.add(brightnessText).width(80).right();

        return row;
    }

    private void refreshSliderValues() {
        float currentBrightness = appModel.getBrightness();
        float sliderValue = (currentBrightness - 0.2f) / 0.8f;
        brightnessSlider.setValue(Math.min(1f, Math.max(0f, sliderValue)));
        brightnessText.setText(Math.round(currentBrightness * 100) + "%");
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
        if (blankTextureInactive != null) blankTextureInactive.dispose();
        if (brightnessPictureTexture != null) brightnessPictureTexture.dispose();
    }
}
