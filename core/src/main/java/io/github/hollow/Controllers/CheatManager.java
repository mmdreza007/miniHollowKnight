package io.github.hollow.Controllers;

import com.badlogic.gdx.Gdx;

public class CheatManager {

    public void execute(String cheatId) {
        switch (cheatId) {
            case "CHEAT_TELEPORT_BOSS":
                teleportToBossRoom();
                break;
            case "CHEAT_SPECTATOR_MODE":
                toggleSpectatorMode();
                break;
            case "CHEAT_EMERGENCY_HEAL":
                emergencyHeal();
                break;
            case "CHEAT_REFILL_SOUL_VESSEL":
                refillSoulVessel();
                break;
            case "CHEAT_GOD_MODE":
                toggleGodMode();
                break;
            case "CHEAT_INCREASE_HEALTH":
                increaseHealth();
                break;
            default:
                Gdx.app.error("CHEAT", "Unknown cheat id: " + cheatId);
        }
    }

    private void teleportToBossRoom() {
        // TODO: hook into your ScreenRouter / world loader to jump the player
    }

    private void toggleSpectatorMode() {
        // TODO: flip a flag on your Player/GameState that disables collision & combat
    }

    private void emergencyHeal() {
        // TODO: set player.currentHealth = player.maxHealth
    }

    private void refillSoulVessel() {
        // TODO: set player.currentSoul = player.maxSoul
    }

    private void toggleGodMode() {
        // TODO: flip a flag that ignores incoming damage
    }

    private void increaseHealth() {
        // TODO: player.maxHealth++ or similar, per your health-vessel logic
    }
}
