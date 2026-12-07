package com.crazyalloy.revival.registry;

import com.crazyalloy.revival.CrazyAlloyRevival;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Sound events. Stage 1 points them at re-pitched vanilla sounds (see sounds.json); they are provisional. */
public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, CrazyAlloyRevival.MOD_ID);

    public static final DeferredHolder<SoundEvent, SoundEvent> CANDY_TUBE_DOG_AMBIENT = register("entity.candy_tube_dog.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> CANDY_TUBE_DOG_HURT = register("entity.candy_tube_dog.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> CANDY_TUBE_DOG_DEATH = register("entity.candy_tube_dog.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> CANDY_TUBE_DOG_SHED = register("entity.candy_tube_dog.shed");
    public static final DeferredHolder<SoundEvent, SoundEvent> LOLLIPOP_GUY_AMBIENT = register("entity.lollipop_guy.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> LOLLIPOP_GUY_HURT = register("entity.lollipop_guy.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> LOLLIPOP_GUY_DEATH = register("entity.lollipop_guy.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> LOLLIPOP_GUY_GIFT = register("entity.lollipop_guy.gift");
    public static final DeferredHolder<SoundEvent, SoundEvent> GRAPE_SPIDER_AMBIENT = register("entity.grape_spider.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> GRAPE_SPIDER_HURT = register("entity.grape_spider.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> GRAPE_SPIDER_DEATH = register("entity.grape_spider.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> CHOCOLATE_FACTORY_WORKING = register("block.chocolate_factory.working");

    // Stage 2 creatures: one ambient/hurt/death set each (provisional re-pitched vanilla sounds).
    public static final MobSounds BROWN_SUGAR_RHINO = mob("brown_sugar_rhino");
    public static final MobSounds COTTON_CANDY_TORNADO = mob("cotton_candy_tornado");
    public static final MobSounds BUBBLEGUM = mob("bubblegum");
    public static final MobSounds GINGERBREAD = mob("gingerbread");
    public static final MobSounds JELLY_BUNNY = mob("jelly_bunny");
    public static final MobSounds JELLY_SNAKE = mob("jelly_snake");
    public static final MobSounds JELLY_SHARK = mob("jelly_shark");
    public static final MobSounds ROLL_CAKE_MONSTER = mob("roll_cake_monster");
    public static final DeferredHolder<SoundEvent, SoundEvent> BUBBLEGUM_POP = register("entity.bubblegum.pop");
    public static final DeferredHolder<SoundEvent, SoundEvent> GINGERBREAD_SOLDIER_SHOOT = register("entity.gingerbread_soldier.shoot");

    // Stage 3: Gingerbread King.
    public static final MobSounds GINGERBREAD_KING = mob("gingerbread_king");
    public static final DeferredHolder<SoundEvent, SoundEvent> GINGERBREAD_KING_ROAR = register("entity.gingerbread_king.roar");
    public static final DeferredHolder<SoundEvent, SoundEvent> GINGERBREAD_KING_SLAM = register("entity.gingerbread_king.slam");
    public static final DeferredHolder<SoundEvent, SoundEvent> GINGERBREAD_KING_SUMMON = register("entity.gingerbread_king.summon");

    // Stage 5: Impostor Cake and Ice Cream Machine.
    public static final MobSounds IMPOSTOR_CAKE = mob("impostor_cake");
    public static final DeferredHolder<SoundEvent, SoundEvent> IMPOSTOR_CAKE_REVEAL = register("entity.impostor_cake.reveal");
    public static final DeferredHolder<SoundEvent, SoundEvent> IMPOSTOR_CAKE_CHOMP = register("entity.impostor_cake.chomp");
    public static final DeferredHolder<SoundEvent, SoundEvent> ICE_CREAM_MACHINE_SERVE = register("block.ice_cream_machine.serve");

    // Stage 6: Ice Cream Dimension creatures (provisional re-pitched vanilla sounds).
    public static final MobSounds ICE_CREAM_ZOMBIE = mob("ice_cream_zombie");
    public static final MobSounds ICE_CREAM_BEAST = mob("ice_cream_beast");
    public static final MobSounds ICE_CREAM_GARGOYLE = mob("ice_cream_gargoyle");
    public static final MobSounds LIVING_ICE_CREAM = mob("living_ice_cream");
    public static final MobSounds ANGRY_ICE_CREAM_CONE = mob("angry_ice_cream_cone");
    public static final MobSounds ICE_CREAM_DRAGON = mob("ice_cream_dragon");
    public static final DeferredHolder<SoundEvent, SoundEvent> ICE_CREAM_DRAGON_ROAR = register("entity.ice_cream_dragon.roar");

    // Stage 7: the Bank (provisional re-pitched vanilla sounds).
    public static final MobSounds GUARD_DINOSAUR = mob("guard_dinosaur");
    public static final DeferredHolder<SoundEvent, SoundEvent> GUARD_DINOSAUR_ALERT = register("entity.guard_dinosaur.alert");
    public static final MobSounds SEGWAY = mob("segway");
    public static final DeferredHolder<SoundEvent, SoundEvent> AK47_SHOOT = register("item.ak47.shoot");
    public static final DeferredHolder<SoundEvent, SoundEvent> MINERAL_CONVERTER_CONVERT = register("block.mineral_converter.convert");

    // Stage 8: the Mystic Grove (provisional re-pitched vanilla sounds).
    public static final MobSounds TROLL = mob("troll");
    public static final MobSounds FAIRY = mob("fairy");
    public static final MobSounds EVIL_FAIRY = mob("evil_fairy");
    public static final MobSounds SHADOW_EYE = mob("shadow_eye");
    public static final MobSounds WIZARD = mob("wizard");
    public static final MobSounds DWARF = mob("dwarf");
    public static final MobSounds SHADOW_WANDERER = mob("shadow_wanderer");
    public static final MobSounds ENT = mob("ent");

    // 0.8.0: the Mushroom Depths (provisional re-pitched vanilla sounds).
    public static final MobSounds MUSHROOM_MAN = mob("mushroom_man");
    public static final MobSounds MUSHROOM_CYCLOPS = mob("mushroom_cyclops");
    /** The Mushroomcopter's ambient sound is the whir of its propeller. */
    public static final MobSounds MUSHROOMCOPTER = mob("mushroomcopter");
    public static final DeferredHolder<SoundEvent, SoundEvent> MUSHROOMCOPTER_SHOOT = register("entity.mushroomcopter.shoot");
    public static final DeferredHolder<SoundEvent, SoundEvent> MUSHROOM_DEPTHS_ADDITIONS = register("ambient.mushroom_depths.additions");

    // 0.9.0: the Cloud Dimension (provisional re-pitched vanilla sounds).
    public static final MobSounds GIANT = mob("giant");
    public static final MobSounds CLOUD_FIGHTER = mob("cloud_fighter");
    public static final MobSounds CLOUD_DOG = mob("cloud_dog");
    public static final DeferredHolder<SoundEvent, SoundEvent> UPDRAFT_WIND = register("block.updraft.wind");
    /** Gusts of wind heard now and then in the Cloud Dimension. */
    public static final DeferredHolder<SoundEvent, SoundEvent> CLOUDS_WIND = register("ambient.clouds.wind");

    // 0.9.0: the Casino (provisional re-pitched vanilla sounds).
    public static final MobSounds LIVING_CARD = mob("living_card");
    public static final DeferredHolder<SoundEvent, SoundEvent> LIVING_CARD_FLICK = register("entity.living_card.flick");
    public static final DeferredHolder<SoundEvent, SoundEvent> LIVING_CARD_DASH = register("entity.living_card.dash");
    public static final MobSounds LIVING_DICE = mob("living_dice");
    public static final DeferredHolder<SoundEvent, SoundEvent> LIVING_DICE_TUMBLE = register("entity.living_dice.tumble");
    public static final DeferredHolder<SoundEvent, SoundEvent> LIVING_DICE_SLAM = register("entity.living_dice.slam");
    public static final MobSounds SLOT_MACHINE = mob("slot_machine");
    public static final DeferredHolder<SoundEvent, SoundEvent> SLOT_MACHINE_WAKE = register("entity.slot_machine.wake");
    public static final DeferredHolder<SoundEvent, SoundEvent> SLOT_MACHINE_HOP = register("entity.slot_machine.hop");
    public static final DeferredHolder<SoundEvent, SoundEvent> SLOT_MACHINE_SLAM = register("entity.slot_machine.slam");
    public static final DeferredHolder<SoundEvent, SoundEvent> SLOT_MACHINE_SPIN = register("entity.slot_machine.spin");
    public static final DeferredHolder<SoundEvent, SoundEvent> SLOT_MACHINE_WIN = register("entity.slot_machine.win");
    public static final DeferredHolder<SoundEvent, SoundEvent> SLOT_MACHINE_JACKPOT = register("entity.slot_machine.jackpot");
    public static final DeferredHolder<SoundEvent, SoundEvent> SLOT_MACHINE_THREAT = register("entity.slot_machine.threat");
    public static final DeferredHolder<SoundEvent, SoundEvent> SLOT_MACHINE_EMPTY = register("entity.slot_machine.empty");
    public static final DeferredHolder<SoundEvent, SoundEvent> THROWING_CARD_THROW = register("item.throwing_card.throw");
    public static final DeferredHolder<SoundEvent, SoundEvent> THROWING_CARD_HIT = register("item.throwing_card.hit");
    public static final DeferredHolder<SoundEvent, SoundEvent> RANDOM_DICE_THROW = register("item.random_dice.throw");
    public static final DeferredHolder<SoundEvent, SoundEvent> RANDOM_DICE_BOUNCE = register("item.random_dice.bounce");
    public static final DeferredHolder<SoundEvent, SoundEvent> RANDOM_DICE_RESULT = register("item.random_dice.result");

    // 1.0.0 Techville (provisional re-pitched vanilla sounds).
    public static final MobSounds MAINTENANCE_ROBOT = mob("maintenance_robot");
    public static final DeferredHolder<SoundEvent, SoundEvent> MAINTENANCE_ROBOT_WELD = register("entity.maintenance_robot.weld");
    public static final DeferredHolder<SoundEvent, SoundEvent> MAINTENANCE_ROBOT_SCAN = register("entity.maintenance_robot.scan");
    public static final DeferredHolder<SoundEvent, SoundEvent> MAINTENANCE_ROBOT_TRADE = register("entity.maintenance_robot.trade");
    public static final DeferredHolder<SoundEvent, SoundEvent> MAINTENANCE_ROBOT_DENY = register("entity.maintenance_robot.deny");
    public static final MobSounds GARDENER_ROBOT = mob("gardener_robot");
    public static final DeferredHolder<SoundEvent, SoundEvent> GARDENER_ROBOT_PRUNE = register("entity.gardener_robot.prune");
    public static final DeferredHolder<SoundEvent, SoundEvent> GARDENER_ROBOT_WATER = register("entity.gardener_robot.water");
    public static final MobSounds SECURITY_DRONE = mob("security_drone");
    public static final DeferredHolder<SoundEvent, SoundEvent> SECURITY_DRONE_ALERT = register("entity.security_drone.alert");
    public static final DeferredHolder<SoundEvent, SoundEvent> SECURITY_DRONE_CHARGE = register("entity.security_drone.charge");
    public static final DeferredHolder<SoundEvent, SoundEvent> SECURITY_DRONE_SHOOT = register("entity.security_drone.shoot");
    public static final MobSounds SCRAP_CRAB = mob("scrap_crab");
    public static final DeferredHolder<SoundEvent, SoundEvent> SCRAP_CRAB_HIDE = register("entity.scrap_crab.hide");
    public static final DeferredHolder<SoundEvent, SoundEvent> SCRAP_CRAB_RUMMAGE = register("entity.scrap_crab.rummage");
    public static final DeferredHolder<SoundEvent, SoundEvent> SCRAP_CRAB_STEP = register("entity.scrap_crab.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> TECHVILLE_AMBIENT = register("ambient.techville.additions");
    // 1.0.0 part 2: Scrap Caverns.
    public static final MobSounds CABLE_WORM = mob("cable_worm");
    public static final DeferredHolder<SoundEvent, SoundEvent> CABLE_WORM_WAKE = register("entity.cable_worm.wake");
    public static final DeferredHolder<SoundEvent, SoundEvent> CABLE_WORM_BITE = register("entity.cable_worm.bite");
    public static final DeferredHolder<SoundEvent, SoundEvent> CABLE_WORM_CHARGE = register("entity.cable_worm.charge");
    public static final DeferredHolder<SoundEvent, SoundEvent> CABLE_WORM_DISCHARGE = register("entity.cable_worm.discharge");
    public static final MobSounds SCRAP_COMPACTOR = mob("scrap_compactor");
    public static final MobSounds OGRE = mob("ogre");
    public static final DeferredHolder<SoundEvent, SoundEvent> SCRAP_COMPACTOR_REV = register("entity.scrap_compactor.rev");
    public static final DeferredHolder<SoundEvent, SoundEvent> SCRAP_COMPACTOR_CRUSH = register("entity.scrap_compactor.crush");
    public static final DeferredHolder<SoundEvent, SoundEvent> SCRAP_COMPACTOR_PLATE = register("entity.scrap_compactor.plate");
    public static final DeferredHolder<SoundEvent, SoundEvent> SCRAP_COMPACTOR_PLATE_BREAK = register("entity.scrap_compactor.plate_break");
    public static final DeferredHolder<SoundEvent, SoundEvent> SCRAP_COMPACTOR_TRACKS = register("entity.scrap_compactor.tracks");
    public static final DeferredHolder<SoundEvent, SoundEvent> SCRAP_CAVERNS_AMBIENT = register("ambient.scrap_caverns.additions");

    public record MobSounds(DeferredHolder<SoundEvent, SoundEvent> ambient, DeferredHolder<SoundEvent, SoundEvent> hurt,
                            DeferredHolder<SoundEvent, SoundEvent> death) {}

    private static MobSounds mob(String name) {
        return new MobSounds(register("entity." + name + ".ambient"), register("entity." + name + ".hurt"), register("entity." + name + ".death"));
    }

    private static DeferredHolder<SoundEvent, SoundEvent> register(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(CrazyAlloyRevival.id(name)));
    }

    private ModSounds() {}
}
