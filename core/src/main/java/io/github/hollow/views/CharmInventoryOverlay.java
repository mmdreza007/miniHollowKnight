package io.github.hollow.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.viewport.FitViewport;
import io.github.hollow.Controllers.CharmController;
import io.github.hollow.Controllers.LanguageController;
import io.github.hollow.models.enums.Charm;
import io.github.hollow.models.enums.Language;

import java.time.temporal.TemporalQueries;

public class CharmInventoryOverlay {
    private final Stage stage;
    private final Texture texture;
    private final BitmapFont titleFont;
    private final BitmapFont font;
    private boolean visible = false;

    private final Texture whiteNotch;
    private final Texture blackNotch;
    private final Texture backboardTexture;

    private Image infoCharmImage;
    private Label infoCharmName;
    private Label infoCharmDescription;
    private Table infoCharmTable;

    private final int maxNotches = 3;
    private int equippedNotchesCount = 0;
    private final Array<Charm> equippedCharms = new Array<>();

    private Table equippedCharmsDisplayRow;
    private Table notchesDisplayRow;
    private Table charmsGrid;
    private Table leftPane;

    private Texture infoTexture;
    private final Array<Texture> equippedTextures = new Array<>();
    private final Array<Texture> gridTextures = new Array<>();

    private final CharmController controller;

    private final OrthographicCamera camera = new OrthographicCamera();
    private final FitViewport viewport;

    public CharmInventoryOverlay(float worldWidth, float worldHeight, CharmController controller) {
        viewport = new FitViewport(worldWidth, worldHeight, camera);
        stage = new Stage(viewport);
        this.controller = controller;

        titleFont = new BitmapFont(Gdx.files.internal("font/titleFont.fnt"));
        font = new BitmapFont(Gdx.files.internal("font/tarjan.fnt"));

        whiteNotch = new Texture(Gdx.files.internal("pictures/charms/charm_UI__0000_charm_cost_02_lit.png"));
        blackNotch = new Texture(Gdx.files.internal("pictures/charms/charm_UI__0001_charm_cost_02_unlit.png"));
        backboardTexture = new Texture(Gdx.files.internal("pictures/charms/charm_backboard.png"));

        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(0.05f, 0.05f, 0.07f, 0.95f);
        pixmap.fill();
        texture = new Texture(pixmap);
        pixmap.dispose();

        Stack masterStack = new Stack();
        masterStack.setFillParent(true);
        masterStack.add(new Image(texture));

        Table mainSplitTable = new Table();
        mainSplitTable.setFillParent(true);

        leftPane = new Table();
        leftPane.padLeft(100).padTop(100);

        Label equippedHeader = new Label(LanguageController.getText("equippedCharms"),
            new Label.LabelStyle(font, Color.LIGHT_GRAY));
        leftPane.add(equippedHeader).left().padLeft(20).row();

        equippedCharmsDisplayRow = new Table();
        leftPane.add(equippedCharmsDisplayRow).left().pad(10, 20, 10, 20).row();

        notchesDisplayRow = new Table();
        leftPane.add(notchesDisplayRow).left().pad(0, 20, 20, 20).row();

        Image horizontalDivider = new Image(texture);
        leftPane.add(horizontalDivider).fillX().height(2).pad(10, 20, 15, 20).row();

        charmsGrid = new Table();
        charmsGrid.top().left();
        leftPane.add(charmsGrid).expand().top().left().padLeft(20);

        Table rightPane = new Table();
        rightPane.center().top().padTop(60);

        infoCharmImage = new Image();
        infoCharmName = new Label(LanguageController.getText("charmInfoName"),
            new Label.LabelStyle(titleFont, Color.WHITE));
        infoCharmName.setWrap(true);

        infoCharmDescription = new Label("", new Label.LabelStyle(font, Color.LIGHT_GRAY));
        infoCharmDescription.setWrap(true);

        infoCharmTable = new Table();

        rightPane.add(infoCharmImage).size(120, 120).padBottom(20).row();
        rightPane.add(infoCharmName).width(350).center().padBottom(15).row();
        rightPane.add(infoCharmDescription).width(350).left().padBottom(30).row();
        rightPane.add(new Label(LanguageController.getText("notchNeededText"),
            new Label.LabelStyle(font, Color.GRAY))).padBottom(5).row();
        rightPane.add(infoCharmTable).center();

        float totalWidth = viewport.getWorldWidth();
        mainSplitTable.add(leftPane).expand().fill().width(totalWidth * 0.65f);

        Image verticalLine = new Image(texture);
        mainSplitTable.add(verticalLine).fillY().width(2).pad(20, 0, 20, 0);

        mainSplitTable.add(rightPane).expand().fill().width(totalWidth * 0.35f);

        masterStack.add(mainSplitTable);
        stage.addActor(masterStack);

        refreshCharmsGrid();
        refreshEquippedDisplay();
        refreshNotchesDisplay();
        if (Charm.values().length > 0) {
            updateDetailedPane(Charm.values()[0]);
        }
    }

