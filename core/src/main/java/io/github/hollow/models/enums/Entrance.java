package io.github.hollow.models.enums;

public enum Entrance {
    CROSSROADS_ROOM0_ENTRANCE0("crossroadsRoom0Entrance0", Room.CROSSROADS_ROOM0, "entrance0"),
    GUIDE_ROOM0_ENTRANCE0("guideRoom0Entrance0", Room.GUIDE_ROOM_0, "entrance0")
    ;

    private final String name;
    private final Room room;
    private final String spawnPointName;

    Entrance(String name, Room room, String spawnPointName) {
        this.name = name;
        this.room = room;
        this.spawnPointName = spawnPointName;
    }

    public static Entrance getEntranceByName(String name) {
        for(Entrance entrance : values())
            if(entrance.getName().equals(name))
                return entrance;
        return null;
    }

    public String getName() {
        return name;
    }

    public Room getRoom() {
        return room;
    }

    public String getSpawnPointName() {
        return spawnPointName;
    }
}
