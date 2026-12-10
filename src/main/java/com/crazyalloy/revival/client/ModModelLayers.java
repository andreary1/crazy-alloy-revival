package com.crazyalloy.revival.client;

import com.crazyalloy.revival.CrazyAlloyRevival;
import net.minecraft.client.model.geom.ModelLayerLocation;

public final class ModModelLayers {
    public static final ModelLayerLocation CANDY_TUBE_DOG = layer("candy_tube_dog");
    public static final ModelLayerLocation LOLLIPOP_GUY = layer("lollipop_guy");
    public static final ModelLayerLocation GRAPE_SPIDER = layer("grape_spider");
    public static final ModelLayerLocation BROWN_SUGAR_RHINO = layer("brown_sugar_rhino");
    public static final ModelLayerLocation COTTON_CANDY_TORNADO = layer("cotton_candy_tornado");
    public static final ModelLayerLocation BUBBLEGUM = layer("bubblegum");
    public static final ModelLayerLocation GINGERBREAD_WARRIOR = layer("gingerbread_warrior");
    public static final ModelLayerLocation GINGERBREAD_SOLDIER = layer("gingerbread_soldier");
    public static final ModelLayerLocation GINGERBREAD_KING = layer("gingerbread_king");
    public static final ModelLayerLocation JELLY_BUNNY = layer("jelly_bunny");
    public static final ModelLayerLocation JELLY_SNAKE = layer("jelly_snake");
    public static final ModelLayerLocation JELLY_SHARK = layer("jelly_shark");
    public static final ModelLayerLocation ROLL_CAKE_MONSTER = layer("roll_cake_monster");
    public static final ModelLayerLocation ICE_CREAM_VENDOR = layer("ice_cream_vendor");
    public static final ModelLayerLocation IMPOSTOR_CAKE = layer("impostor_cake");
    public static final ModelLayerLocation ICE_CREAM_MACHINE_LEVER = layer("ice_cream_machine_lever");
    public static final ModelLayerLocation ICE_CREAM_ZOMBIE = layer("ice_cream_zombie");
    public static final ModelLayerLocation ICE_CREAM_BEAST = layer("ice_cream_beast");
    public static final ModelLayerLocation ICE_CREAM_GARGOYLE = layer("ice_cream_gargoyle");
    public static final ModelLayerLocation LIVING_ICE_CREAM = layer("living_ice_cream");
    public static final ModelLayerLocation ANGRY_ICE_CREAM_CONE = layer("angry_ice_cream_cone");
    public static final ModelLayerLocation ICE_CREAM_DRAGON = layer("ice_cream_dragon");
    public static final ModelLayerLocation GUARD_DINOSAUR = layer("guard_dinosaur");
    public static final ModelLayerLocation SEGWAY = layer("segway");
    public static final ModelLayerLocation TROLL = layer("troll");
    public static final ModelLayerLocation FAIRY = layer("fairy");
    public static final ModelLayerLocation ENT = layer("ent");
    public static final ModelLayerLocation SHADOW_EYE = layer("shadow_eye");
    public static final ModelLayerLocation WIZARD = layer("wizard");
    public static final ModelLayerLocation DWARF = layer("dwarf");
    public static final ModelLayerLocation SHADOW_WANDERER = layer("shadow_wanderer");

    public static final ModelLayerLocation MUSHROOM_MAN = layer("mushroom_man");
    public static final ModelLayerLocation MUSHROOM_CYCLOPS = layer("mushroom_cyclops");
    public static final ModelLayerLocation GIANT = layer("giant");
    public static final ModelLayerLocation CLOUD_FIGHTER = layer("cloud_fighter");
    public static final ModelLayerLocation CLOUD_FIGHTER_CHAMPION = layer("cloud_fighter_champion");
    public static final ModelLayerLocation CLOUD_DOG = layer("cloud_dog");
    public static final ModelLayerLocation MUSHROOMCOPTER = layer("mushroomcopter");
    public static final ModelLayerLocation LIVING_CARD = layer("living_card");
    public static final ModelLayerLocation LIVING_DICE = layer("living_dice");
    public static final ModelLayerLocation SLOT_MACHINE = layer("slot_machine");
    public static final ModelLayerLocation MAINTENANCE_ROBOT = layer("maintenance_robot");
    public static final ModelLayerLocation GARDENER_ROBOT = layer("gardener_robot");
    public static final ModelLayerLocation SECURITY_DRONE = layer("security_drone");
    public static final ModelLayerLocation SCRAP_CRAB = layer("scrap_crab");
    public static final ModelLayerLocation CABLE_WORM = layer("cable_worm");
    public static final ModelLayerLocation SCRAP_COMPACTOR = layer("scrap_compactor");
    public static final ModelLayerLocation OGRE = layer("ogre");
    public static final ModelLayerLocation GINGERBREAD_MINION = layer("gingerbread_minion");
    public static final ModelLayerLocation AERO_DOLPHIN = layer("aero_dolphin");
    public static final ModelLayerLocation AERO_FISH = layer("aero_fish");
    public static final ModelLayerLocation BUBBLE_GLIDER = layer("bubble_glider");
    public static final ModelLayerLocation AERO_ASSISTANT = layer("aero_assistant");
    public static final ModelLayerLocation PARASITIC_VIRUS = layer("parasitic_virus");
    public static final ModelLayerLocation GLITCH = layer("glitch");
    public static final ModelLayerLocation DUPLICATOR = layer("duplicator");
    public static final ModelLayerLocation HUNGRY_ARCHIVE = layer("hungry_archive");
    public static final ModelLayerLocation QUARANTINE_SENTINEL = layer("quarantine_sentinel");
    public static final ModelLayerLocation ADMINISTRATOR = layer("administrator");
    // 1.0.0 part 7: the Cloud King's court.
    public static final ModelLayerLocation CLOUD_KING = layer("cloud_king");
    public static final ModelLayerLocation ROYAL_GIANT = layer("royal_giant");

    private static ModelLayerLocation layer(String name) {
        return new ModelLayerLocation(CrazyAlloyRevival.id(name), "main");
    }

    private ModModelLayers() {}
}
