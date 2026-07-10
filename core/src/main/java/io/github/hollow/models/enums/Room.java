package io.github.hollow.models.enums;

public enum Room {
    GUIDE_ROOM_0(Biome.FORGOTTEN_CROSSROADS, "map/tsx/guideRoom0.tmx"),

    CROSSROADS_ROOM0(Biome.FORGOTTEN_CROSSROADS, "map/tsx/crossroadsRoom0.tmx"),

    CITY_ROOM0(Biome.CITY_OF_TEARS, "map/tsx/cityRoom0.tmx"),

    CITY_ROOM1(Biome.CITY_OF_TEARS, "map/tsx/cityRoom1.tmx"),
    ;

    private final Biome biome;
    private final String tiledMapPath;

    Room(Biome biome, String tiledMapPath) {
        this.biome = biome;
        this.tiledMapPath = tiledMapPath;
    }

    public Biome getBiome() {
        return biome;
    }

    public String getTiledMapPath() {
        return tiledMapPath;
    }
}
