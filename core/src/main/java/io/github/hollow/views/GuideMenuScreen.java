package io.github.hollow.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import io.github.hollow.Controllers.GuideController;
import io.github.hollow.Controllers.LanguageController;
import io.github.hollow.models.AppModel;
import io.github.hollow.models.GuideEntry;

import java.util.List;

public class GuideMenuScreen extends BaseMenuScreen {
    private final GuideController controller;

    private BitmapFont font;
    private BitmapFont titleFont;
    private BitmapFont descriptionFont;

    private int hoveredIndex = 0;

    private Label nameLabel;
    private Label descriptionLabel;
    private Label keybindLabel;

    public GuideMenuScreen(GuideController controller, AppModel appModel) {
        super(appModel);
        this.controller = controller;
    }

    @Override
    protected void buildUI() {
        font = new BitmapFont(Gdx.files.internal("font/tarjan.fnt"));
        titleFont = new BitmapFont(Gdx.files.internal("font/titleFont.fnt"));
        descriptionFont = new BitmapFont(Gdx.files.internal("font/tarjan.fnt"));

        Table root = new Table();
        root.setFillParent(true);
        root.pad(60, 260, 60, 100);
        stack.add(root);

        Label.LabelStyle titleStyle = new Label.LabelStyle(titleFont, Color.WHITE);
        Label titleLabel = new Label(LanguageController.getText("guideTitle"), titleStyle);
        root.add(titleLabel).colspan(2).padBottom(40).row();

        Table content = new Table();
        root.add(content).expand().fill().row();

        TextButton.TextButtonStyle buttonStyle = new TextButton.TextButtonStyle();
        buttonStyle.font = font;
        buttonStyle.fontColor = Color.WHITE;
        buttonStyle.overFontColor = Color.LIGHT_GRAY;
        buttonStyle.downFontColor = Color.DARK_GRAY;

        Table listTable = new Table();
        listTable.top();
        listTable.defaults().left().spaceBottom(12);

        List<GuideEntry> entries = controller.getEntries();
        buttons = new TextButton[entries.size()];

        for (int i = 0; i < entries.size(); i++) {
            final int index = i;
            buttons[i] = new TextButton(controller.getLocalizedName(index), buttonStyle);

            buttons[i].addListener(new InputListener() {
                @Override
                public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {
                    if (pointer == -1) {
                        hoveredIndex = index;
                        controller.selectEntry(index);
                        refreshDetailPanel();
                    }
                }
            });

            buttons[i].addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    controller.selectEntry(index);
                    refreshDetailPanel();
                    if (controller.isCheat(index)) {
                        controller.activateSelected();
                    }
                }
            });

            listTable.add(buttons[i]).row();
        }

        ScrollPane scrollPane = new ScrollPane(listTable);
        scrollPane.setFadeScrollBars(false);
        content.add(scrollPane).width(420).expandY().fillY().padRight(60);

        Table detailTable = new Table();
        detailTable.top().left();

        Label.LabelStyle nameStyle = new Label.LabelStyle(font, Color.WHITE);
        nameLabel = new Label("", nameStyle);
        nameLabel.setFontScale(1.3f);
        detailTable.add(nameLabel).left().padBottom(20).row();

        Label.LabelStyle descriptionStyle = new Label.LabelStyle(descriptionFont, Color.LIGHT_GRAY);
        descriptionLabel = new Label("", descriptionStyle);
        descriptionLabel.setWrap(true);
        descriptionLabel.setAlignment(Align.topLeft);
        detailTable.add(descriptionLabel).width(500).padBottom(30).row();

        Label.LabelStyle keybindStyle = new Label.LabelStyle(font, Color.GOLD);
        keybindLabel = new Label("", keybindStyle);
        detailTable.add(keybindLabel).left().row();

        content.add(detailTable).expand().fill().top();

        TextButton backButton = new TextButton(LanguageController.getText("backBtn"), buttonStyle);
        backButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                controller.back();
            }
        });
        root.add(backButton).padTop(30);

        refreshDetailPanel();
    }

    private void refreshDetailPanel() {
        int index = controller.getSelectedIndex();
        nameLabel.setText(controller.getLocalizedName(index));
        descriptionLabel.setText(controller.getLocalizedDescription(index));

        String keybind = controller.getKeybindDisplay(index);
        if (keybind.isEmpty()) {
            keybindLabel.setText(LanguageController.getText("guideActivateHint"));
        } else {
            keybindLabel.setText(LanguageController.getText("guideKeyLabel") + keybind);
        }
    }

    @Override
    protected int getHoveredButtonId() {
        return hoveredIndex;
    }

    @Override
    public void dispose() {
        super.dispose();
        if (font != null) font.dispose();
        if (titleFont != null) titleFont.dispose();
        if (descriptionFont != null) descriptionFont.dispose();
    }
}
