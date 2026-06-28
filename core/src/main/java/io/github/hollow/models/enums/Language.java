package io.github.hollow.models.enums;

public enum Language {
    ENGLISH(0, "ENGLISH"),
    SPANISH(1, "SPANIOL")
    ;

    private final int id;
    private final String name;

    Language(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public Language nextLanguage() {
        int id = (this.id + 1) % Language.values().length;
        return Language.values()[id];
    }

    public String getName() {
        return name;
    }

    public int getId() {
        return id;
    }
}
