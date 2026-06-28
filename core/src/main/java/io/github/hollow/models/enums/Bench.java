package io.github.hollow.models.enums;

public enum Bench {
    SPAWN(Room.GUIDE_ROOM_0);

    private final Room room;

    Bench(Room room) {
        this.room = room;
    }

    public Room getRoom() {
        return room;
    }
}
