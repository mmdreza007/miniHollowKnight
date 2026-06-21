package io.github.hollow.models.enums;

public enum Languages {
    ENGLISH(0),
    SPANISH(1)
    ;

    private final int id;

    Languages(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }
}
