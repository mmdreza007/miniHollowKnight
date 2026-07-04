package io.github.hollow.Controllers;

import io.github.hollow.models.enums.Bench;
import io.github.hollow.models.enums.Music;

public interface PlayerViewListener {
    void onAnimationStateReset();
    void onSpawnDustParticle(float x, float y, boolean isDestroyed, int attackDirection, int wallId);

    void playSound(Music sound);
    void stopSound(Music sound);
}
