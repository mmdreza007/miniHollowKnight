package io.github.hollow.Controllers;

import com.badlogic.gdx.utils.Array;
import io.github.hollow.models.AppModel;
import io.github.hollow.models.Save;
import io.github.hollow.models.enums.Charm;

public class CharmController {
    private final Save save;
    private final int saveSlotId;

    private final int maxNotches = 3;

    private final Array<Charm> unlockedCharms = new Array<>();
    private final Array<Charm> equippedCharms = new Array<>();

    public CharmController(Save save, int saveSlotId) {
        this.save = save;
        this.saveSlotId = saveSlotId;

        for (int i = 0; i < save.getUnlockedCharms().length; i++) {
            if (save.isCharmUnlocked(i)) {
                this.unlockedCharms.add(Charm.values()[i]);
            }
            if (save.isCharmEquipped(i)) {
                this.equippedCharms.add(Charm.values()[i]);
            }
        }
    }

    public boolean toggleCharm(Charm charm) {
        if(equippedCharms.contains(charm, true)) {
            equippedCharms.removeValue(charm, true);
            saveActiveCharms();
            return true;
        }
        else {
            int currentCost = getTotalEquippedNotches();

            if (currentCost + charm.getNotchCost() <= maxNotches) {
                equippedCharms.add(charm);
                saveActiveCharms();
                return true;
            }
        }

        saveActiveCharms();
        return false;
    }

    public int getTotalEquippedNotches() {
        int total = 0;
        for(Charm charm : equippedCharms) {
            total += charm.getNotchCost();
        }
        return total;
    }

    public int getMaxNotches() {
        return maxNotches;
    }

    public Array<Charm> getEquippedCharms() {
        return equippedCharms;
    }

    public Array<Charm> getUnlockedCharms() {
        return unlockedCharms;
    }

    public void unlockCharm(int charmId) {
        Charm charm = Charm.values()[charmId];
        if (!unlockedCharms.contains(charm, true)) {
            unlockedCharms.add(charm);
            saveActiveCharms();
        }
    }

    public void equipCharm(int charmId) {
        Charm charm = Charm.values()[charmId];
        if (!equippedCharms.contains(charm, true)) {
            equippedCharms.add(charm);
            saveActiveCharms();
        }
    }

    public boolean isCharmUnlocked(int charmId) {
        Charm charm = Charm.values()[charmId];
        return unlockedCharms.contains(charm, true);
    }

    public boolean isCharmEquipped(int charmId) {
        Charm charm = Charm.values()[charmId];
        return equippedCharms.contains(charm, true);
    }

    private void saveActiveCharms() {
        for (int i = 0; i < save.getUnlockedCharms().length; i++) {
            save.setCharmUnlocked(i, isCharmUnlocked(i));
            save.setCharmEquipped(i, isCharmEquipped(i));
        }

        AppModel.getInstance().setSave(saveSlotId, save);

        AppModel.getInstance().save();
    }
}
