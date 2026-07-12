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
import io.github.hollow.models.Save;
import io.github.hollow.models.AppModel;
import io.github.hollow.models.ZoteModel;

public class ZoteDialogueOverlay {
    private final Viewport uiViewport;
    private final BitmapFont dialogueFont;
    private final GlyphLayout glyphLayout = new GlyphLayout();

    private boolean isActive = false;
    private int currentTextIndex = 0;
    private String[] mainDialogues = {
        "Curse this miserable kingdom. Its inhabitants are mad, and its roads are ruins.",
        "You there! Do not presume to interfere with a knight of my caliber.",
        "I am Zote the Mighty! Remember the name."
    };

    private String[] precepts = {
        "Precept One: 'Always Win Your Battles'. Losing a battle earns you nothing and teaches you nothing. Win your battles, or don't engage in them at all!",
        "Precept Two: 'Never Let Them Laugh at You'. Fools laugh at everything, even at their superiors. But beware, laughter isn't harmless!",
        "Precept Three: 'Always Be Rested'. Taking rest and relaxation is essential to maintaining your peak condition."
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
    }

    public void update(float delta) {
        if (!isActive) return;

        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            currentTextIndex++;

            boolean finished = false;
            if (!save.isZoteMainDialogueEnded()) {
                if (currentTextIndex >= mainDialogues.length) {
                    save.setZoteMainDialogueEnded(true);
                    AppModel.getInstance().setSave(saveSlotId, save);
                    finished = true;
                }
            } else {
                if (currentTextIndex >= 1) {
                    int nextPrecept = save.getZoteCurrentPrecept() + 1;
                    if (nextPrecept >= precepts.length) nextPrecept = 0;
                    save.setZoteCurrentPrecept(nextPrecept);
                    AppModel.getInstance().setSave(saveSlotId, save);
                    finished = true;
                    AchievementManager.onZotePreceptTaken(save.getZoteCurrentPrecept(), precepts.length);
                }
            }

            if (finished) {
                isActive = false;
                zoteModel.setCurrentState(ZoteModel.State.IDLE);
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
            textToDraw = mainDialogues[currentTextIndex];
        } else {
            textToDraw = precepts[save.getZoteCurrentPrecept()];
        }

        batch.begin();
        glyphLayout.setText(dialogueFont, textToDraw, Color.WHITE, width - 40, Align.topLeft, true);
        dialogueFont.draw(batch, glyphLayout, x + 20, y + height - 20);

        glyphLayout.setText(dialogueFont, "[Press Enter]", Color.LIGHT_GRAY, width - 40,
            Align.bottomRight, false);
        dialogueFont.draw(batch, glyphLayout, x + 20, y + 30);
        batch.end();
    }

    public boolean isActive() { return isActive; }
    public void dispose() { dialogueFont.dispose(); }
}
