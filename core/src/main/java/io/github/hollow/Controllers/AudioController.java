package io.github.hollow.Controllers;

import io.github.hollow.models.AppModel;

public class AudioController {
    public void run() {
        AudioPlayer player = AppModel.getInstance().getCurrentMusic().getPlayer();

        float masterVolume = AppModel.getInstance().getMasterVolume();

        if(player.isSfx())
            player.updateVolume(AppModel.getInstance().getSoundVolume() * masterVolume);
        else
            player.updateVolume(AppModel.getInstance().getMusicVolume() * masterVolume);

        player.play();
    }
}
