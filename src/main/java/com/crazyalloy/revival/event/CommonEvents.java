package com.crazyalloy.revival.event;

import com.crazyalloy.revival.CrazyAlloyRevival;
import com.crazyalloy.revival.config.RevivalConfig;
import com.crazyalloy.revival.entity.BrownSugarRhino;
import com.crazyalloy.revival.entity.Bubblegum;
import com.crazyalloy.revival.entity.BubbalooCreeper;
import com.crazyalloy.revival.entity.CandyTubeDog;
import com.crazyalloy.revival.entity.CottonCandyTornado;
import com.crazyalloy.revival.entity.GingerbreadKing;
import com.crazyalloy.revival.entity.IceCreamVendor;
import com.crazyalloy.revival.entity.ImpostorCake;
import com.crazyalloy.revival.entity.GingerbreadSoldier;
import com.crazyalloy.revival.entity.GingerbreadWarrior;
import com.crazyalloy.revival.entity.GrapeSpider;
import com.crazyalloy.revival.entity.JellyBunny;
import com.crazyalloy.revival.entity.JellyShark;
import com.crazyalloy.revival.entity.JellySnake;
import com.crazyalloy.revival.entity.LollipopGuy;
import com.crazyalloy.revival.entity.RollCakeMonster;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnPlacements;
import com.crazyalloy.revival.registry.ModBlockEntities;
import com.crazyalloy.revival.registry.ModEntities;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.neoforged.neoforge.transfer.item.WorldlyContainerWrapper;

@EventBusSubscriber(modid = CrazyAlloyRevival.MOD_ID)
public final class CommonEvents {
    private static final Identifier HEALTH_MODIFIER = CrazyAlloyRevival.id("config_health");
    private static final Identifier DAMAGE_MODIFIER = CrazyAlloyRevival.id("config_damage");

    private CommonEvents() {}

    /** Sends the Alloy Table recipes to clients (recipes are server-side only), for the screen's recipe guide. */
    @SubscribeEvent
    public static void onDatapackSync(net.neoforged.neoforge.event.OnDatapackSyncEvent event) {
        event.sendRecipes(com.crazyalloy.revival.registry.ModRecipes.ALLOY_TABLE_TYPE.get(), com.crazyalloy.revival.registry.ModRecipes.ALLOY_ARMOR_TYPE.get());
    }

