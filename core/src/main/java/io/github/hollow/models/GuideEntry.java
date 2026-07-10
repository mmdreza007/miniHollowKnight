package io.github.hollow.models;

import io.github.hollow.models.enums.GuideCategory;

public class GuideEntry {
    private final String id;
    private final String nameKey;
    private final String descriptionKey;
    private final GuideCategory category;
    private final String keybindPrefKey;

    public GuideEntry(String id, String nameKey, String descriptionKey,
                      GuideCategory category, String keybindPrefKey) {
        this.id = id;
        this.nameKey = nameKey;
        this.descriptionKey = descriptionKey;
        this.category = category;
        this.keybindPrefKey = keybindPrefKey;
    }

    public String getId() { return id; }
    public String getNameKey() { return nameKey; }
    public String getDescriptionKey() { return descriptionKey; }
    public GuideCategory getCategory() { return category; }
    public String getKeybindPrefKey() { return keybindPrefKey; }
}
