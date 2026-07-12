package io.github.hollow.navigation;

import io.github.hollow.models.Save;

public class PauseReturnState {
    private static boolean active = false;
    private static Save save;
    private static int slotId;

    private PauseReturnState() {
    }

    public static void set(Save save, int slotId) {
        PauseReturnState.save = save;
        PauseReturnState.slotId = slotId;
        active = true;
    }

    public static void clear() {
        active = false;
        save = null;
    }

    public static boolean isActive() {
        return active;
    }

    public static Save getSave() {
        return save;
    }

    public static int getSlotId() {
        return slotId;
    }
}
