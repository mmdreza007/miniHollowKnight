package io.github.hollow.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import io.github.hollow.Controllers.AchievementNotificationQueue;
import io.github.hollow.Controllers.LanguageController;
import io.github.hollow.models.enums.Achievement;

import java.util.*;

public class AchievementNotificationOverlay {
    private static AchievementNotificationOverlay instance;

    private static final float CARD_WIDTH = 380f;
    private static final float CARD_HEIGHT = 90f;
    private static final float MARGIN = 20f;
    private static final float SPACING = 10f;
    private static final float LIFETIME = 4f;
    private static final float FOLLOW_SPEED = 10f;

    private static class Entry {
        Achievement achievement;
        Texture icon;
        float timer = 0f;
        float targetY;
        float currentY;
    }

    private final List<Entry> active = new ArrayList<>();
    private final Map<Achievement, Texture> iconCache = new HashMap<>();

    private final SpriteBatch batch = new SpriteBatch();
    private final ShapeRenderer shapeRenderer = new ShapeRenderer();
    private final OrthographicCamera camera = new OrthographicCamera();
    private final ScreenViewport viewport = new ScreenViewport(camera);

    private final BitmapFont titleFont = new BitmapFont(Gdx.files.internal("font/tarjan.fnt"));
    private final BitmapFont descFont = new BitmapFont(Gdx.files.internal("font/tarjan.fnt"));

    private AchievementNotificationOverlay() {
        descFont.getData().setScale(0.7f);
        viewport.update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), true);
    }

    public static AchievementNotificationOverlay getInstance() {
        if (instance == null) instance = new AchievementNotificationOverlay();
        return instance;
    }

    public void update(float delta) {
        while (AchievementNotificationQueue.hasPending()) {
            push(AchievementNotificationQueue.poll());
        }

        for (int i = active.size() - 1; i >= 0; i--) {
            Entry e = active.get(i);
            e.timer += delta;
            e.currentY += (e.targetY - e.currentY) * Math.min(1f, delta * FOLLOW_SPEED);
            if (e.timer >= LIFETIME) {
                active.remove(i);
                reposition();
            }
        }
    }

    private void push(Achievement achievement) {
        Entry e = new Entry();
        e.achievement = achievement;
        e.icon = iconCache.computeIfAbsent(achievement,
            a -> new Texture(Gdx.files.internal(a.getIconPath())));
        e.currentY = -CARD_HEIGHT;
        active.add(e);
        reposition();
    }

    private void reposition() {
        for (int i = 0; i < active.size(); i++) {
            active.get(i).targetY = MARGIN + i * (CARD_HEIGHT + SPACING);
        }
    }

    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    public void render() {
        if (active.isEmpty()) return;

        viewport.apply();
        camera.update();

        Gdx.gl.glEnable(GL20.GL_BLEND);

        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        for (Entry e : active) {
            float x = viewport.getWorldWidth() - CARD_WIDTH - MARGIN;
            shapeRenderer.setColor(0.05f, 0.05f, 0.08f, 0.85f);
            shapeRenderer.rect(x, e.currentY, CARD_WIDTH, CARD_HEIGHT);
        }
        shapeRenderer.end();

        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        for (Entry e : active) {
            float x = viewport.getWorldWidth() - CARD_WIDTH - MARGIN;
            float iconSize = CARD_HEIGHT - 20f;

            batch.setColor(Color.WHITE);
            batch.draw(e.icon, x + 10, e.currentY + 10, iconSize, iconSize);

            titleFont.setColor(Color.WHITE);
            titleFont.draw(batch, e.achievement.getTitle(),
                x + iconSize + 25, e.currentY + CARD_HEIGHT - 18);

            descFont.setColor(Color.LIGHT_GRAY);
            descFont.draw(batch, e.achievement.getDescription(),
                x + iconSize + 25, e.currentY + CARD_HEIGHT - 42,
                CARD_WIDTH - iconSize - 40, Align.left, true);
        }
        batch.end();

        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    public void dispose() {
        batch.dispose();
        shapeRenderer.dispose();
        titleFont.dispose();
        descFont.dispose();
        for (Texture t : iconCache.values()) t.dispose();
    }
}
