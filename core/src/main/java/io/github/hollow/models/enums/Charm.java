package io.github.hollow.models.enums;

import com.badlogic.gdx.scenes.scene2d.actions.LayoutAction;
import io.github.hollow.Controllers.LanguageController;

public enum Charm {
    QUICK_SLASH(LanguageController.getText("quickSlashName"),
        LanguageController.getText("quickSlashDescription"), 1,
        "pictures/charms/Quick Slash - _0003_charm_nail_slash_speed_up.png", true),
    UNBREAKABLE_STRENGTH(LanguageController.getText("unbreakableStrengthName"),
        LanguageController.getText("unbreakableStrengthDescription"), 1,
            "pictures/charms/Unbreakable Strength_0002_charm_glass_attack_up_full.png", false),
    DASHMASTER(LanguageController.getText("dashmasterName"),
        LanguageController.getText("dashmasterDescription"), 1,
        "pictures/charms/Dashmaster - _0011_charm_generic_03.png", true),
    SOUL_CATCHER(LanguageController.getText("soulCatcherName"),
        LanguageController.getText("soulCatcherDescription"), 1,
        "pictures/charms/Soul Catcher - _0001_charm_more_soul.png", true),
    VOID_HEART(LanguageController.getText("voidHeartName"),
        LanguageController.getText("voidHeartDescription"), 1,
        "pictures/charms/Void Heart - charm_black.png", false),
    SHARP_SHADOW(LanguageController.getText("sharpShadowName"),
        LanguageController.getText("sharpShadowDescription"), 1,
        "pictures/charms/Sharp Shadow - charm_shade_impact.png", true),
    HEAVY_BLOW(LanguageController.getText("heavyBlowName"),
        LanguageController.getText("heavyBlowDescription"), 1,
        "pictures/charms/Heavy Blow - _0008_charm_nail_damage_up.png", true),
    QUICK_FOCUS(LanguageController.getText("quickFocusName"),
        LanguageController.getText("quickFocusDescription"), 1,
        "pictures/charms/Quick Focus - _0005_charm_fast_focus.png", true),
    ;

    private final String name;
    private final String description;
    private final int notchCost;
    private final String imagePath;
    private final boolean isGivenInStart;

    Charm(String name, String description, int notchCost, String imagePath, boolean isGivenInStart) {
        this.name = name;
        this.description = description;
        this.notchCost = notchCost;
        this.imagePath = imagePath;
        this.isGivenInStart = isGivenInStart;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public int getNotchCost() {
        return notchCost;
    }

    public String getImagePath() {
        return imagePath;
    }

    public String getImagePath(boolean isUnlocked) {
        if(isUnlocked) {
            return this.imagePath;
        }
        else {
            return "pictures/charms/charm_backboard.png";
        }
    }

    public boolean isGivenInStart() {
        return isGivenInStart;
    }
}
