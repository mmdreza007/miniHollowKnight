package io.github.hollow.models;

import io.github.hollow.models.enums.GuideCategory;

import java.util.Arrays;
import java.util.List;

public class GuideModel {
    private final List<GuideEntry> entries;
    private int selectedIndex = 0;

    public GuideModel(List<GuideEntry> entries) {
        this.entries = entries;
    }

    public static GuideModel createDefault() {
        return new GuideModel(Arrays.asList(
            new GuideEntry("ABILITY_MOVE", "guide.ability.move.name", "guide.ability.move.desc",
                GuideCategory.ABILITY, null),
            new GuideEntry("ABILITY_ATTACK", "guide.ability.attack.name", "guide.ability.attack.desc",
                GuideCategory.ABILITY, "KEY_ATTACK"),
            new GuideEntry("ABILITY_JUMP", "guide.ability.jump.name", "guide.ability.jump.desc",
                GuideCategory.ABILITY, "KEY_JUMP"),
            new GuideEntry("ABILITY_DASH", "guide.ability.dash.name", "guide.ability.dash.desc",
                GuideCategory.ABILITY, "KEY_DASH"),
            new GuideEntry("ABILITY_DOUBLE_JUMP", "guide.ability.doublejump.name", "guide.ability.doublejump.desc",
                GuideCategory.ABILITY, "KEY_JUMP"),
            new GuideEntry("ABILITY_SHADOW_DASH", "guide.ability.shadowdash.name", "guide.ability.shadowdash.desc",
                GuideCategory.ABILITY, "KEY_SUPER_DASH"),
            new GuideEntry("ABILITY_SOUL_SYSTEM", "guide.ability.soulsystem.name", "guide.ability.soulsystem.desc",
                GuideCategory.ABILITY, null),
            new GuideEntry("ABILITY_HEALING", "guide.ability.healing.name", "guide.ability.healing.desc",
                GuideCategory.ABILITY, "KEY_FOCUS_CAST"),
            new GuideEntry("ABILITY_SOUL_BALL", "guide.ability.soulball.name", "guide.ability.soulball.desc",
                GuideCategory.ABILITY, "KEY_QUICK_CAST"),
            new GuideEntry("ABILITY_SCREAM", "guide.ability.scream.name", "guide.ability.scream.desc",
                GuideCategory.ABILITY, "KEY_QUICK_CAST"),
            new GuideEntry("ABILITY_SHADOW_BALL", "guide.ability.shadowball.name", "guide.ability.shadowball.desc",
                GuideCategory.ABILITY, "KEY_QUICK_CAST"),
            new GuideEntry("ABILITY_SHADOW_SCREAM", "guide.ability.shadowscream.name", "guide.ability.shadowscream.desc",
                GuideCategory.ABILITY, "KEY_QUICK_CAST"),

            new GuideEntry("CHEAT_TELEPORT_BOSS", "guide.cheat.teleportboss.name", "guide.cheat.teleportboss.desc",
                GuideCategory.CHEAT, null),
            new GuideEntry("CHEAT_SPECTATOR_MODE", "guide.cheat.spectator.name", "guide.cheat.spectator.desc",
                GuideCategory.CHEAT, null),
            new GuideEntry("CHEAT_EMERGENCY_HEAL", "guide.cheat.emergencyheal.name", "guide.cheat.emergencyheal.desc",
                GuideCategory.CHEAT, null),
            new GuideEntry("CHEAT_REFILL_SOUL_VESSEL", "guide.cheat.refillsoul.name", "guide.cheat.refillsoul.desc",
                GuideCategory.CHEAT, null),
            new GuideEntry("CHEAT_GOD_MODE", "guide.cheat.godmode.name", "guide.cheat.godmode.desc",
                GuideCategory.CHEAT, null),
            new GuideEntry("CHEAT_INCREASE_HEALTH", "guide.cheat.increasehealth.name", "guide.cheat.increasehealth.desc",
                GuideCategory.CHEAT, null)
        ));
    }

    public List<GuideEntry> getEntries() { return entries; }

    public int getSelectedIndex() { return selectedIndex; }

    public void setSelectedIndex(int selectedIndex) {
        if (selectedIndex >= 0 && selectedIndex < entries.size()) {
            this.selectedIndex = selectedIndex;
        }
    }

    public GuideEntry getSelectedEntry() {
        return entries.get(selectedIndex);
    }
}
