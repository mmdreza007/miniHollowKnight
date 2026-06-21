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
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Stack;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import io.github.hollow.Controllers.AudioController;
import io.github.hollow.Controllers.LanguageController;
import io.github.hollow.Controllers.MainMenuController;
import io.github.hollow.models.AppModel;
import io.github.hollow.models.MainMenuModel;
import io.github.hollow.ui.MenuPointer;

public class OptionsMenuScreen implements Screen {
    private final AudioController audioController;
    private final LanguageController languageController;

    private Texture blankTexture;
    private float blackOverlayAlpha = 0;

    private Stage stage;
    private Texture backgroundTexture;
    private BitmapFont font;

    private ParticleEffect particleEffect;

    public OptionsMenuScreen() {
        this.audioController = new AudioController();
        this.languageController = new LanguageController();
    }

    @Override
    public void show() {
        audioController.run();

        stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);

        Stack stack = new Stack();
        stack.setFillParent(true);

        backgroundTexture = new Texture(Gdx.files.internal("background/blue.jpg"));
        Image background = new Image(backgroundTexture);

        stack.add(background);

        font = new BitmapFont(Gdx.files.internal("font/tarjan.fnt"));

        TextButton.TextButtonStyle buttonStyle = new TextButton.TextButtonStyle();
        buttonStyle.font = font;
        buttonStyle.fontColor = Color.WHITE;
        buttonStyle.overFontColor = Color.LIGHT_GRAY;
        buttonStyle.downFontColor = Color.DARK_GRAY;

        stage.addActor(stack);

        stage.act(0);

        particleEffect = new ParticleEffect();
        particleEffect.load(
            Gdx.files.internal("particles/void_particles.p"),
            Gdx.files.internal("particles")
        );
        particleEffect.setPosition(Gdx.graphics.getWidth() / 2f, Gdx.graphics.getHeight() / 2f);
        particleEffect.start();

        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        blankTexture = new Texture(pixmap);
        pixmap.dispose();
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

        blackOverlayAlpha = 1 - AppModel.getInstance().getBrightness();

        stage.getBatch().setColor(0, 0, 0, blackOverlayAlpha);
        stage.getBatch().draw(blankTexture, 0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        stage.getBatch().setColor(Color.WHITE);

        stage.getBatch().end();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
        if(particleEffect != null) {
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
        if (backgroundTexture != null)
            backgroundTexture.dispose();
        if (font != null)
            font.dispose();
        if(particleEffect != null)
            particleEffect.dispose();
        if(blankTexture != null)
            blankTexture.dispose();
    }
}
