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
import io.github.hollow.Controllers.LanguageController;
import io.github.hollow.Controllers.MainMenuController;
import io.github.hollow.models.AppModel;
import io.github.hollow.models.ButtonMenuModel;
import io.github.hollow.models.enums.Music;
import io.github.hollow.ui.MenuPointer;

import java.util.Arrays;
import java.util.List;

public class MainMenuScreen extends BaseMenuScreen {
    private final MainMenuController controller;
    private Texture logoTexture;
    private BitmapFont font;

    public MainMenuScreen(MainMenuController controller, AppModel appModel) {
        super(appModel);
        this.controller = controller;
    }

    @Override
    protected void buildUI() {
        logoTexture = new Texture(Gdx.files.internal("logo/logo.png"));
        font = new BitmapFont(Gdx.files.internal("font/tarjan.fnt"));

        Table topTable = new Table();
        topTable.setFillParent(true);
        topTable.center().top().padTop(80);
        topTable.add(new Image(logoTexture)).size(900, 411);

        stack.add(topTable);

        TextButton.TextButtonStyle buttonStyle = new TextButton.TextButtonStyle();
        buttonStyle.font = font;
        buttonStyle.fontColor = Color.WHITE;
        buttonStyle.overFontColor = Color.LIGHT_GRAY;
        buttonStyle.downFontColor = Color.DARK_GRAY;

        Table menuTable = new Table();
        menuTable.setFillParent(true);
        menuTable.center().bottom().padBottom(120);
        menuTable.defaults().spaceBottom(30);

        List<String> buttonNames = controller.getMenuNames();
        buttons = new TextButton[buttonNames.size()];

        for (int i = 0; i < buttonNames.size(); i++) {
            final int index = i;
            buttons[i] = new TextButton(controller.getLocalizedButtonName(index), buttonStyle);

            buttons[i].addListener(new InputListener() {
                @Override
                public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {
                    if (pointer == -1) controller.setHovered(index);
                }
            });

            buttons[i].addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    controller.handleClicking(index);
                }
            });

            menuTable.add(buttons[i]).center().bottom().row();
        }
        stack.add(menuTable);
    }

    @Override
    protected int getHoveredButtonId() {
        return controller.getHovered();
    }

    @Override
    public void dispose() {
        super.dispose();
        if (logoTexture != null) logoTexture.dispose();
        if (font != null) font.dispose();
    }
}
