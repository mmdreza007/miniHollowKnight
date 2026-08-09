package io.github.hollow.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.viewport.FitViewport;
import io.github.hollow.Controllers.LanguageController;

public class PauseOverlay {
    private final Stage stage;
    private final Texture texture;
    private final BitmapFont font;
    private final BitmapFont titleFont;
    private boolean visible = false;

    public interface PauseMenuListener {
        void onResume();
        void onOptions();
        void onGuide();
        void onQuit();
    }

    public PauseOverlay(FitViewport viewport, final PauseMenuListener listener) {
        this.stage = new Stage(viewport);

        font = new BitmapFont(Gdx.files.internal("font/tarjan.fnt"));
        titleFont = new BitmapFont(Gdx.files.internal("font/titleFont.fnt"));

        Stack stack = new Stack();
        stack.setFillParent(true);

        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(new Color(0, 0, 0, 0.6f));
        pixmap.fill();
        texture = new Texture(pixmap);
        pixmap.dispose();

        Image overlay = new Image(texture);
        stack.add(overlay);

        TextButton.TextButtonStyle buttonStyle = new TextButton.TextButtonStyle();
        buttonStyle.font = font;
        buttonStyle.fontColor = Color.WHITE;
        buttonStyle.overFontColor = Color.LIGHT_GRAY;
        buttonStyle.downFontColor = Color.DARK_GRAY;

        Table table = new Table();
        table.setFillParent(true);
        table.center();
        table.defaults().spaceBottom(30);


        Label.LabelStyle labelStyle = new Label.LabelStyle(titleFont, Color.WHITE);
        Label titleLabel = new Label(LanguageController.getText("pausedText"), labelStyle);
        table.add(titleLabel).padBottom(50).row();

        TextButton resumeButton = new TextButton(LanguageController.getText("resumeBtn"), buttonStyle);
        resumeButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                listener.onResume();
            }
        });
        table.add(resumeButton).row();

        TextButton optionsBtn = new TextButton(LanguageController.getText("optionsBtn"), buttonStyle);
        optionsBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                listener.onOptions();
            }
        });
        table.add(optionsBtn).row();

        TextButton guideBtn = new TextButton(LanguageController.getText("guideBtn"), buttonStyle);
        guideBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                listener.onGuide();
            }
        });
        table.add(guideBtn).row();

        TextButton quitBtn = new TextButton(LanguageController.getText("quitToMenuBtn"), buttonStyle);
        quitBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                listener.onQuit();
            }
        });
        table.add(quitBtn).row();

        stack.add(table);
        stage.addActor(stack);
    }

    public void setVisible(boolean visible) {
        this.visible = visible;
        if(visible) {
            Gdx.input.setInputProcessor(stage);
            Gdx.input.setCursorCatched(false);
            Gdx.graphics.setSystemCursor(com.badlogic.gdx.graphics.Cursor.SystemCursor.Arrow);
        }
    }

    public boolean isVisible() {
        return visible;
    }

    public void updateAndDraw(float delta) {
        if (!visible) return;
        stage.act(delta);
        stage.draw();
    }

    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    public void dispose() {
        stage.dispose();
        texture.dispose();
        font.dispose();
        titleFont.dispose();
    }
}
