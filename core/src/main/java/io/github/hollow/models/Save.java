package io.github.hollow.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.github.hollow.models.enums.Bench;
import io.github.hollow.models.enums.Boss;
import io.github.hollow.models.enums.BreakableWall;

public class Save {
    private Bench lastBench;
    private float gameDuration;
    private boolean[] bossDefeat;
    private boolean[] brokenWalls;
    private int deathCount = 0;
    private int killCount = 0;

    public Save(Bench lastBench) {
        this.lastBench = lastBench;
        bossDefeat = new boolean[Boss.values().length];
        brokenWalls = new boolean[BreakableWall.values().length];
    }

    public Save() {
        this.lastBench = Bench.SPAWN;
        bossDefeat = new boolean[Boss.values().length];
        brokenWalls = new boolean[BreakableWall.values().length];
    }

    @JsonProperty("brokenWalls")
    public boolean[] getBrokenWalls() {
        return brokenWalls;
    }

    @JsonProperty("brokenWalls")
    public void setBrokenWalls(boolean[] brokenWalls) {
        this.brokenWalls = brokenWalls;
    }

    @JsonProperty("bossDefeat")
    public boolean[] getBossDefeat() {
        return bossDefeat;
    }

    @JsonProperty("bossDefeat")
    public void setBossDefeat(boolean[] bossDefeat) {
        this.bossDefeat = bossDefeat;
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

    public void setBossDefeat(boolean bossDefeat, int id) {
        this.bossDefeat[id] = bossDefeat;
    }

    @JsonProperty("bossDefeat")
    public boolean getBossDefeat(int id) {
        return bossDefeat[id];
    }

    public int getDeathCount() {
        return deathCount;
    }

    public void setDeathCount(int deathCount) {
        this.deathCount = deathCount;
    }

    public int getKillCount() {
        return killCount;
    }

    public void setKillCount(int killCount) {
        this.killCount = killCount;
    }
}
