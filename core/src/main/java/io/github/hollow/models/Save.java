package io.github.hollow.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.github.hollow.Main;
import io.github.hollow.models.enums.*;

public class Save {
    private Bench lastBench;

    private float gameDuration;

    private boolean[] bossDefeat;
    private boolean[] brokenWalls;

    private int deathCount = 0;
    private int killCount = 0;

    private boolean[] unlockedCharms;
    private boolean[] equippedCharms;

    private boolean zoteMainDialogueEnded = false;
    private int zoteCurrentPrecept = 0;

    private float duration;

    private boolean[] killedEnemyTypes = new boolean[EnemyType.values().length];

    public Save(Bench lastBench) {
        this.lastBench = lastBench;
        bossDefeat = new boolean[Boss.values().length];
        brokenWalls = new boolean[BreakableWall.values().length];
        unlockedCharms = new boolean[Charm.values().length];
        equippedCharms = new boolean[Charm.values().length];

        initUnlockedCharms();
    }

    public Save() {
        this.lastBench = Bench.SPAWN;
        bossDefeat = new boolean[Boss.values().length];
        brokenWalls = new boolean[BreakableWall.values().length];
        unlockedCharms = new boolean[Charm.values().length];
        equippedCharms = new boolean[Charm.values().length];

        initUnlockedCharms();
    }

    private void initUnlockedCharms() {
        for(int i = 0; i < Charm.values().length; i++)
            unlockedCharms[i] = Charm.values()[i].isGivenInStart();
    }

    public boolean[] getUnlockedCharms() {
        return unlockedCharms;
    }

    public void setUnlockedCharms(boolean[] unlockedCharms) {
        this.unlockedCharms = unlockedCharms;
    }

    public boolean[] getEquippedCharms() {
        return equippedCharms;
    }

    public void setEquippedCharms(boolean[] equippedCharms) {
        this.equippedCharms = equippedCharms;
    }

    public boolean isCharmUnlocked(int charmId) {
        return unlockedCharms[charmId];
    }

    public void setCharmUnlocked(int charmId, boolean unlocked) {
        this.unlockedCharms[charmId] = unlocked;
    }

    public boolean isCharmEquipped(int charmId) {
        return equippedCharms[charmId];
    }

    public void setCharmEquipped(int charmId, boolean equipped) {
        this.equippedCharms[charmId] = equipped;
    }

    public boolean[] getBrokenWalls() {
        return brokenWalls;
    }

    public void setBrokenWalls(boolean[] brokenWalls) {
        this.brokenWalls = brokenWalls;
    }

    public boolean[] getBossDefeat() {
        return bossDefeat;
    }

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

    public boolean isZoteMainDialogueEnded() {
        return zoteMainDialogueEnded;
    }

    public void setZoteMainDialogueEnded(boolean zoteMainDialogueEnded) {
        this.zoteMainDialogueEnded = zoteMainDialogueEnded;
    }

    public int getZoteCurrentPrecept() {
        return zoteCurrentPrecept;
    }

    public void setZoteCurrentPrecept(int zoteCurrentPrecept) {
        this.zoteCurrentPrecept = zoteCurrentPrecept;
    }

    public void addTime(float delta) {
        duration += delta;
    }

    @JsonIgnore
    public String getDurationStr() {
        int hour = (int) (duration / 3600);
        int min = (int) ((duration - hour * 3600) / 60);
        int sec = (int) (duration - hour * 3600 - min * 60);

        return hour + "h " + min + "m " + sec + "s";
    }

    public void setDuration(float duration) {
        this.duration = duration;
    }

    public float getDuration() {
        return duration;
    }

    public void setEnemyTypeKilled(EnemyType type) {
        killedEnemyTypes[type.ordinal()] = true;
    }

    public boolean[] getKilledEnemyTypes() {
        return killedEnemyTypes;
    }

    public void setKilledEnemyTypes(boolean[] killedEnemyTypes) {
        this.killedEnemyTypes = killedEnemyTypes;
    }

    @JsonIgnore
    public boolean hasKilledAllEnemyTypes() {
        for (boolean killed : killedEnemyTypes) if (!killed) return false;
        return true;
    }
}
