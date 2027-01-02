package dev.itemstyles;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

public enum StyleCategory {
    CRYSTALS("Crystals", "item/end_crystal.png", "item/end_crystal\\.png", "entity/end_crystal/end_crystal\\.png", "entity/end_crystal\\.png"),
    ANCHORS("Anchors", "block/respawn_anchor_top.png", "block/respawn_anchor_.*\\.png"),
    GLOWSTONE("Glowstone", "block/glowstone.png", "block/glowstone\\.png"),
    PEARLS("Perlen", "item/ender_pearl.png", "item/ender_pearl\\.png"),
    TOTEMS("Totems", "item/totem_of_undying.png", "item/totem_of_undying\\.png"),
    GAPPLES("Gapples", "item/golden_apple.png", "item/(enchanted_)?golden_apple\\.png"),
    XP("XP-Flaschen", "item/experience_bottle.png", "item/experience_bottle\\.png"),
    SWORDS("Schwerter", "item/netherite_sword.png", "item/(netherite|diamond)_sword\\.png"),
    AXES("\u00c4xte", "item/netherite_axe.png", "item/(netherite|diamond)_axe\\.png"),
    PICKAXES("Spitzhacken", "item/netherite_pickaxe.png", "item/(netherite|diamond)_pickaxe\\.png"),
    ARMOR("R\u00fcstung", "item/netherite_chestplate.png", "item/(netherite|diamond)_(helmet|chestplate|leggings|boots)\\.png", "entity/equipment/humanoid(_leggings)?/(netherite|diamond)\\.png", "models/armor/(netherite|diamond)_layer_[12]\\.png"),
    ELYTRA("Elytren", "item/elytra.png", "item/(broken_)?elytra\\.png", "entity/elytra\\.png", "entity/equipment/wings/elytra\\.png"),
    SHIELDS("Schilde", "entity/shield_base_nopattern.png", "entity/shield_base(_nopattern)?\\.png", "entity/shield/.*base.*\\.png"),
    MACES("Maces", "item/mace.png", "item/mace\\.png");

    public final String displayName;
    public final String iconPath;
    public final List<Pattern> patterns;

    private StyleCategory(String displayName, String iconPath, String ... regexes) {
        this.displayName = displayName;
        this.iconPath = iconPath;
        this.patterns = Arrays.stream(regexes).map(Pattern::compile).toList();
    }

    public boolean matches(String texturePath) {
        for (Pattern p : this.patterns) {
            if (!p.matcher(texturePath).matches()) continue;
            return true;
        }
        return false;
    }

    public List<String> fallbackPaths() {
        ArrayList<String> out = new ArrayList<String>();
        for (Pattern p : this.patterns) {
            String s = p.pattern();
            if (s.contains("(") || s.contains("*") || s.contains("[")) continue;
            out.add(s.replace("\\.", "."));
        }
        if (!out.contains(this.iconPath)) {
            out.add(this.iconPath);
        }
        return out;
    }
}