    @SubscribeEvent
    static void onAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.CANDY_TUBE_DOG.get(), CandyTubeDog.createAttributes().build());
        event.put(ModEntities.LOLLIPOP_GUY.get(), LollipopGuy.createAttributes().build());
        event.put(ModEntities.GRAPE_SPIDER.get(), GrapeSpider.createAttributes().build());
        event.put(ModEntities.BROWN_SUGAR_RHINO.get(), BrownSugarRhino.createAttributes().build());
        event.put(ModEntities.COTTON_CANDY_TORNADO.get(), CottonCandyTornado.createAttributes().build());
        event.put(ModEntities.BUBBLEGUM.get(), Bubblegum.createAttributes().build());
        event.put(ModEntities.GINGERBREAD_WARRIOR.get(), GingerbreadWarrior.createAttributes().build());
        event.put(ModEntities.GINGERBREAD_SOLDIER.get(), GingerbreadSoldier.createAttributes().build());
        event.put(ModEntities.GINGERBREAD_KING.get(), GingerbreadKing.createAttributes().build());
        event.put(ModEntities.ICE_CREAM_VENDOR.get(), IceCreamVendor.createAttributes().build());
        event.put(ModEntities.JELLY_BUNNY.get(), JellyBunny.createAttributes().build());
        event.put(ModEntities.JELLY_SNAKE.get(), JellySnake.createAttributes().build());
        event.put(ModEntities.JELLY_SHARK.get(), JellyShark.createAttributes().build());
        event.put(ModEntities.ROLL_CAKE_MONSTER.get(), RollCakeMonster.createAttributes().build());
        event.put(ModEntities.BUBBALOO_CREEPER.get(), BubbalooCreeper.createAttributes().build());
        event.put(ModEntities.IMPOSTOR_CAKE.get(), ImpostorCake.createAttributes().build());
        event.put(ModEntities.ICE_CREAM_ZOMBIE.get(), com.crazyalloy.revival.entity.IceCreamZombie.createAttributes().build());
        event.put(ModEntities.LIVING_ICE_CREAM.get(), com.crazyalloy.revival.entity.LivingIceCream.createAttributes().build());
        event.put(ModEntities.ICE_CREAM_BEAST.get(), com.crazyalloy.revival.entity.IceCreamBeast.createAttributes().build());
        event.put(ModEntities.ICE_CREAM_GARGOYLE.get(), com.crazyalloy.revival.entity.IceCreamGargoyle.createAttributes().build());
        event.put(ModEntities.ANGRY_ICE_CREAM_CONE.get(), com.crazyalloy.revival.entity.AngryIceCreamCone.createAttributes().build());
        event.put(ModEntities.ICE_CREAM_DRAGON.get(), com.crazyalloy.revival.entity.IceCreamDragon.createAttributes().build());
        event.put(ModEntities.GUARD_DINOSAUR.get(), com.crazyalloy.revival.entity.GuardDinosaur.createAttributes().build());
        event.put(ModEntities.SEGWAY.get(), com.crazyalloy.revival.entity.Segway.createAttributes().build());
        event.put(ModEntities.TROLL.get(), com.crazyalloy.revival.entity.Troll.createAttributes().build());
        event.put(ModEntities.FAIRY.get(), com.crazyalloy.revival.entity.Fairy.createAttributes().build());
        event.put(ModEntities.EVIL_FAIRY.get(), com.crazyalloy.revival.entity.EvilFairy.createAttributes().build());
        event.put(ModEntities.ENT.get(), com.crazyalloy.revival.entity.Ent.createAttributes().build());
        event.put(ModEntities.WIZARD.get(), com.crazyalloy.revival.entity.MysticDweller.createAttributes().build());
        event.put(ModEntities.DWARF.get(), com.crazyalloy.revival.entity.MysticDweller.createAttributes().build());
        event.put(ModEntities.SHADOW_EYE.get(), com.crazyalloy.revival.entity.ShadowEye.createAttributes().build());
        event.put(ModEntities.SHADOW_WANDERER.get(), com.crazyalloy.revival.entity.ShadowWanderer.createAttributes().build());
        event.put(ModEntities.MUSHROOM_MAN.get(), com.crazyalloy.revival.entity.MushroomMan.createAttributes().build());
        event.put(ModEntities.GIANT.get(), com.crazyalloy.revival.entity.Giant.createAttributes().build());
        event.put(ModEntities.CLOUD_FIGHTER.get(), com.crazyalloy.revival.entity.CloudFighter.createAttributes().build());
        event.put(ModEntities.LIVING_CARD.get(), com.crazyalloy.revival.entity.LivingCard.createAttributes().build());
        event.put(ModEntities.LIVING_DICE.get(), com.crazyalloy.revival.entity.LivingDice.createAttributes().build());
        event.put(ModEntities.SLOT_MACHINE.get(), com.crazyalloy.revival.entity.SlotMachine.createAttributes().build());
        event.put(ModEntities.CLOUD_FIGHTER_CHAMPION.get(), com.crazyalloy.revival.entity.CloudFighterChampion.createAttributes().build());
        event.put(ModEntities.CLOUD_DOG.get(), com.crazyalloy.revival.entity.CloudDog.createAttributes().build());
        event.put(ModEntities.MUSHROOM_CYCLOPS.get(), com.crazyalloy.revival.entity.MushroomCyclops.createAttributes().build());
        event.put(ModEntities.MUSHROOMCOPTER.get(), com.crazyalloy.revival.entity.Mushroomcopter.createAttributes().build());
        event.put(ModEntities.MAINTENANCE_ROBOT.get(), com.crazyalloy.revival.entity.tech.MaintenanceRobot.createAttributes().build());
        event.put(ModEntities.GARDENER_ROBOT.get(), com.crazyalloy.revival.entity.tech.GardenerRobot.createAttributes().build());
        event.put(ModEntities.SECURITY_DRONE.get(), com.crazyalloy.revival.entity.tech.SecurityDrone.createAttributes().build());
        event.put(ModEntities.SCRAP_CRAB.get(), com.crazyalloy.revival.entity.tech.ScrapCrab.createAttributes().build());
        event.put(ModEntities.CABLE_WORM.get(), com.crazyalloy.revival.entity.tech.CableWorm.createAttributes().build());
        event.put(ModEntities.SCRAP_COMPACTOR.get(), com.crazyalloy.revival.entity.tech.ScrapCompactor.createAttributes().build());
        event.put(ModEntities.OGRE.get(), com.crazyalloy.revival.entity.classic.Ogre.createAttributes().build());
        event.put(ModEntities.GINGERBREAD_MINION.get(), com.crazyalloy.revival.entity.classic.GingerbreadMinion.createAttributes().build());
        event.put(com.crazyalloy.revival.aero.AeroEntities.AERO_DOLPHIN.get(), com.crazyalloy.revival.aero.AeroDolphin.createAttributes().build());
        event.put(com.crazyalloy.revival.aero.AeroEntities.AERO_FISH.get(), com.crazyalloy.revival.aero.AeroFish.createAttributes().build());
        event.put(com.crazyalloy.revival.aero.AeroEntities.BUBBLE_GLIDER.get(), com.crazyalloy.revival.aero.BubbleGlider.createAttributes().build());
        event.put(com.crazyalloy.revival.aero.AeroEntities.AERO_ASSISTANT.get(), com.crazyalloy.revival.aero.AeroAssistant.createAttributes().build());
        event.put(com.crazyalloy.revival.corrupt.CorruptEntities.PARASITIC_VIRUS.get(), com.crazyalloy.revival.corrupt.ParasiticVirus.createAttributes().build());
        event.put(com.crazyalloy.revival.corrupt.CorruptEntities.GLITCH.get(), com.crazyalloy.revival.corrupt.Glitch.createAttributes().build());
        event.put(com.crazyalloy.revival.corrupt.CorruptEntities.DUPLICATOR.get(), com.crazyalloy.revival.corrupt.Duplicator.createAttributes().build());
        event.put(com.crazyalloy.revival.corrupt.CorruptEntities.HUNGRY_ARCHIVE.get(), com.crazyalloy.revival.corrupt.HungryArchive.createAttributes().build());
        event.put(com.crazyalloy.revival.corrupt.CorruptEntities.QUARANTINE_SENTINEL.get(), com.crazyalloy.revival.corrupt.QuarantineSentinel.createAttributes().build());
        event.put(com.crazyalloy.revival.corrupt.CorruptEntities.ADMINISTRATOR.get(), com.crazyalloy.revival.corrupt.Administrator.createAttributes().build());
        event.put(com.crazyalloy.revival.royal.RoyalEntities.CLOUD_KING.get(), com.crazyalloy.revival.royal.CloudKing.createAttributes().build());
        event.put(com.crazyalloy.revival.royal.RoyalEntities.ROYAL_GIANT.get(), com.crazyalloy.revival.royal.RoyalGiant.createAttributes().build());
    }

    @SubscribeEvent
    static void onSpawnPlacements(RegisterSpawnPlacementsEvent event) {
        event.register(ModEntities.CANDY_TUBE_DOG.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                CandyTubeDog::checkSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.LOLLIPOP_GUY.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                LollipopGuy::checkSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.GRAPE_SPIDER.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                GrapeSpider::checkSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        ground(event, ModEntities.BROWN_SUGAR_RHINO.get(), BrownSugarRhino::checkSpawnRules);
        ground(event, ModEntities.COTTON_CANDY_TORNADO.get(), CottonCandyTornado::checkSpawnRules);
        ground(event, ModEntities.BUBBLEGUM.get(), Bubblegum::checkSpawnRules);
        ground(event, ModEntities.GINGERBREAD_WARRIOR.get(), GingerbreadWarrior::checkSpawnRules);
        ground(event, ModEntities.GINGERBREAD_SOLDIER.get(), GingerbreadWarrior::checkSpawnRules);
        ground(event, ModEntities.JELLY_BUNNY.get(), JellyBunny::checkSpawnRules);
        ground(event, ModEntities.JELLY_SNAKE.get(), JellySnake::checkSpawnRules);
        ground(event, ModEntities.ROLL_CAKE_MONSTER.get(), RollCakeMonster::checkSpawnRules);
        ground(event, ModEntities.BUBBALOO_CREEPER.get(), BubbalooCreeper::checkSpawnRules);
        ground(event, ModEntities.IMPOSTOR_CAKE.get(), ImpostorCake::checkSpawnRules);
        ground(event, ModEntities.ICE_CREAM_ZOMBIE.get(), com.crazyalloy.revival.entity.IceCreamZombie::checkSpawnRules);
        ground(event, ModEntities.LIVING_ICE_CREAM.get(), com.crazyalloy.revival.entity.LivingIceCream::checkSpawnRules);
        ground(event, ModEntities.ICE_CREAM_BEAST.get(), com.crazyalloy.revival.entity.IceCreamBeast::checkSpawnRules);
        ground(event, ModEntities.ICE_CREAM_GARGOYLE.get(), com.crazyalloy.revival.entity.IceCreamGargoyle::checkSpawnRules);
        ground(event, ModEntities.ANGRY_ICE_CREAM_CONE.get(), com.crazyalloy.revival.entity.AngryIceCreamCone::checkSpawnRules);
        ground(event, ModEntities.GUARD_DINOSAUR.get(), com.crazyalloy.revival.entity.GuardDinosaur::checkSpawnRules);
        ground(event, ModEntities.SEGWAY.get(), com.crazyalloy.revival.entity.GuardDinosaur::checkSpawnRules);
        ground(event, ModEntities.TROLL.get(), com.crazyalloy.revival.entity.Troll::checkSpawnRules);
        ground(event, ModEntities.FAIRY.get(), com.crazyalloy.revival.entity.Fairy::checkSpawnRules);
        ground(event, ModEntities.EVIL_FAIRY.get(), com.crazyalloy.revival.entity.EvilFairy::checkSpawnRules);
        ground(event, ModEntities.ENT.get(), com.crazyalloy.revival.entity.Ent::checkSpawnRules);
        ground(event, ModEntities.SHADOW_EYE.get(), com.crazyalloy.revival.entity.ShadowEye::checkSpawnRules);
        ground(event, ModEntities.SHADOW_WANDERER.get(), com.crazyalloy.revival.entity.ShadowWanderer::checkSpawnRules);
        ground(event, ModEntities.MUSHROOM_MAN.get(), com.crazyalloy.revival.entity.MushroomMan::checkSpawnRules);
        ground(event, ModEntities.GIANT.get(), com.crazyalloy.revival.entity.Giant::checkSpawnRules);
        ground(event, ModEntities.CLOUD_FIGHTER.get(), com.crazyalloy.revival.entity.CloudFighter::checkSpawnRules);
        ground(event, ModEntities.LIVING_CARD.get(), com.crazyalloy.revival.entity.CasinoMonster::checkSpawnRules);
        ground(event, ModEntities.LIVING_DICE.get(), com.crazyalloy.revival.entity.CasinoMonster::checkSpawnRules);
        ground(event, ModEntities.SLOT_MACHINE.get(), com.crazyalloy.revival.entity.CasinoMonster::checkSpawnRules);
        ground(event, ModEntities.CLOUD_FIGHTER_CHAMPION.get(), com.crazyalloy.revival.entity.CloudFighter::checkSpawnRules);
        ground(event, ModEntities.CLOUD_DOG.get(), com.crazyalloy.revival.entity.CloudDog::checkSpawnRules);
        ground(event, ModEntities.MUSHROOM_CYCLOPS.get(), com.crazyalloy.revival.entity.MushroomCyclops::checkSpawnRules);
        ground(event, ModEntities.MUSHROOMCOPTER.get(), com.crazyalloy.revival.entity.Mushroomcopter::checkSpawnRules);
        ground(event, ModEntities.MAINTENANCE_ROBOT.get(), com.crazyalloy.revival.entity.tech.MaintenanceRobot::checkSpawnRules);
        ground(event, ModEntities.GARDENER_ROBOT.get(), com.crazyalloy.revival.entity.tech.GardenerRobot::checkSpawnRules);
        ground(event, ModEntities.SECURITY_DRONE.get(), com.crazyalloy.revival.entity.tech.SecurityDrone::checkSpawnRules);
        ground(event, ModEntities.SCRAP_CRAB.get(), com.crazyalloy.revival.entity.tech.ScrapCrab::checkSpawnRules);
        ground(event, ModEntities.CABLE_WORM.get(), com.crazyalloy.revival.entity.tech.CableWorm::checkSpawnRules);
        ground(event, ModEntities.SCRAP_COMPACTOR.get(), com.crazyalloy.revival.entity.tech.ScrapCompactor::checkSpawnRules);
        // Aero Gardens: the sky creatures appear at the surface (in the air or the water) and rise from there.
        event.register(com.crazyalloy.revival.aero.AeroEntities.AERO_DOLPHIN.get(), SpawnPlacementTypes.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.crazyalloy.revival.aero.AeroDolphin::checkSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(com.crazyalloy.revival.aero.AeroEntities.AERO_FISH.get(), SpawnPlacementTypes.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.crazyalloy.revival.aero.AeroFish::checkSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(com.crazyalloy.revival.aero.AeroEntities.BUBBLE_GLIDER.get(), SpawnPlacementTypes.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.crazyalloy.revival.aero.BubbleGlider::checkSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        // Corrupted Sector (1.0.0 part 6).
        ground(event, com.crazyalloy.revival.corrupt.CorruptEntities.PARASITIC_VIRUS.get(), com.crazyalloy.revival.corrupt.ParasiticVirus::checkSpawnRules);
        ground(event, com.crazyalloy.revival.corrupt.CorruptEntities.GLITCH.get(), com.crazyalloy.revival.corrupt.Glitch::checkSpawnRules);
        ground(event, com.crazyalloy.revival.corrupt.CorruptEntities.DUPLICATOR.get(), com.crazyalloy.revival.corrupt.Duplicator::checkSpawnRules);
        ground(event, com.crazyalloy.revival.corrupt.CorruptEntities.HUNGRY_ARCHIVE.get(), com.crazyalloy.revival.corrupt.HungryArchive::checkSpawnRules);
        ground(event, com.crazyalloy.revival.corrupt.CorruptEntities.QUARANTINE_SENTINEL.get(), com.crazyalloy.revival.corrupt.QuarantineSentinel::checkSpawnRules);
        event.register(ModEntities.JELLY_SHARK.get(), SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                JellyShark::checkSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }

    private static <T extends Entity> void ground(RegisterSpawnPlacementsEvent event, EntityType<T> type, SpawnPlacements.SpawnPredicate<T> rule) {
        event.register(type, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, rule, RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }

    @SubscribeEvent
    static void onCapabilities(RegisterCapabilitiesEvent event) {
        // Hoppers and pipes: top = ingredients, sides = fuel, bottom = output.
        event.registerBlockEntity(Capabilities.Item.BLOCK, ModBlockEntities.CHOCOLATE_FACTORY.get(), WorldlyContainerWrapper::new);
        // Mineral Converter: materials in from the top and sides, Money and Coins out from below.
        event.registerBlockEntity(Capabilities.Item.BLOCK, ModBlockEntities.MINERAL_CONVERTER.get(), WorldlyContainerWrapper::new);
    }

    /** Applies the configured difficulty multipliers to Crazy Alloy creatures when they spawn. */
    @SubscribeEvent
    static void onFinalizeSpawn(FinalizeSpawnEvent event) {
        Mob mob = event.getEntity();
        if (!CrazyAlloyRevival.MOD_ID.equals(BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()).getNamespace())) {
            return;
        }
        double health = RevivalConfig.MOB_HEALTH_MULTIPLIER.get() - 1.0;
        double damage = RevivalConfig.MOB_DAMAGE_MULTIPLIER.get() - 1.0;
        AttributeInstance maxHealth = mob.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealth != null && health != 0.0) {
            maxHealth.addOrReplacePermanentModifier(new AttributeModifier(HEALTH_MODIFIER, health, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
            mob.setHealth(mob.getMaxHealth());
        }
        AttributeInstance attack = mob.getAttribute(Attributes.ATTACK_DAMAGE);
        if (attack != null && damage != 0.0) {
            attack.addOrReplacePermanentModifier(new AttributeModifier(DAMAGE_MODIFIER, damage, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        }
    }

    /**
     * Revival proposal (config {@code cloudFallReturn}): a player who falls out of the Cloud Dimension drops back into
     * the Overworld high above the same spot, with Slow Falling, instead of dying in the void.
     */
    /** Blocks of a fall the Cloud-Lined Boots absorb completely; the rest of the fall does half damage. */
    public static final float CLOUD_BOOTS_ABSORB = 4.0F;

    /**
     * Cloud-Lined Boots (0.9.0): the first {@link #CLOUD_BOOTS_ABSORB} blocks of every fall are absorbed and the rest
     * does half damage; each fall they soften costs the boots 1 durability. A fixed limit: a long fall still hurts.
     */
    @SubscribeEvent
    static void onLivingFall(net.neoforged.neoforge.event.entity.living.LivingFallEvent event) {
        var entity = event.getEntity();
        var boots = entity.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.FEET);
        if (!boots.is(com.crazyalloy.revival.registry.ModItems.CLOUD_LINED_BOOTS.get())) {
            return;
        }
        double distance = event.getDistance();
        double safe = entity.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.SAFE_FALL_DISTANCE);
        if (distance <= safe) {
            return;
        }
        event.setDistance(Math.max(0.0, distance - CLOUD_BOOTS_ABSORB));
        event.setDamageMultiplier(event.getDamageMultiplier() * 0.5F);
        if (!entity.level().isClientSide()) {
            boots.hurtAndBreak(1, entity, net.minecraft.world.entity.EquipmentSlot.FEET);
        }
    }

    /** Breaking a Scrap Pile angers the Scrap Crabs around it (1.0.0). */
    @SubscribeEvent
    static void onBlockBreak(net.neoforged.neoforge.event.level.block.BreakBlockEvent event) {
        if (event.getState().is(com.crazyalloy.revival.registry.ModBlocks.SCRAP_PILE.get())
                && event.getLevel() instanceof net.minecraft.server.level.ServerLevel level) {
            com.crazyalloy.revival.entity.tech.ScrapCrab.onScrapBroken(level, event.getPos(), event.getPlayer());
        }
    }

    @SubscribeEvent
    static void onPlayerTick(net.neoforged.neoforge.event.tick.PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof net.minecraft.server.level.ServerPlayer sp && sp.tickCount % 20 == 0) {
            com.crazyalloy.revival.corrupt.CorruptedSector.tickPlayer(sp);
        }
        if (event.getEntity() instanceof net.minecraft.server.level.ServerPlayer player
                && player.level().dimension() == com.crazyalloy.revival.worldgen.ModWorldgen.CLOUD_DIMENSION
                && player.getY() < player.level().getMinY() - 16 && RevivalConfig.CLOUD_FALL_RETURN.get() && !player.isSpectator()) {
            fallBackToOverworld(player);
        }
    }

    /** Sends {@code player} from the Cloud Dimension down to the Overworld above the same x/z. False if there is no Overworld. */
    public static boolean fallBackToOverworld(net.minecraft.server.level.ServerPlayer player) {
        net.minecraft.server.level.ServerLevel overworld = player.level().getServer().getLevel(net.minecraft.world.level.Level.OVERWORLD);
        if (overworld == null) {
            return false;
        }
        int x = net.minecraft.util.Mth.floor(player.getX()), z = net.minecraft.util.Mth.floor(player.getZ());
        int ground = overworld.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, x, z);
        double y = Math.min(ground + 48, overworld.getMaxY() - 8);
        player.teleport(new net.minecraft.world.level.portal.TeleportTransition(overworld, new net.minecraft.world.phys.Vec3(player.getX(), y, player.getZ()),
                net.minecraft.world.phys.Vec3.ZERO, player.getYRot(), player.getXRot(), e -> {
                    if (e instanceof net.minecraft.world.entity.LivingEntity living) {
                        living.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.SLOW_FALLING, 400, 0));
                        living.resetFallDistance();
                    }
                    if (e instanceof net.minecraft.server.level.ServerPlayer p) {
                        p.sendOverlayMessage(net.minecraft.network.chat.Component.translatable("message.crazyalloy_revival.cloud_fall"));
                    }
                }));
        return true;
    }
}
