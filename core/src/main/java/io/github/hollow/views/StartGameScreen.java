package io.github.hollow.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import io.github.hollow.Controllers.AudioController;
import io.github.hollow.Controllers.LanguageController;
import io.github.hollow.Controllers.StartGameController;
import io.github.hollow.models.AppModel;
import io.github.hollow.models.Save;
import io.github.hollow.models.StartMenuModel;
import io.github.hollow.ui.MenuPointer;
import io.github.hollow.ui.TopMenuDivider;
import io.github.hollow.ui.UiManager;

public class StartGameScreen implements Screen {
    private final StartMenuModel model;
    private final StartGameController controller;
    private final AudioController audioController;
    private final LanguageController languageController;

    private Texture blankTexture;
    private float blackOverlayAlpha = 0;

    private Stage stage;
    private Texture backgroundTexture;
    private BitmapFont font;
    private BitmapFont titleFont;
    private BitmapFont smallFont;

    private Label menuTitle;
    private Button[] buttons;

    private MenuPointer[] leftPointers;
    private MenuPointer[] rightPointers;

    private TopMenuDivider divider;

    private final Vector2 stageCoords = new Vector2();

    public StartGameScreen() {
        model = new StartMenuModel(AppModel.getInstance().getSaves());
        controller = new StartGameController(model);
        languageController = new LanguageController();
        audioController = new AudioController();
    }

    @Override
    public void show() {
        audioController.run();

        stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);

        font = new BitmapFont(Gdx.files.internal("font/tarjan.fnt"));
        titleFont = new BitmapFont(Gdx.files.internal("font/titleFont.fnt"));
        smallFont = new BitmapFont(Gdx.files.internal("font/smallFont.fnt"));

        Stack stack = new Stack();
        stack.setFillParent(true);

        Texture backgroundTexture = new Texture(Gdx.files.internal("background/blue.jpg"));
        Image background = new Image(backgroundTexture);

        stack.add(background);

        Table topWrapper = new Table();
        topWrapper.setFillParent(true);
        topWrapper.center().top().padTop(100);
        topWrapper.defaults().padBottom(10);

        Label.LabelStyle labelStyle = new Label.LabelStyle();
        labelStyle.font = titleFont;
        labelStyle.fontColor = Color.WHITE;

        menuTitle = new Label(languageController.getText("startGameTitle"), labelStyle);
        topWrapper.add(menuTitle).center().row();

        divider = new TopMenuDivider("decorations", 9, 0.03f);
        topWrapper.add(divider).size(1000, 64).center().row();

        Table bottomWrapper = new Table();
        bottomWrapper.center().bottom().padBottom(50);

        TextButton.TextButtonStyle backBtnStyle = new TextButton.TextButtonStyle();
        backBtnStyle.font = font;
        backBtnStyle.fontColor = Color.WHITE;
        backBtnStyle.overFontColor = Color.LIGHT_GRAY;
        backBtnStyle.downFontColor = Color.DARK_GRAY;

        Save[] saves = model.getSaves();

        buttons = new Button[saves.length * 2 + 1];
        leftPointers = new MenuPointer[saves.length * 2 + 1];
        rightPointers = new MenuPointer[saves.length * 2 + 1];

        Table savesTable = new Table();
        savesTable.center().top().padTop(250);
        savesTable.defaults().pad(10, 60, 10, 60).size(800, 130);

