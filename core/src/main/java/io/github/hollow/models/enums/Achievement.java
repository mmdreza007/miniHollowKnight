package io.github.hollow.models.enums;

import io.github.hollow.Controllers.LanguageController;

public enum Achievement {
    COMPLETION("achievement.completion.title",
        "achievement.completion.description",
        "pictures/achievements/completion.png"),
    SPEEDRUN("achievement.speedrun.title",
        "achievement.speedrun.description",
        "pictures/achievements/speedrun.png"),
    TRUE_HUNTER("achievement.trueHunter.title",
        "achievement.trueHunter.description",
        "pictures/achievements/trueHunter.png"),
    DEFEAT_FALSE_KNIGHT("achievement.defeatFalseKnight.title",
        "achievement.defeatFalseKnight.description",
        "pictures/achievements/falseKnight.png"),
    BIG_FAN("achievement.bigFan.title",
        "achievement.bigFan.description",
        "pictures/achievements/bigFan.png");

    private final String title;
    private final String description;
    private final String iconPath;

    Achievement(String title, String description, String iconPath) {
        this.title = title;
        this.description = description;
        this.iconPath = iconPath;
    }

    public String getTitle() {
        return LanguageController.getText(title);
    }

    public String getDescription() {
        return LanguageController.getText(description);
    }

    public String getIconPath() {
        return iconPath;
    }
}
