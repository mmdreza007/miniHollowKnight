package io.github.hollow.Controllers;

import io.github.hollow.models.AppModel;
import io.github.hollow.models.Save;
import io.github.hollow.models.enums.Achievement;
import io.github.hollow.models.enums.EnemyType;

public class AchievementManager {
    public static void unlock(Achievement achievement) {
        AppModel app = AppModel.getInstance();
        if (app.isAchievementUnlocked(achievement)) return;

        app.unlockAchievement(achievement);
        app.save();

        if (app.isShowAchievement()) {
            AchievementNotificationQueue.push(achievement);
        }
    }

    public static void onEnemyKilled(Save save, EnemyType type) {
        save.setEnemyTypeKilled(type);
        if (save.hasKilledAllEnemyTypes()) {
            unlock(Achievement.TRUE_HUNTER);
        }
    }

    public static void onBossDefeated(Achievement achievementForBoss) {
        unlock(achievementForBoss);
    }

    public static void onGameEnded(Save save) {
        unlock(Achievement.COMPLETION);
        if (save.getDuration() < 180f) {
            unlock(Achievement.SPEEDRUN);
        }
    }

    public static void onZotePreceptTaken(int currentPrecept, int maxPrecepts) {
        if (currentPrecept == 0) {
            unlock(Achievement.BIG_FAN);
        }
    }
}
