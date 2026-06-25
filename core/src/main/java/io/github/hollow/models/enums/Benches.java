package io.github.hollow.models.enums;

public enum Benches {
    SPAWN(Biome.FORGOTTEN_CROSSROADS);

    private final Biome biome;

    Benches(Biome biome) {
        this.biome = biome;
    }

    public Biome getBiome() {
        return biome;
    }
}
