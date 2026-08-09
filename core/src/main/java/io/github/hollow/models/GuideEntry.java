package io.github.hollow.models;

import io.github.hollow.models.enums.GuideCategory;

public class GuideEntry {
    private final String id;
    private final String nameKey;
    private final String descriptionKey;
    private final GuideCategory category;

    private final String primaryKeybindPrefKey;
    private final String secondaryKeybindPrefKey;

    public GuideEntry(String id, String nameKey, String descriptionKey, GuideCategory category,
                      String primaryKeybindPrefKey, String secondaryKeybindPrefKey) {
        this.id = id;
        this.nameKey = nameKey;
        this.descriptionKey = descriptionKey;
        this.category = category;
        this.primaryKeybindPrefKey = primaryKeybindPrefKey;
        this.secondaryKeybindPrefKey = secondaryKeybindPrefKey;
    }

    public GuideEntry(String id, String nameKey, String descriptionKey, GuideCategory category,
                      String primaryKeybindPrefKey) {
        this(id, nameKey, descriptionKey, category, primaryKeybindPrefKey, null);
    }

    public String getId() {
        return id;
    }

    public String getNameKey() {
        return nameKey;
    }

    public String getDescriptionKey() {
        return descriptionKey;
    }

    public GuideCategory getCategory() {
        return category;
    }

    public String getPrimaryKeybindPrefKey() {
        return primaryKeybindPrefKey;
    }

    public String getSecondaryKeybindPrefKey() {
        return secondaryKeybindPrefKey;
    }

    public boolean hasKeybind() {
        return primaryKeybindPrefKey != null;
    }

    public boolean isComboKeybind() {
        return secondaryKeybindPrefKey != null;
    }
}
