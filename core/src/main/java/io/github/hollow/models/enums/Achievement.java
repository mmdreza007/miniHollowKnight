package io.github.hollow.models.enums;

public enum Achievement {
    COMPLETION("Completion", "End the game.",
        "pictures/achievements/completion.png"),
    SPEEDRUN("Speedrun", "End the game in under 3 minutes.",
        "pictures/achievements/speedrun.png"),
    TRUE_HUNTER("True Hunter", "Kill every enemy type.",
        "pictures/achievements/trueHunter.png"),
    DEFEAT_FALSE_KNIGHT("Defeat False Knight", "Defeat the False Knight boss.",
        "pictures/achievements/falseKnight.png"),
    BIG_FAN("Big Fan", "Take all of Zote's precepts.",
        "pictures/achievements/bigFan.png");

    private final String title;
    private final String description;
    private final String iconPath;

    Achievement(String title, String description, String iconPath) {
        this.title = title;
        this.description = description;
        this.iconPath = iconPath;
    }

    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getIconPath() { return iconPath; }
}
