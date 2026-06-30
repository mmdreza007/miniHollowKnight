package io.github.hollow.models.enums;

public enum Bench {
    SPAWN(Room.GUIDE_ROOM_0, "spawnPoint");

    private final Room room;
    private final String name;

    Bench(Room room, String name) {
        this.room = room;
        this.name = name;
    }

    public Room getRoom() {
        return room;
    }

    public String getName() {
        return name;
    }
}
