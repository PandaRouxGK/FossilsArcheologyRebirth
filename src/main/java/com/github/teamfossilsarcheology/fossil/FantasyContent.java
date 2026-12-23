package com.github.teamfossilsarcheology.fossil;

import net.minecraft.resources.Identifier;

import java.util.Set;

/** Central list of optional fantasy content removed when fantasyContentEnabled is false. */
public final class FantasyContent {
    private FantasyContent() {}

    public static final Set<String> BLOCKS = Set.of(
            "ancient_chest", "anu_barrier_face", "anu_barrier_origin", "anu_portal", "anu_statue",
            "anubite_statue", "home_portal");

    public static final Set<String> ITEMS = Set.of(
            "ancient_clock", "ancient_helmet", "ancient_javelin", "ancient_key", "ancient_sword",
            "broken_helmet", "broken_sword", "essence_chicken", "essence_stunted", "failuresaurus_flesh",
            "magic_conch", "music_disc_anu", "music_disc_scarab",
            "scarab_axe", "scarab_gem", "scarab_gem_aquatic", "scarab_hoe", "scarab_pickaxe",
            "scarab_shovel", "scarab_sword");

    public static final Set<String> HOSTILES = Set.of("anu_boss", "sentry_piglin", "tar_slime", "failuresaurus");

    public static final Set<String> HOSTILE_EGGS = Set.of(
            "spawn_egg_anu_boss", "spawn_egg_sentry_piglin", "spawn_egg_tar_slime", "spawn_egg_failuresaurus");

    /** Data files hidden from the server resource manager while fantasy content is disabled. */
    private static final Set<String> HIDDEN_DATA = Set.of(
            "dimension/anu_lair.json", "dimension/treasure_room.json",
            "worldgen/biome/anu_lair.json", "worldgen/biome/treasure_room.json",
            "worldgen/structure/anu_castle.json", "worldgen/structure/treasure_room.json",
            "worldgen/structure/egyptian_academy.json", "worldgen/structure/aztec_temple.json",
            "worldgen/structure/aztec_weapon_shop.json",
            "worldgen/structure_set/anu_castle.json", "worldgen/structure_set/treasure_room.json",
            "worldgen/structure_set/egyptian_academy.json", "worldgen/structure_set/aztec_temple.json",
            "worldgen/structure_set/aztec_weapon_shop.json",
            "worldgen/template_pool/egyptian_academy.json", "worldgen/template_pool/treasure_room.json",
            "worldgen/template_pool/aztec_temple.json", "worldgen/template_pool/aztec_weapon_shop.json",
            "structure/treasure_room.nbt", "structure/egyptian_academy.nbt",
            "loot_table/chests/anu_castle.json", "loot_table/chests/egyptian_academy.json",
            "loot_table/chests/hell_boat.json",
            "loot_table/entities/anu_boss.json", "loot_table/entities/failuresaurus.json",
            "jukebox_song/music_disc_anu.json", "jukebox_song/music_disc_scarab.json",
            "recipe/ancient_chest.json", "recipe/ancient_clock.json", "recipe/ancient_key.json",
            "recipe/anu_statue.json", "recipe/anubite_statue.json",
            "recipe/essence_chicken.json", "recipe/essence_stunted.json",
            "recipe/magic_conch.json", "recipe/scarab_axe.json", "recipe/scarab_gem_aquatic.json",
            "recipe/scarab_hoe.json", "recipe/scarab_pickaxe.json", "recipe/scarab_shovel.json",
            "recipe/scarab_sword.json", "recipe/spawn_egg_tar_slime.json");

    private static final Set<String> HIDDEN_PREFIXES = Set.of(
            "worldgen/template_pool/anu_castle/",
            "structure/anu_castle", "structure/aztec/",
            "loot_table/chests/aztec/");

    public static boolean enabled() {
        return ModConfig.fantasyContentEnabled;
    }

    public static boolean isDisabledItem(String name) {
        return ITEMS.contains(name) || HOSTILE_EGGS.contains(name);
    }

    public static boolean isDisabledBlock(String name) {
        return BLOCKS.contains(name);
    }

    /** Returns true for a registry id (with or without the fossil namespace) removed when disabled. */
    public static boolean isDisabledId(String id) {
        if (id == null) return false;
        String name = id.startsWith("fossil:") ? id.substring("fossil:".length()) : id;
        return ITEMS.contains(name) || BLOCKS.contains(name) || HOSTILE_EGGS.contains(name);
    }

    /** Server data paths hidden from the resource manager when fantasy content is disabled. */
    public static boolean isHiddenData(Identifier id) {
        if (!"fossil".equals(id.getNamespace())) return false;
        String path = id.getPath();
        if (HIDDEN_DATA.contains(path)) return true;
        for (String prefix : HIDDEN_PREFIXES) {
            if (path.startsWith(prefix)) return true;
        }
        if (path.startsWith("loot_table/blocks/") && path.endsWith(".json")) {
            String name = path.substring("loot_table/blocks/".length(), path.length() - ".json".length());
            return BLOCKS.contains(name);
        }
        return false;
    }
}