    private void refreshCharmsGrid() {
        charmsGrid.clearChildren();
        for (Texture tex : gridTextures) {
            tex.dispose();
        }
        gridTextures.clear();

        int columnCounter = 0;
        for (int i = 0; i < Charm.values().length; i++) {
            final Charm charm = Charm.values()[i];
            boolean unlocked = controller.isCharmUnlocked(i);

            Texture charmTex = new Texture(Gdx.files.internal(charm.getImagePath(unlocked)));
            gridTextures.add(charmTex);
            Image charmImgButton = new Image(charmTex);

            if (unlocked) {
                charmImgButton.addListener(new ClickListener() {
                    @Override
                    public void clicked(InputEvent event, float x, float y) {
                        updateDetailedPane(charm);

                        if (getTapCount() == 2) {
                            if (controller.toggleCharm(charm)) {
                                refreshEquippedDisplay();
                                refreshNotchesDisplay();
                            }
                        }
                    }
                });
            }

            charmsGrid.add(charmImgButton).size(80, 80).pad(15);
            columnCounter++;
            if (columnCounter >= 4) {
                charmsGrid.row();
                columnCounter = 0;
            }
        }
    }

    private void refreshEquippedDisplay() {
        equippedCharmsDisplayRow.clearChildren();
        for (Texture tex : equippedTextures) {
            tex.dispose();
        }
        equippedTextures.clear();

        Array<Charm> equipped = controller.getEquippedCharms();

        for(Charm charm : equipped) {
            Stack backboardStack = new Stack();
            backboardStack.add(new Image(backboardTexture));

            Texture equippedTex = new Texture(Gdx.files.internal(charm.getImagePath()));
            equippedTextures.add(equippedTex);
            Image charmImage = new Image(equippedTex);
            charmImage.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    if (getTapCount() == 2) {
                        if (controller.toggleCharm(charm)) {
                            refreshEquippedDisplay();
                            refreshNotchesDisplay();
                        }
                    }
                }
            });
            backboardStack.add(charmImage);

            equippedCharmsDisplayRow.add(backboardStack).size(80, 80).padRight(10);
        }

        if(controller.getTotalEquippedNotches() < controller.getMaxNotches()) {
            Stack emptySlot = new Stack();
            emptySlot.add(new Image(backboardTexture));
            equippedCharmsDisplayRow.add(emptySlot).size(80, 80).padRight(10);
        }
    }

    private void updateDetailedPane(Charm charm) {
        if (infoTexture != null) {
            infoTexture.dispose();
        }
        infoTexture = new Texture(Gdx.files.internal(charm.getImagePath()));
        infoCharmImage.setDrawable(new Image(infoTexture).getDrawable());
        infoCharmName.setText(charm.getName());
        infoCharmDescription.setText(charm.getDescription());

        infoCharmTable.clearChildren();
        for(int i = 0; i < charm.getNotchCost(); i++) {
            infoCharmTable.add(new Image(whiteNotch)).size(25, 25).pad(2);
        }
    }

    private void refreshNotchesDisplay() {
        notchesDisplayRow.clearChildren();
        int currentCost = controller.getTotalEquippedNotches();
        for (int i = 0; i < controller.getMaxNotches(); i++) {
            if (i < currentCost) {
                notchesDisplayRow.add(new Image(whiteNotch)).size(20, 20).padRight(5);
            } else {
                notchesDisplayRow.add(new Image(blackNotch)).size(20, 20).padRight(5);
            }
        }
    }

    public boolean isVisible() {
        return visible;
    }

    public void setVisible(boolean visible) {
        this.visible = visible;
        if(visible) {
            refreshCharmsGrid();
            refreshEquippedDisplay();
            refreshNotchesDisplay();

            Gdx.input.setInputProcessor(stage);
            Gdx.input.setCursorCatched(false);
            Gdx.graphics.setSystemCursor(com.badlogic.gdx.graphics.Cursor.SystemCursor.Arrow);
        }
    }

    public void refresh() {
        refreshCharmsGrid();
        refreshEquippedDisplay();
        refreshNotchesDisplay();
    }

    public void updateAndDraw(float delta) {
        if(!visible)
            return;

        stage.act(delta);
        stage.draw();
    }

    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    public void dispose() {
        stage.dispose();
        texture.dispose();
        titleFont.dispose();
        font.dispose();
        whiteNotch.dispose();
        blackNotch.dispose();
        backboardTexture.dispose();

        for (Texture tex : gridTextures) {
            tex.dispose();
        }
        for (Texture tex : equippedTextures) {
            tex.dispose();
        }
        if (infoTexture != null) {
            infoTexture.dispose();
        }
    }

    public Stage getStage() {
        return stage;
    }
}
