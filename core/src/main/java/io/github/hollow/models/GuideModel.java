package io.github.hollow.models;

import io.github.hollow.models.enums.GuideCategory;

import java.util.ArrayList;
import java.util.List;

public class GuideModel {
    private final List<GuideEntry> entries;
    private int selectedIndex;

    public GuideModel() {
        this.entries = buildEntries();
        this.selectedIndex = 0;
    }

    public static GuideModel createDefault() {
        return new GuideModel();
    }

    private List<GuideEntry> buildEntries() {
        List<GuideEntry> list = new ArrayList<>();

        list.add(new GuideEntry("moveLeft", "moveLeftName", "moveLeftDescription",
            GuideCategory.ABILITY, "KEY_LEFT"));
        list.add(new GuideEntry("moveRight", "moveRightName", "moveRightDescription",
            GuideCategory.ABILITY, "KEY_RIGHT"));
        list.add(new GuideEntry("jump", "jumpAbilityName", "jumpAbilityDescription",
            GuideCategory.ABILITY, "KEY_JUMP"));
        list.add(new GuideEntry("doubleJump", "doubleJumpName", "doubleJumpDescription",
            GuideCategory.ABILITY, "KEY_JUMP"));
        list.add(new GuideEntry("attack", "attackAbilityName", "attackAbilityDescription",
            GuideCategory.ABILITY, "KEY_ATTACK"));
        list.add(new GuideEntry("heal", "healAbilityName", "healAbilityDescription",
            GuideCategory.ABILITY, "KEY_FOCUS_CAST"));
        list.add(new GuideEntry("dash", "dashAbilityName", "dashAbilityDescription",
            GuideCategory.ABILITY, "KEY_DASH"));
        list.add(new GuideEntry("shadowDash", "shadowDashName", "shadowDashDescription",
            GuideCategory.ABILITY, "KEY_SUPER_DASH"));
        list.add(new GuideEntry("soulBall", "soulBallName", "soulBallDescription",
            GuideCategory.ABILITY, "KEY_QUICK_CAST"));
        list.add(new GuideEntry("shadowBall", "shadowBallName", "shadowBallDescription",
            GuideCategory.ABILITY, "KEY_QUICK_CAST"));

        list.add(new GuideEntry("scream", "screamName", "screamDescription",
            GuideCategory.ABILITY, "KEY_UP", "KEY_QUICK_CAST"));
        list.add(new GuideEntry("shadowScream", "shadowScreamName", "shadowScreamDescription",
            GuideCategory.ABILITY, "KEY_UP", "KEY_QUICK_CAST"));

        list.add(new GuideEntry("cheatTeleportBoss", "cheatTeleportBossName", "cheatTeleportBossDescription",
            GuideCategory.CHEAT, null));
        list.add(new GuideEntry("cheatFly", "cheatFlyName", "cheatFlyDescription",
            GuideCategory.CHEAT, null));
        list.add(new GuideEntry("cheatEmergencyHeal", "cheatEmergencyHealName", "cheatEmergencyHealDescription",
            GuideCategory.CHEAT, null));
        list.add(new GuideEntry("cheatFillSoul", "cheatFillSoulName", "cheatFillSoulDescription",
            GuideCategory.CHEAT, null));
        list.add(new GuideEntry("cheatGodMode", "cheatGodModeName", "cheatGodModeDescription",
            GuideCategory.CHEAT, null));
        list.add(new GuideEntry("cheatKillAll", "cheatKillAllName", "cheatKillAllDescription",
            GuideCategory.CHEAT, null));

        return list;
    }

    public List<GuideEntry> getEntries() {
        return entries;
    }

    public int getSelectedIndex() {
        return selectedIndex;
    }

    public void setSelectedIndex(int index) {
        if (index < 0 || index >= entries.size()) return;
        this.selectedIndex = index;
    }

    public GuideEntry getSelectedEntry() {
        return entries.get(selectedIndex);
    }
}
