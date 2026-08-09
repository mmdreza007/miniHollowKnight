package io.github.hollow.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.Viewport;
import io.github.hollow.Controllers.AchievementManager;
import io.github.hollow.Controllers.LanguageController;
import io.github.hollow.models.Save;
import io.github.hollow.models.AppModel;
import io.github.hollow.models.ZoteModel;
import io.github.hollow.models.enums.Music;

public class ZoteDialogueOverlay {
    private final Viewport uiViewport;
    private final BitmapFont dialogueFont;
    private final GlyphLayout glyphLayout = new GlyphLayout();

    private boolean isActive = false;
    private int currentTextIndex = 0;
    private String[] mainDialogueKeys = {
        "zote.dialogue.main1",
        "zote.dialogue.main2",
        "zote.dialogue.main3"
    };

    private String[] preceptKeys = {
        "zote.precept1",
        "zote.precept2",
        "zote.precept3",
        "zote.precept4",
        "zote.precept5",
        "zote.precept6",
        "zote.precept7",
        "zote.precept8",
        "zote.precept9",
        "zote.precept10",
        "zote.precept11",
        "zote.precept12",
        "zote.precept13",
        "zote.precept14",
        "zote.precept15",
        "zote.precept16",
        "zote.precept17",
        "zote.precept18",
        "zote.precept19",
        "zote.precept20",
        "zote.precept21",
        "zote.precept22",
        "zote.precept23",
        "zote.precept24",
        "zote.precept25",
        "zote.precept26",
        "zote.precept27",
        "zote.precept28",
        "zote.precept29",
        "zote.precept30",
        "zote.precept31",
        "zote.precept32",
        "zote.precept33",
        "zote.precept34",
        "zote.precept35",
        "zote.precept36",
        "zote.precept37",
        "zote.precept38",
        "zote.precept39",
        "zote.precept40",
        "zote.precept41",
        "zote.precept42",
        "zote.precept43",
        "zote.precept44",
        "zote.precept45",
        "zote.precept46",
        "zote.precept47",
        "zote.precept48",
        "zote.precept49",
        "zote.precept50",
        "zote.precept51",
        "zote.precept52",
        "zote.precept53",
        "zote.precept54",
        "zote.precept55",
        "zote.precept56",
        "zote.precept57",
    };

    private Save save;
    private int saveSlotId;
    private ZoteModel zoteModel;

    public ZoteDialogueOverlay(Viewport uiViewport, Save save, int saveSlotId) {
        this.uiViewport = uiViewport;
        this.save = save;
        this.saveSlotId = saveSlotId;

        dialogueFont = new BitmapFont();
        dialogueFont.getData().setScale(1.5f);
        dialogueFont.setColor(Color.WHITE);
    }

    public void startDialogue(ZoteModel zote) {
        this.isActive = true;
        this.currentTextIndex = 0;
        this.zoteModel = zote;
        this.zoteModel.setCurrentState(ZoteModel.State.TALKING);
        this.zoteModel.getVelocity().set(0, 0);
        Music.ZOTE_TALK.getPlayer().run();
    }

    public void update(float delta) {
        if (!isActive) return;

        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            currentTextIndex++;

            boolean finished = false;
            if (!save.isZoteMainDialogueEnded()) {
                if (currentTextIndex >= mainDialogueKeys.length) {
                    save.setZoteMainDialogueEnded(true);
                    AppModel.getInstance().setSave(saveSlotId, save);
                    finished = true;
                }
            }
            else {
                if (currentTextIndex >= 1) {
                    int nextPrecept = save.getZoteCurrentPrecept() + 1;
                    if (nextPrecept >= preceptKeys.length) nextPrecept = 0;
                    save.setZoteCurrentPrecept(nextPrecept);
                    AppModel.getInstance().setSave(saveSlotId, save);
                    finished = true;
                    AchievementManager.onZotePreceptTaken(save.getZoteCurrentPrecept(), preceptKeys.length);
                }
            }

            if (finished) {
                isActive = false;
                zoteModel.setCurrentState(ZoteModel.State.IDLE);
            }
            else {
                Music.ZOTE_TALK.getPlayer().run();
            }
        }
    }

    public void draw(SpriteBatch batch, ShapeRenderer shape) {
        if (!isActive) return;

        Gdx.gl.glEnable(GL20.GL_BLEND);
        float width = uiViewport.getWorldWidth() * 0.7f;
        float height = 150f;
        float x = (uiViewport.getWorldWidth() - width) / 2f;
        float y = uiViewport.getWorldHeight() - height - 40f;

        shape.begin(ShapeRenderer.ShapeType.Filled);
        shape.setColor(0, 0, 0, 0.8f);
        shape.rect(x, y, width, height);
        shape.end();

        shape.begin(ShapeRenderer.ShapeType.Line);
        shape.setColor(Color.GRAY);
        shape.rect(x, y, width, height);
        shape.end();

        String textToDraw;
        if (!save.isZoteMainDialogueEnded()) {
            textToDraw = LanguageController.getText(mainDialogueKeys[currentTextIndex]);
        } else {
            textToDraw = LanguageController.getText(preceptKeys[save.getZoteCurrentPrecept()]);
        }

        batch.begin();
        glyphLayout.setText(dialogueFont, textToDraw, Color.WHITE, width - 40, Align.topLeft, true);
        dialogueFont.draw(batch, glyphLayout, x + 20, y + height - 20);

        glyphLayout.setText(dialogueFont, LanguageController.getText("pressEnter"), Color.LIGHT_GRAY, width - 40,
            Align.bottomRight, false);
        dialogueFont.draw(batch, glyphLayout, x + 20, y + 30);
        batch.end();
    }

    public boolean isActive() { return isActive; }
    public void dispose() { dialogueFont.dispose(); }
}
