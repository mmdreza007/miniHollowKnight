package io.github.hollow.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Cursor;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.viewport.FitViewport;

public class BossDefeatOverlay {
    private final Stage stage;

    private Cursor menuCursor;

    private final Texture texture;
    private final BitmapFont font;
    private final BitmapFont titleFont;
    private boolean visible = false;

    private final Label deathsLabel;
    private final Label killsLabel;
    private final Label timeLabel;

    public interface EndMenuListener {
        void onReset();
        void onBackToMainMenu();
    }

    public BossDefeatOverlay(FitViewport viewport, final EndMenuListener listener) {
        this.stage = new Stage(viewport);

        Pixmap cursorPixmap = new Pixmap(Gdx.files.internal("pictures/cursor_32x32.png"));
        menuCursor = Gdx.graphics.newCursor(cursorPixmap, 0, 0);
        Gdx.graphics.setCursor(menuCursor);
        cursorPixmap.dispose();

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
        Label.LabelStyle statLabelStyle = new Label.LabelStyle(font, Color.WHITE);

        Label titleLabel = new Label("BOSS DEFEATED", labelStyle);
        table.add(titleLabel).padBottom(50).row();

        deathsLabel = new Label("Deaths: 0", statLabelStyle);
        table.add(deathsLabel).row();

        killsLabel = new Label("Kills: 0", statLabelStyle);
        table.add(killsLabel).row();

        timeLabel = new Label("Time: 0h 0m 0s", statLabelStyle);
        table.add(timeLabel).padBottom(50).row();

        TextButton resetButton = new TextButton("RESET", buttonStyle);
        resetButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                listener.onReset();
            }
        });
        table.add(resetButton).row();

        TextButton backButton = new TextButton("MAIN MENU", buttonStyle);
        backButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                listener.onBackToMainMenu();
            }
        });
        table.add(backButton).row();

        stack.add(table);
        stage.addActor(stack);
    }

    public void setStats(int deathCount, int killCount, String timeSpentStr) {
        deathsLabel.setText("Deaths: " + deathCount);
        killsLabel.setText("Kills: " + killCount);
        timeLabel.setText("Time: " + timeSpentStr);
    }

    public void setVisible(boolean visible) {
        this.visible = visible;
        if(visible) {
            Gdx.input.setInputProcessor(stage);
            Gdx.input.setCursorCatched(false);
            Gdx.graphics.setCursor(menuCursor);
        }
        else {
            Gdx.graphics.setSystemCursor(Cursor.SystemCursor.Arrow);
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
        menuCursor.dispose();
    }
}
