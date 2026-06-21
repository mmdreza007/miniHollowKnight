package io.github.hollow.Controllers;

import io.github.hollow.models.AppModel;

public class AudioController {
    public void run() {
        AudioPlayer player = AppModel.getInstance().getCurrentMusic().getPlayer();

        if(player.isSfx())
            player.updateVolume(AppModel.getInstance().getSoundVolume());
        else
            player.updateVolume(AppModel.getInstance().getMusicVolume());

        player.play();
    }
}
