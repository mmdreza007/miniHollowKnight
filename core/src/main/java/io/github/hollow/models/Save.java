package io.github.hollow.models;

import io.github.hollow.models.enums.Benches;

public class Save {
    private Benches lastBench;
    private int healthCount;
    private int geo;
    private float gameDuration;
    private boolean[] bossDefeat;

    public Save(Benches lastBench) {
        this.lastBench = lastBench;
    }

    public Benches getLastBench() {
        return lastBench;
    }

    public void setLastBench(Benches lastBench) {
        this.lastBench = lastBench;
    }

    public int getHealthCount() {
        return healthCount;
    }

    public void setHealthCount(int healthCount) {
        this.healthCount = healthCount;
    }

    public int getGeo() {
        return geo;
    }

    public void setGeo(int geo) {
        this.geo = geo;
    }

    public float getGameDuration() {
        return gameDuration;
    }

    public void setGameDuration(float gameDuration) {
        this.gameDuration = gameDuration;
    }

    public int getCompleteness() {
        return bossDefeat[0] ? 100 : 0;
    }

    public void setBossDefeat(boolean bossDefeat, int id) {
        this.bossDefeat[id] = bossDefeat;
    }

    public boolean getBossDefeat(int id) {
        return bossDefeat[id];
    }
}
