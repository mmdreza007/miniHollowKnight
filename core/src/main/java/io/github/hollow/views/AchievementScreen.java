package io.github.hollow.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import io.github.hollow.Controllers.AchievementController;
import io.github.hollow.Controllers.LanguageController;
import io.github.hollow.models.enums.Achievement;

import java.util.ArrayList;
import java.util.List;

public class AchievementScreen implements Screen {
    private final AchievementController controller;

    private Stage stage;
    private BitmapFont titleFont;
    private BitmapFont descFont;
    private BitmapFont headerFont;
    private Texture lockTexture;
    private final List<Texture> loadedIcons = new ArrayList<>();

    public AchievementScreen(AchievementController controller) {
        this.controller = controller;
    }

    @Override
    public void show() {
        stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);

        titleFont = new BitmapFont(Gdx.files.internal("font/tarjan.fnt"));
        descFont = new BitmapFont(Gdx.files.internal("font/tarjan.fnt"));
        descFont.getData().setScale(0.7f);
        headerFont = new BitmapFont(Gdx.files.internal("font/tarjan.fnt"));
        headerFont.getData().setScale(1.3f);

//        lockTexture = new Texture(Gdx.files.internal("pictures/achievements/lock.png"));

        Table root = new Table();
        root.setFillParent(true);
        root.top();
        stage.addActor(root);

        Label.LabelStyle headerStyle = new Label.LabelStyle(headerFont, Color.WHITE);
        root.add(new Label(LanguageController.getText("achievement.screenTitle"), headerStyle))
            .padTop(50).padBottom(30).row();

        Table grid = new Table();
        grid.defaults().pad(15);

        int column = 0;
        for (Achievement achievement : controller.getAchievements()) {
            grid.add(buildCard(achievement)).size(360, 140);
            if (++column % 3 == 0) grid.row();
        }

        ScrollPane scrollPane = new ScrollPane(grid);
        scrollPane.setScrollingDisabled(true, false);
        root.add(scrollPane).expand().fill().padLeft(40).padRight(40).row();

        TextButton.TextButtonStyle buttonStyle = new TextButton.TextButtonStyle();
        buttonStyle.font = titleFont;
        buttonStyle.fontColor = Color.WHITE;
        buttonStyle.overFontColor = Color.LIGHT_GRAY;
        buttonStyle.downFontColor = Color.DARK_GRAY;

        TextButton backButton = new TextButton(LanguageController.getText("backBtn"), buttonStyle);
        backButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                controller.onBackClicked();
            }
        });
        root.add(backButton).padTop(20).padBottom(40);
    }

    private Table buildCard(Achievement achievement) {
        boolean unlocked = controller.isUnlocked(achievement);

        Texture iconTexture = new Texture(Gdx.files.internal(achievement.getIconPath()));
        loadedIcons.add(iconTexture);

        Table card = new Table();

        Stack iconStack = new Stack();
        Image icon = new Image(iconTexture);
        if (!unlocked) {
            icon.setColor(0.4f, 0.4f, 0.4f, 0.45f); // gray + lower alpha
        }
        iconStack.add(icon);

//        if (!unlocked) {
//            iconStack.add(new Image(lockTexture)); // lock drawn in front
//        }

        card.add(iconStack).size(96, 96).padRight(15);

        Table textColumn = new Table();

        Label.LabelStyle titleStyle = new Label.LabelStyle(titleFont, unlocked ? Color.WHITE : Color.GRAY);
        Label titleLabel = new Label(achievement.getTitle(), titleStyle);
        titleLabel.setWrap(true);
        textColumn.add(titleLabel).width(220).left().row();

        Label.LabelStyle descStyle = new Label.LabelStyle(descFont, unlocked ? Color.LIGHT_GRAY : Color.DARK_GRAY);
        Label descLabel = new Label(achievement.getDescription(), descStyle);
        descLabel.setWrap(true);
        textColumn.add(descLabel).width(220).left().padTop(6);

        card.add(textColumn).left();
        return card;
    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(0.04f, 0.05f, 0.12f, 1f);
        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    @Override
    public void dispose() {
        stage.dispose();
        titleFont.dispose();
        descFont.dispose();
        headerFont.dispose();
//        lockTexture.dispose();
        for (Texture t : loadedIcons) t.dispose();
    }
}
