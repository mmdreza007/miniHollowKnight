package io.github.hollow.models.enums;

public enum Entrance {
    GUIDE_ROOM0_ENTRANCE0("guideRoom0Entrance0", Room.GUIDE_ROOM_0, "entrance0"),

    CROSSROADS_ROOM0_ENTRANCE0("crossroadsRoom0Entrance0", Room.CROSSROADS_ROOM0, "entrance0"),
    CROSSROADS_ROOM0_ENTRANCE1("crossroadsRoom0Entrance1", Room.CROSSROADS_ROOM0, "entrance1"),

    CITY_ROOM0_ENTRANCE0("cityRoom0Entrance0", Room.CITY_ROOM0, "entrance0"),
    CITY_ROOM0_ENTRANCE1("cityRoom0Entrance1", Room.CITY_ROOM0, "entrance1"),

    CITY_ROOM1_ENTRANCE0("cityRoom1Entrance0", Room.CITY_ROOM1, "entrance0"),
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
