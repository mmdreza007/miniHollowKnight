package io.github.hollow.models;

import io.github.hollow.models.enums.Bench;
import io.github.hollow.models.enums.BreakableWall;

public class Save {
    private Bench lastBench;
    private float gameDuration;
    private boolean[] bossDefeat;
    private boolean[] brokenWalls;

    public Save(Bench lastBench) {
        this.lastBench = lastBench;
        brokenWalls = new boolean[BreakableWall.values().length];
    }

    public boolean getBrokenWalls(int id) {
        return brokenWalls[id];
    }

    public void setBrokenWalls(boolean brokenWall, int id) {
        this.brokenWalls[id] = brokenWall;
    }

    public Bench getLastBench() {
        return lastBench;
    }

    public void setLastBench(Bench lastBench) {
        this.lastBench = lastBench;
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
