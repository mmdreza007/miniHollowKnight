package io.github.hollow.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import io.github.hollow.Controllers.GuideController;
import io.github.hollow.models.AppModel;
import io.github.hollow.models.GuideEntry;

import java.util.List;

public class GuideMenuScreen extends BaseMenuScreen {
    private final GuideController controller;

    private BitmapFont nameFont;
    private BitmapFont descFont;
    private BitmapFont listFont;

    private Label nameLabel;
    private Label keybindLabel;
    private Label descriptionLabel;

    public GuideMenuScreen(GuideController controller, AppModel appModel) {
        super(appModel);
        this.controller = controller;
    }

    @Override
    protected void buildUI() {
        nameFont = new BitmapFont(Gdx.files.internal("font/titleFont.fnt"));
        descFont = new BitmapFont(Gdx.files.internal("font/tarjan.fnt"));
        listFont = new BitmapFont(Gdx.files.internal("font/tarjan.fnt"));

        Table root = new Table();
        root.setFillParent(true);
        root.pad(80);

        Table leftPanel = new Table();
        leftPanel.top().left();

        Label.LabelStyle nameStyle = new Label.LabelStyle(nameFont, Color.WHITE);
        Label.LabelStyle keyStyle = new Label.LabelStyle(descFont, Color.LIGHT_GRAY);
        Label.LabelStyle descStyle = new Label.LabelStyle(descFont, Color.WHITE);

        nameLabel = new Label("", nameStyle);
        nameLabel.setWrap(true);

        keybindLabel = new Label("", keyStyle);
        keybindLabel.setWrap(true);

        descriptionLabel = new Label("", descStyle);
        descriptionLabel.setWrap(true);

        leftPanel.add(nameLabel).width(480).left().row();
        leftPanel.add(keybindLabel).width(480).left().padTop(12).row();
        leftPanel.add(descriptionLabel).width(480).left().padTop(24).row();

        Table rightList = new Table();
        rightList.top().left();
        rightList.defaults().left().padBottom(10);

        TextButton.TextButtonStyle buttonStyle = new TextButton.TextButtonStyle();
        buttonStyle.font = listFont;
        buttonStyle.fontColor = Color.WHITE;
        buttonStyle.overFontColor = Color.LIGHT_GRAY;
        buttonStyle.downFontColor = Color.DARK_GRAY;

        List<GuideEntry> entries = controller.getEntries();
        buttons = new TextButton[entries.size()];

        for (int i = 0; i < entries.size(); i++) {
            final int index = i;
            buttons[i] = new TextButton(controller.getLocalizedName(index), buttonStyle);

            buttons[i].addListener(new InputListener() {
                @Override
                public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {
                    if (pointer == -1) {
                        controller.selectEntry(index);
                        refreshDetailPanel();
                    }
                }
            });

            buttons[i].addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    controller.selectEntry(index);
                    controller.activateSelected();
                    refreshDetailPanel();
                }
            });

            rightList.add(buttons[i]).row();
        }

        ScrollPane scrollPane = new ScrollPane(rightList);
        scrollPane.setScrollingDisabled(true, false);
        scrollPane.setFadeScrollBars(false);

        root.add(leftPanel).width(500).top().left().padRight(80);
        root.add(scrollPane).width(400).height(700).top().left();

        Table backBtnWrapper = new Table();
        backBtnWrapper.setFillParent(true);
        backBtnWrapper.center().bottom().padBottom(50);

        TextButton backBtn = new TextButton("BACK", buttonStyle);
        backBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                controller.back();
            }
        });
        backBtnWrapper.add(backBtn);

        stack.add(root);
        stack.add(backBtnWrapper);

        refreshDetailPanel();
    }

    private void refreshDetailPanel() {
        int index = controller.getSelectedIndex();
        nameLabel.setText(controller.getLocalizedName(index));

        String key = controller.getKeybindDisplay(index);
        keybindLabel.setText(key.isEmpty() ? "" : "Key: " + key);

        descriptionLabel.setText(controller.getLocalizedDescription(index));
    }

    @Override
    protected int getHoveredButtonId() {
        return controller.getSelectedIndex();
    }

    @Override
    public void dispose() {
        super.dispose();
        if (nameFont != null) nameFont.dispose();
        if (descFont != null) descFont.dispose();
        if (listFont != null) listFont.dispose();
    }
}
