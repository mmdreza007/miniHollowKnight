package io.github.hollow.Controllers;

import com.badlogic.gdx.utils.Array;
import io.github.hollow.models.enums.Achievement;

public class AchievementNotificationQueue {
    private static final Array<Achievement> pending = new Array<>();

    public static void push(Achievement achievement) {
        pending.add(achievement);
    }

    public static boolean hasPending() {
        return pending.size > 0;
    }

    public static Achievement poll() {
        return pending.removeIndex(0);
    }
}
