package io.github.hollow.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.Viewport;
import io.github.hollow.models.enums.Charm;

public class ItemPickupOverlay {
    public interface ItemPickupListener {
        void onRevealDismissed();
    }

    private final Viewport uiViewport;

    private final BitmapFont promptFont;
    private final BitmapFont titleFont;
    private final BitmapFont descriptionFont;
    private final GlyphLayout glyphLayout = new GlyphLayout();

    private boolean promptVisible = false;
    private String promptText = "";

    private boolean revealVisible = false;
    private Charm revealCharm;
    private Texture revealTexture;

    private ItemPickupListener listener;

    public ItemPickupOverlay(Viewport uiViewport) {
        this.uiViewport = uiViewport;

        promptFont = new BitmapFont();
        promptFont.getData().setScale(1.4f);
        promptFont.setColor(Color.WHITE);

        titleFont = new BitmapFont();
        titleFont.getData().setScale(2f);
        titleFont.setColor(Color.GOLD);

        descriptionFont = new BitmapFont();
        descriptionFont.getData().setScale(1.2f);
        descriptionFont.setColor(Color.LIGHT_GRAY);
    }

    public void setListener(ItemPickupListener listener) {
        this.listener = listener;
    }

    public void showPrompt(String text) {
        promptVisible = true;
        promptText = text;
    }

    public void hidePrompt() {
        promptVisible = false;
    }

    public boolean isRevealVisible() {
        return revealVisible;
    }

    public void showReveal(Charm charm) {
        revealCharm = charm;
        revealVisible = true;
        promptVisible = false;

        if (revealTexture != null) {
            revealTexture.dispose();
        }
        revealTexture = new Texture(Gdx.files.internal(charm.getImagePath(true)));
    }

    public void dismissReveal() {
        revealVisible = false;
        if (revealTexture != null) {
            revealTexture.dispose();
            revealTexture = null;
        }
        if (listener != null) {
            listener.onRevealDismissed();
        }
    }

    public void updateAndDraw(SpriteBatch spriteBatch, ShapeRenderer shapeRenderer) {
        if (!promptVisible && !revealVisible) return;

        float worldWidth = uiViewport.getWorldWidth();
        float worldHeight = uiViewport.getWorldHeight();

        Gdx.gl.glEnable(GL20.GL_BLEND);

        if (promptVisible) {
            float boxWidth = 420;
            float boxHeight = 55;
            float boxX = worldWidth / 2f - boxWidth / 2f;
            float boxY = 70;

            shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
            shapeRenderer.setColor(0, 0, 0, 0.6f);
            shapeRenderer.rect(boxX, boxY, boxWidth, boxHeight);
            shapeRenderer.end();

            spriteBatch.begin();
            glyphLayout.setText(promptFont, promptText);
            promptFont.draw(spriteBatch, promptText,
                worldWidth / 2f - glyphLayout.width / 2f,
                boxY + boxHeight / 2f + glyphLayout.height / 2f);
            spriteBatch.end();
        }

        if (revealVisible && revealCharm != null && revealTexture != null) {
            shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
            shapeRenderer.setColor(0, 0, 0, 0.75f);
            shapeRenderer.rect(0, 0, worldWidth, worldHeight);
            shapeRenderer.end();

            float imageSize = 220;
            float imageX = worldWidth / 2f - imageSize / 2f;
            float imageY = worldHeight / 2f;
            float descWidth = imageSize + 200;

            spriteBatch.begin();
            spriteBatch.draw(revealTexture, imageX, imageY, imageSize, imageSize);

            glyphLayout.setText(titleFont, revealCharm.getName());
            titleFont.draw(spriteBatch, revealCharm.getName(),
                worldWidth / 2f - glyphLayout.width / 2f, imageY - 20);

            glyphLayout.setText(descriptionFont, revealCharm.getDescription(), Color.LIGHT_GRAY,
                descWidth, Align.center, true);
            descriptionFont.draw(spriteBatch, glyphLayout, worldWidth / 2f - descWidth / 2f, imageY - 60);

            spriteBatch.end();
        }
    }

    public void resize(int width, int height) {
        uiViewport.update(width, height, false);
    }

    public void dispose() {
        promptFont.dispose();
        titleFont.dispose();
        descriptionFont.dispose();
        if (revealTexture != null) {
            revealTexture.dispose();
        }
    }
}
