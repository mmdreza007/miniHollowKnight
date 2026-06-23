package io.github.hollow.models.enums;

public enum Languages {
    ENGLISH(0, "ENGLISH"),
    SPANISH(1, "SPANIOL")
    ;

    private final int id;
    private final String name;

    Languages(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public Languages nextLanguage() {
        int id = (this.id + 1) % Languages.values().length;
        return Languages.values()[id];
    }

    public String getName() {
        return name;
    }

    public int getId() {
        return id;
    }
}
