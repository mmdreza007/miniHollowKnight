package io.github.hollow.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.g2d.ParticleEffect;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Stack;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import io.github.hollow.models.AppModel;
import io.github.hollow.ui.MenuPointer;

public abstract class BaseMenuScreen extends ScreenAdapter {
    protected final AppModel appModel;

    protected Stage stage;
    protected Stack stack;

    private Texture backgroundTexture;
    private Image backgroundImage;
    private Texture blankTexture;
    private ParticleEffect particleEffect;

    protected Button[] buttons;
    protected MenuPointer[] leftPointers;
    protected MenuPointer[] rightPointers;

    private final Vector2 stageCoords = new Vector2();

    private Cursor menuCursor;

    public BaseMenuScreen(AppModel appModel) {
        this.appModel = appModel;
    }

    @Override
    public void show() {
        stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);

        Gdx.input.setCursorCatched(false);

        Pixmap cursorPixmap = new Pixmap(Gdx.files.internal("pictures/cursor_32x32.png"));

        menuCursor = Gdx.graphics.newCursor(cursorPixmap, 0, 0);
        Gdx.graphics.setCursor(menuCursor);

        cursorPixmap.dispose();

        stack = new Stack();
        stack.setFillParent(true);

        backgroundTexture = new Texture(Gdx.files.internal(appModel.getCurrentTheme().getColorPath()));
        backgroundImage = new Image(backgroundTexture);
        stack.add(backgroundImage);

        particleEffect = new ParticleEffect();
        particleEffect.load(Gdx.files.internal("particles/void_particles.p"), Gdx.files.internal("particles"));
        particleEffect.setPosition(Gdx.graphics.getWidth() / 2f, Gdx.graphics.getHeight() / 2f);
        particleEffect.start();

        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        blankTexture = new Texture(pixmap);
        pixmap.dispose();

        buildUI();

        stage.addActor(stack);

        if (buttons != null) {
            leftPointers = new MenuPointer[buttons.length];
            rightPointers = new MenuPointer[buttons.length];
            for (int i = 0; i < buttons.length; i++) {
                leftPointers[i] = new MenuPointer("pointer", 10, 0.02f);
                leftPointers[i].setSize(32, 32);
                rightPointers[i] = new MenuPointer("pointer", 10, 0.02f);
                rightPointers[i].setSize(32, 32);
                rightPointers[i].setFlipX(true);

                stage.addActor(leftPointers[i]);
                stage.addActor(rightPointers[i]);
            }
        }
    }

    protected abstract void buildUI();

    protected abstract int getHoveredButtonId();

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

        float blackOverlayAlpha = 1 - appModel.getBrightness();
        stage.getBatch().setColor(0, 0, 0, blackOverlayAlpha);
        stage.getBatch().draw(blankTexture, 0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        stage.getBatch().setColor(Color.WHITE);
        stage.getBatch().end();

        updatePointers();
    }

    private void updatePointers() {
        if (buttons == null) return;
        int activeId = getHoveredButtonId();

        for (int i = 0; i < buttons.length; i++) {
            if (buttons[i] == null) continue;

            stageCoords.set(0, 0);
            buttons[i].localToStageCoordinates(stageCoords);

            leftPointers[i].setPosition(
                stageCoords.x - leftPointers[i].getWidth() - 15,
                stageCoords.y + buttons[i].getHeight() / 2 - leftPointers[i].getHeight() / 2
            );
            rightPointers[i].setPosition(
                stageCoords.x + buttons[i].getWidth() + 15,
                stageCoords.y + buttons[i].getHeight() / 2 - rightPointers[i].getHeight() / 2
            );

            if (i == activeId) {
                leftPointers[i].animateIn();
                rightPointers[i].animateIn();
            } else {
                leftPointers[i].animateOut();
                rightPointers[i].animateOut();
            }
        }
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
        if (particleEffect != null) particleEffect.setPosition(width / 2f, height / 2f);
    }

    @Override
    public void dispose() {
        stage.dispose();
        if (backgroundTexture != null) backgroundTexture.dispose();
        if (blankTexture != null) blankTexture.dispose();
        if (particleEffect != null) particleEffect.dispose();
        if (leftPointers != null) {
            for (int i = 0; i < leftPointers.length; i++) {
                if(leftPointers[i] != null) leftPointers[i].dispose();
                if(rightPointers[i] != null) rightPointers[i].dispose();
            }
        }
        if (menuCursor != null) {
            menuCursor.dispose();
        }
    }

    protected void applyTheme() {
        Texture newTexture = new Texture(Gdx.files.internal(appModel.getCurrentTheme().getColorPath()));

        backgroundImage.setDrawable(new TextureRegionDrawable(new TextureRegion(newTexture)));

        if (backgroundTexture != null) {
            backgroundTexture.dispose();
        }
        backgroundTexture = newTexture;
    }
}