        for (int i = 0; i < saves.length; i++) {
            Button.ButtonStyle buttonStyle = new Button.ButtonStyle();

            if(saves[i] != null) {
                Texture saveSlotTexture = controller.getBackgroundTexture(i);
                buttonStyle.up = new TextureRegionDrawable(new TextureRegion(saveSlotTexture));
            }

            final int id = i*2;

            buttons[id] = new Button(buttonStyle);
            buttons[id].left().pad(20);

            Label slotNumber = new Label((i+1) + ".", new Label.LabelStyle(titleFont, Color.WHITE));
            buttons[id].add(slotNumber).padRight(20);

            if (saves[i] == null) {
                slotNumber.setText((i+1) + ".   " + languageController.getText("newGame"));
            }
            else {
                Label topLeft = new Label(controller.getBiomeName(i), new Label.LabelStyle(smallFont, Color.WHITE));
                Table topLeftTable = new Table();
                topLeftTable.add(topLeft).left().top();

                Label bottomRight = new Label(controller.getTime(i), new Label.LabelStyle(smallFont, Color.WHITE));
                Table bottonRightTable = new Table();
                bottonRightTable.add(bottomRight).right().bottom();

                buttons[id].add(topLeftTable).expandX().expandY().left().top();
                buttons[id].add(bottonRightTable).expandY().right().bottom();
            }

            buttons[id].addListener(new InputListener() {
                @Override
                public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {
                    controller.handleHover(id);
                }
            });

            buttons[id].addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    for (int j = 0; j < buttons.length; j++) {
                        if(leftPointers[j] != null) {
                            leftPointers[j].setVisible(false);
                            rightPointers[j].setVisible(false);
                            buttons[j].addAction(Actions.fadeOut(0.2f));
                        }
                    }
                    menuTitle.addAction(Actions.fadeOut(0.2f));
                    divider.setReverse(() -> controller.handleClicking(id));
                }
            });

            leftPointers[id] = new MenuPointer("pointer", 10, 0.02f);
            leftPointers[id].setSize(32, 32);

            rightPointers[id] = new MenuPointer("pointer", 10, 0.02f);
            rightPointers[id].setSize(32, 32);
            rightPointers[id].setFlipX(true);

            savesTable.add(buttons[id]);
            if(saves[i] != null) {
                buttons[id+1] = new TextButton(languageController.getText("clearSaveBtn"), backBtnStyle);
                savesTable.add(buttons[id+1]).size(150, 50);

                leftPointers[id+1] = new MenuPointer("pointer", 10, 0.02f);
                leftPointers[id+1].setSize(32, 32);

                rightPointers[id+1] = new MenuPointer("pointer", 10, 0.02f);
                rightPointers[id+1].setSize(32, 32);
                rightPointers[id+1].setFlipX(true);

                buttons[id+1].addListener(new InputListener() {
                    @Override
                    public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {
                        controller.handleHover(id+1);
                    }
                });

                buttons[id+1].addListener(new ClickListener() {
                    @Override
                    public void clicked(InputEvent event, float x, float y) {
                        controller.handleClicking(id+1);
                        UiManager.setScreen(new StartGameScreen());
                    }
                });
            }
            savesTable.row();
        }

        buttons[8] = new TextButton(languageController.getText("backBtn"), backBtnStyle);
        buttons[8].addListener(new InputListener() {
            @Override
            public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {
                controller.handleHover(8);
            }
        });
        buttons[8].addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                for (int j = 0; j < buttons.length; j++) {
                    if(leftPointers[j] != null) {
                        leftPointers[j].setVisible(false);
                        rightPointers[j].setVisible(false);
                        buttons[j].addAction(Actions.fadeOut(0.2f));
                    }
                }
                menuTitle.addAction(Actions.fadeOut(0.2f));
                divider.setReverse(() -> UiManager.setScreen(new MainMenuScreen()));
            }
        });

        leftPointers[8] = new MenuPointer("pointer", 10, 0.02f);
        leftPointers[8].setSize(32, 32);

        rightPointers[8] = new MenuPointer("pointer", 10, 0.02f);
        rightPointers[8].setSize(32, 32);
        rightPointers[8].setFlipX(true);

        bottomWrapper.add(buttons[8]);

        stack.add(topWrapper);
        stack.add(savesTable);
        stack.add(bottomWrapper);
        stage.addActor(stack);

        for(int i = 0; i < saves.length * 2 + 1; i++) {
            if(leftPointers[i] != null) {
                stage.addActor(leftPointers[i]);
                stage.addActor(rightPointers[i]);
            }
        }

        stage.act(0);

        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        blankTexture = new Texture(pixmap);
        pixmap.dispose();
    }

//    private Table showSave(Save save) {
//        if(save == null) {
//
//        }
//    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        stage.act(delta);
        stage.draw();

        stage.getBatch().setProjectionMatrix(stage.getCamera().combined);

        stage.getBatch().begin();

        blackOverlayAlpha = 1 - AppModel.getInstance().getBrightness();

        stage.getBatch().setColor(0, 0, 0, blackOverlayAlpha);
        stage.getBatch().draw(blankTexture, 0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        stage.getBatch().setColor(Color.WHITE);

        stage.getBatch().end();

        int activeId = model.getHoveredButton();

        for(int i = 0; i < buttons.length; i++) {
            if(buttons[i] == null)
                continue;

            Button button = buttons[i];

            stageCoords.set(0, 0);
            button.localToStageCoordinates(stageCoords);

            leftPointers[i].setPosition(
                stageCoords.x - leftPointers[i].getWidth() - 15,
                stageCoords.y + button.getHeight() / 2 - leftPointers[i].getHeight() / 2
            );

            rightPointers[i].setPosition(
                stageCoords.x + button.getWidth() + 15,
                stageCoords.y + button.getHeight() / 2 - rightPointers[i].getHeight() / 2
            );

            if(i == activeId) {
                leftPointers[i].animateIn();
                rightPointers[i].animateIn();
            }
            else {
                leftPointers[i].animateOut();
                rightPointers[i].animateOut();
            }
        }
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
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

    }
}
