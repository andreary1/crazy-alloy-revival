package com.crazyalloy.revival;

import com.crazyalloy.revival.client.ModModelLayers;
import com.crazyalloy.revival.client.model.BrownSugarRhinoModel;
import com.crazyalloy.revival.client.model.BubblegumModel;
import com.crazyalloy.revival.client.model.CandyTubeDogModel;
import com.crazyalloy.revival.client.model.CottonCandyTornadoModel;
import com.crazyalloy.revival.client.model.GingerbreadKingModel;
import com.crazyalloy.revival.client.model.GingerbreadModel;
import com.crazyalloy.revival.client.model.JellyBunnyModel;
import com.crazyalloy.revival.client.model.JellySharkModel;
import com.crazyalloy.revival.client.model.JellySnakeModel;
import com.crazyalloy.revival.client.model.RollCakeMonsterModel;
import com.crazyalloy.revival.client.model.IceCreamVendorModel;
import com.crazyalloy.revival.client.model.ImpostorCakeModel;
import com.crazyalloy.revival.client.renderer.IceCreamMachineRenderer;
import com.crazyalloy.revival.client.screen.IceCreamMachineScreen;
import com.crazyalloy.revival.registry.ModBlockEntities;
import com.crazyalloy.revival.client.renderer.BubbalooCreeperRenderer;
import com.crazyalloy.revival.client.renderer.RevivalMobRenderer;
import com.crazyalloy.revival.client.renderer.SimpleMobRenderer;
import com.crazyalloy.revival.registry.ModFluids;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.environment.FogEnvironment;
import net.minecraft.client.resources.model.sprite.Material;
import net.neoforged.neoforge.client.event.RegisterFluidModelsEvent;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import org.joml.Vector4f;
import org.jspecify.annotations.Nullable;
import com.crazyalloy.revival.client.model.GrapeSpiderModel;
import com.crazyalloy.revival.client.model.LollipopGuyModel;
import com.crazyalloy.revival.client.renderer.CandyTubeDogRenderer;
import com.crazyalloy.revival.client.renderer.GrapeSpiderRenderer;
import com.crazyalloy.revival.client.renderer.LollipopGuyRenderer;
import com.crazyalloy.revival.client.screen.ChocolateFactoryScreen;
import com.crazyalloy.revival.registry.ModEntities;
import com.crazyalloy.revival.registry.ModMenus;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/** Client-only entry point. Never loaded on a dedicated server. */
@Mod(value = CrazyAlloyRevival.MOD_ID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = CrazyAlloyRevival.MOD_ID, value = Dist.CLIENT)
public final class CrazyAlloyRevivalClient {
    public CrazyAlloyRevivalClient(ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }

    @SubscribeEvent
    static void onLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(ModModelLayers.CANDY_TUBE_DOG, CandyTubeDogModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.LOLLIPOP_GUY, LollipopGuyModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.GRAPE_SPIDER, GrapeSpiderModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.BROWN_SUGAR_RHINO, BrownSugarRhinoModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.COTTON_CANDY_TORNADO, CottonCandyTornadoModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.BUBBLEGUM, BubblegumModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.GINGERBREAD_WARRIOR, GingerbreadModel::createWarriorLayer);
        event.registerLayerDefinition(ModModelLayers.GINGERBREAD_SOLDIER, GingerbreadModel::createSoldierLayer);
        event.registerLayerDefinition(ModModelLayers.GINGERBREAD_KING, GingerbreadKingModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.JELLY_BUNNY, JellyBunnyModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.JELLY_SNAKE, JellySnakeModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.JELLY_SHARK, JellySharkModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.ROLL_CAKE_MONSTER, RollCakeMonsterModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.ICE_CREAM_VENDOR, IceCreamVendorModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.IMPOSTOR_CAKE, ImpostorCakeModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.ICE_CREAM_MACHINE_LEVER, IceCreamMachineRenderer::createLeverLayer);
        event.registerLayerDefinition(ModModelLayers.ICE_CREAM_ZOMBIE, com.crazyalloy.revival.client.model.IceCreamZombieModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.ICE_CREAM_BEAST, com.crazyalloy.revival.client.model.IceCreamBeastModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.ICE_CREAM_GARGOYLE, com.crazyalloy.revival.client.model.IceCreamGargoyleModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.LIVING_ICE_CREAM, com.crazyalloy.revival.client.model.LivingIceCreamModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.ANGRY_ICE_CREAM_CONE, com.crazyalloy.revival.client.model.AngryIceCreamConeModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.ICE_CREAM_DRAGON, com.crazyalloy.revival.client.model.IceCreamDragonModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.GUARD_DINOSAUR, com.crazyalloy.revival.client.model.GuardDinosaurModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.SEGWAY, com.crazyalloy.revival.client.model.SegwayModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.TROLL, com.crazyalloy.revival.client.model.TrollModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.FAIRY, com.crazyalloy.revival.client.model.FairyModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.ENT, com.crazyalloy.revival.client.model.EntModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.WIZARD, com.crazyalloy.revival.client.model.WizardModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.DWARF, com.crazyalloy.revival.client.model.DwarfModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.SHADOW_EYE, com.crazyalloy.revival.client.model.ShadowEyeModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.SHADOW_WANDERER, com.crazyalloy.revival.client.model.ShadowWandererModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.MUSHROOM_MAN, com.crazyalloy.revival.client.model.MushroomManModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.GIANT, com.crazyalloy.revival.client.model.GiantModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.CLOUD_FIGHTER, com.crazyalloy.revival.client.model.CloudFighterModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.CLOUD_FIGHTER_CHAMPION, com.crazyalloy.revival.client.model.CloudFighterModel::createChampionLayer);
        event.registerLayerDefinition(ModModelLayers.CLOUD_DOG, com.crazyalloy.revival.client.model.CloudDogModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.MUSHROOM_CYCLOPS, com.crazyalloy.revival.client.model.MushroomCyclopsModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.MUSHROOMCOPTER, com.crazyalloy.revival.client.model.MushroomcopterModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.LIVING_CARD, com.crazyalloy.revival.client.model.LivingCardModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.LIVING_DICE, com.crazyalloy.revival.client.model.LivingDiceModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.SLOT_MACHINE, com.crazyalloy.revival.client.model.SlotMachineModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.MAINTENANCE_ROBOT, com.crazyalloy.revival.client.model.MaintenanceRobotModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.GARDENER_ROBOT, com.crazyalloy.revival.client.model.GardenerRobotModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.SECURITY_DRONE, com.crazyalloy.revival.client.model.SecurityDroneModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.SCRAP_CRAB, com.crazyalloy.revival.client.model.ScrapCrabModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.CABLE_WORM, com.crazyalloy.revival.client.model.CableWormModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.SCRAP_COMPACTOR, com.crazyalloy.revival.client.model.ScrapCompactorModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.OGRE, com.crazyalloy.revival.client.model.OgreModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.GINGERBREAD_MINION, GingerbreadModel::createWarriorLayer);
        event.registerLayerDefinition(ModModelLayers.AERO_DOLPHIN, com.crazyalloy.revival.aero.client.AeroDolphinModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.AERO_FISH, com.crazyalloy.revival.aero.client.AeroFishModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.BUBBLE_GLIDER, com.crazyalloy.revival.aero.client.BubbleGliderModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.AERO_ASSISTANT, com.crazyalloy.revival.aero.client.AeroAssistantModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.PARASITIC_VIRUS, com.crazyalloy.revival.corrupt.client.ParasiticVirusModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.GLITCH, com.crazyalloy.revival.corrupt.client.GlitchModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.DUPLICATOR, com.crazyalloy.revival.corrupt.client.DuplicatorModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.HUNGRY_ARCHIVE, com.crazyalloy.revival.corrupt.client.HungryArchiveModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.QUARANTINE_SENTINEL, com.crazyalloy.revival.corrupt.client.QuarantineSentinelModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.ADMINISTRATOR, com.crazyalloy.revival.corrupt.client.AdministratorModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.CLOUD_KING, com.crazyalloy.revival.client.model.CloudKingModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.ROYAL_GIANT, com.crazyalloy.revival.client.model.RoyalGiantModel::createBodyLayer);
    }

    @SubscribeEvent
    static void onRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.CANDY_TUBE_DOG.get(), CandyTubeDogRenderer::new);
        event.registerEntityRenderer(ModEntities.LOLLIPOP_GUY.get(), LollipopGuyRenderer::new);
        event.registerEntityRenderer(ModEntities.GRAPE_SPIDER.get(), GrapeSpiderRenderer::new);
        event.registerEntityRenderer(ModEntities.BROWN_SUGAR_RHINO.get(),
                c -> new RevivalMobRenderer<>(c, new BrownSugarRhinoModel(c.bakeLayer(ModModelLayers.BROWN_SUGAR_RHINO)), 1.0F, "brown_sugar_rhino", 1.25F));
        event.registerEntityRenderer(ModEntities.COTTON_CANDY_TORNADO.get(),
                c -> new RevivalMobRenderer<>(c, new CottonCandyTornadoModel(c.bakeLayer(ModModelLayers.COTTON_CANDY_TORNADO)), 0.5F, "cotton_candy_tornado", 1.0F));
        event.registerEntityRenderer(ModEntities.BUBBLEGUM.get(),
                c -> new SimpleMobRenderer<>(c, new BubblegumModel(c.bakeLayer(ModModelLayers.BUBBLEGUM)), 0.4F, "bubblegum"));
        event.registerEntityRenderer(ModEntities.GINGERBREAD_WARRIOR.get(), c -> new RevivalMobRenderer<>(c,
                new GingerbreadModel(c.bakeLayer(ModModelLayers.GINGERBREAD_WARRIOR), GingerbreadModel.Kind.WARRIOR), 0.4F, "gingerbread_warrior", 1.0F));
        event.registerEntityRenderer(ModEntities.GINGERBREAD_SOLDIER.get(), c -> new RevivalMobRenderer<>(c,
                new GingerbreadModel(c.bakeLayer(ModModelLayers.GINGERBREAD_SOLDIER), GingerbreadModel.Kind.SOLDIER), 0.4F, "gingerbread_soldier", 1.0F));
        event.registerEntityRenderer(ModEntities.GINGERBREAD_KING.get(), c -> new RevivalMobRenderer<>(c,
                new GingerbreadKingModel(c.bakeLayer(ModModelLayers.GINGERBREAD_KING)), 1.1F, "gingerbread_king", 1.25F));
        event.registerEntityRenderer(ModEntities.JELLY_BUNNY.get(),
                c -> new SimpleMobRenderer<>(c, new JellyBunnyModel(c.bakeLayer(ModModelLayers.JELLY_BUNNY)), 0.3F, "jelly_bunny"));
        event.registerEntityRenderer(ModEntities.JELLY_SNAKE.get(),
                c -> new SimpleMobRenderer<>(c, new JellySnakeModel(c.bakeLayer(ModModelLayers.JELLY_SNAKE)), 0.3F, "jelly_snake"));
        event.registerEntityRenderer(ModEntities.JELLY_SHARK.get(),
                c -> new RevivalMobRenderer<>(c, new JellySharkModel(c.bakeLayer(ModModelLayers.JELLY_SHARK)), 0.8F, "jelly_shark", 1.25F));
        event.registerEntityRenderer(ModEntities.ROLL_CAKE_MONSTER.get(),
                c -> new RevivalMobRenderer<>(c, new RollCakeMonsterModel(c.bakeLayer(ModModelLayers.ROLL_CAKE_MONSTER)), 0.5F, "roll_cake_monster", 1.0F));
        event.registerEntityRenderer(ModEntities.ICE_CREAM_VENDOR.get(),
                c -> new RevivalMobRenderer<>(c, new IceCreamVendorModel(c.bakeLayer(ModModelLayers.ICE_CREAM_VENDOR)), 0.5F, "ice_cream_vendor", 0.9375F));
        event.registerEntityRenderer(ModEntities.BUBBALOO_CREEPER.get(), BubbalooCreeperRenderer::new);
        event.registerEntityRenderer(ModEntities.IMPOSTOR_CAKE.get(),
                c -> new RevivalMobRenderer<>(c, new ImpostorCakeModel(c.bakeLayer(ModModelLayers.IMPOSTOR_CAKE)), 0.55F, "impostor_cake", 1.0F));
        event.registerBlockEntityRenderer(ModBlockEntities.ICE_CREAM_MACHINE.get(), IceCreamMachineRenderer::new);
        registerIceCreamDimension(event);
        event.registerEntityRenderer(ModEntities.GUARD_DINOSAUR.get(), c -> new RevivalMobRenderer<>(c,
                new com.crazyalloy.revival.client.model.GuardDinosaurModel(c.bakeLayer(ModModelLayers.GUARD_DINOSAUR)), 0.6F, "guard_dinosaur", 1.0F));
        event.registerEntityRenderer(ModEntities.SEGWAY.get(), c -> new RevivalMobRenderer<>(c,
                new com.crazyalloy.revival.client.model.SegwayModel(c.bakeLayer(ModModelLayers.SEGWAY)), 0.5F, "segway", 1.0F));
        registerMysticGrove(event);
        event.registerEntityRenderer(ModEntities.BULLET.get(), c -> new ThrownItemRenderer<>(c, 0.5F, false));
        event.registerEntityRenderer(ModEntities.BROWN_SUGAR_BRICK.get(), ThrownItemRenderer::new);
        event.registerEntityRenderer(ModEntities.GUMDROP_SHOT.get(), ThrownItemRenderer::new);
        event.registerEntityRenderer(ModEntities.JELLY_SNAKE_SHOT.get(), c -> new ThrownItemRenderer<>(c, 1.5F, false));
    }

    /** Stage 6 creatures. The zombie and the living ice cream pick one of four textures from their flavour variant. */
    private static void registerIceCreamDimension(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.ICE_CREAM_ZOMBIE.get(), c -> new RevivalMobRenderer<>(c,
                new com.crazyalloy.revival.client.model.IceCreamZombieModel(c.bakeLayer(ModModelLayers.ICE_CREAM_ZOMBIE)), 0.5F,
                RevivalMobRenderer.flavorTextures("ice_cream_zombie"), 1.0F));
        event.registerEntityRenderer(ModEntities.LIVING_ICE_CREAM.get(), c -> new RevivalMobRenderer<>(c,
                new com.crazyalloy.revival.client.model.LivingIceCreamModel(c.bakeLayer(ModModelLayers.LIVING_ICE_CREAM)), 0.35F,
                RevivalMobRenderer.flavorTextures("living_ice_cream"), 1.0F));
        event.registerEntityRenderer(ModEntities.ICE_CREAM_BEAST.get(), c -> new RevivalMobRenderer<>(c,
                new com.crazyalloy.revival.client.model.IceCreamBeastModel(c.bakeLayer(ModModelLayers.ICE_CREAM_BEAST)), 0.9F, "ice_cream_beast", 1.4F));
        event.registerEntityRenderer(ModEntities.ICE_CREAM_GARGOYLE.get(), c -> new RevivalMobRenderer<>(c,
                new com.crazyalloy.revival.client.model.IceCreamGargoyleModel(c.bakeLayer(ModModelLayers.ICE_CREAM_GARGOYLE)), 0.4F, "ice_cream_gargoyle", 1.2F));
        event.registerEntityRenderer(ModEntities.ANGRY_ICE_CREAM_CONE.get(), c -> new RevivalMobRenderer<>(c,
                new com.crazyalloy.revival.client.model.AngryIceCreamConeModel(c.bakeLayer(ModModelLayers.ANGRY_ICE_CREAM_CONE)), 0.35F, "angry_ice_cream_cone", 1.0F));
        event.registerEntityRenderer(ModEntities.ICE_CREAM_DRAGON.get(), c -> new RevivalMobRenderer<>(c,
                new com.crazyalloy.revival.client.model.IceCreamDragonModel(c.bakeLayer(ModModelLayers.ICE_CREAM_DRAGON)), 1.4F, "ice_cream_dragon", 2.4F));
    }

    /** Stage 8 creatures. The Fairy and the Evil Fairy share one model with different textures. */
    private static void registerMysticGrove(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.TROLL.get(), c -> new RevivalMobRenderer<>(c,
                new com.crazyalloy.revival.client.model.TrollModel(c.bakeLayer(ModModelLayers.TROLL)), 0.7F, "troll", 1.0F));
        event.registerEntityRenderer(ModEntities.FAIRY.get(), c -> new RevivalMobRenderer<>(c,
                new com.crazyalloy.revival.client.model.FairyModel(c.bakeLayer(ModModelLayers.FAIRY)), 0.4F, "fairy", 0.6F));
        event.registerEntityRenderer(ModEntities.EVIL_FAIRY.get(), c -> new RevivalMobRenderer<>(c,
                new com.crazyalloy.revival.client.model.FairyModel(c.bakeLayer(ModModelLayers.FAIRY)), 0.4F, "evil_fairy", 0.6F));
        event.registerEntityRenderer(ModEntities.ENT.get(), c -> new RevivalMobRenderer<>(c,
                new com.crazyalloy.revival.client.model.EntModel(c.bakeLayer(ModModelLayers.ENT)), 0.7F, "ent", 1.4F));
        event.registerEntityRenderer(ModEntities.WIZARD.get(), c -> new RevivalMobRenderer<>(c,
                new com.crazyalloy.revival.client.model.WizardModel(c.bakeLayer(ModModelLayers.WIZARD)), 0.5F, "wizard", 1.0F));
        event.registerEntityRenderer(ModEntities.DWARF.get(), c -> new RevivalMobRenderer<>(c,
                new com.crazyalloy.revival.client.model.DwarfModel(c.bakeLayer(ModModelLayers.DWARF)), 0.45F, "dwarf", 1.0F));
        event.registerEntityRenderer(ModEntities.SHADOW_EYE.get(), c -> new RevivalMobRenderer<>(c,
                new com.crazyalloy.revival.client.model.ShadowEyeModel(c.bakeLayer(ModModelLayers.SHADOW_EYE)), 0.5F, "shadow_eye", 1.0F));
        event.registerEntityRenderer(ModEntities.SHADOW_WANDERER.get(), c -> new RevivalMobRenderer<>(c,
                new com.crazyalloy.revival.client.model.ShadowWandererModel(c.bakeLayer(ModModelLayers.SHADOW_WANDERER)), 0.5F, "shadow_wanderer", 1.0F));
        registerMushroomDepths(event);
    }

    /** 0.8.0 creatures of the Mushroom Depths; all three have glowing eyes. */
    private static void registerMushroomDepths(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.MUSHROOM_MAN.get(), c -> RevivalMobRenderer.withGlowingEyes(new RevivalMobRenderer<>(c,
                new com.crazyalloy.revival.client.model.MushroomManModel(c.bakeLayer(ModModelLayers.MUSHROOM_MAN)), 0.5F, "mushroom_man", 1.0F), "mushroom_man"));
        event.registerEntityRenderer(ModEntities.GIANT.get(), c -> new RevivalMobRenderer<>(c,
                new com.crazyalloy.revival.client.model.GiantModel(c.bakeLayer(ModModelLayers.GIANT)), 0.6F, "giant", 2.4F));
        event.registerEntityRenderer(ModEntities.CLOUD_FIGHTER.get(), c -> new RevivalMobRenderer<>(c,
                new com.crazyalloy.revival.client.model.CloudFighterModel(c.bakeLayer(ModModelLayers.CLOUD_FIGHTER)), 0.7F, "cloud_fighter", 1.0F));
        event.registerEntityRenderer(ModEntities.CLOUD_FIGHTER_CHAMPION.get(), c -> new RevivalMobRenderer<>(c,
                new com.crazyalloy.revival.client.model.CloudFighterModel(c.bakeLayer(ModModelLayers.CLOUD_FIGHTER_CHAMPION)), 0.7F, "cloud_fighter_champion", 1.5F));
        event.registerEntityRenderer(ModEntities.CLOUD_DOG.get(), c -> new RevivalMobRenderer<>(c,
                new com.crazyalloy.revival.client.model.CloudDogModel(c.bakeLayer(ModModelLayers.CLOUD_DOG)), 0.5F,
                new String[] {"cloud_dog", "cloud_dog_charged"}, 1.0F));
        event.registerEntityRenderer(ModEntities.MUSHROOM_CYCLOPS.get(), c -> RevivalMobRenderer.withGlowingEyes(new RevivalMobRenderer<>(c,
                new com.crazyalloy.revival.client.model.MushroomCyclopsModel(c.bakeLayer(ModModelLayers.MUSHROOM_CYCLOPS)), 0.6F, "mushroom_cyclops", 1.1F), "mushroom_cyclops"));
        event.registerEntityRenderer(ModEntities.MUSHROOMCOPTER.get(), c -> RevivalMobRenderer.withGlowingEyes(new RevivalMobRenderer<>(c,
                new com.crazyalloy.revival.client.model.MushroomcopterModel(c.bakeLayer(ModModelLayers.MUSHROOMCOPTER)), 0.4F, "mushroomcopter", 1.0F), "mushroomcopter"));
        event.registerEntityRenderer(ModEntities.SPORE_SHOT.get(), c -> new ThrownItemRenderer<>(c, 0.75F, false));
        event.registerEntityRenderer(ModEntities.SPELL_BOLT.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
        registerCasino(event);
        registerTech(event);
    }

    /** 0.9.0 Casino creatures and the thrown card and die. */
    private static void registerCasino(EntityRenderersEvent.RegisterRenderers event) {
        String[] suits = java.util.Arrays.stream(com.crazyalloy.revival.entity.CardSuit.values()).map(s -> "living_card_" + s.id()).toArray(String[]::new);
        event.registerEntityRenderer(ModEntities.LIVING_CARD.get(), c -> new RevivalMobRenderer<>(c,
                new com.crazyalloy.revival.client.model.LivingCardModel(c.bakeLayer(ModModelLayers.LIVING_CARD)), 0.4F, suits, 1.0F));
        event.registerEntityRenderer(ModEntities.LIVING_DICE.get(), c -> new com.crazyalloy.revival.client.renderer.CasinoMobRenderer<>(c,
                new com.crazyalloy.revival.client.model.LivingDiceModel(c.bakeLayer(ModModelLayers.LIVING_DICE)), 0.5F, "living_dice", 1.0F));
        event.registerEntityRenderer(ModEntities.SLOT_MACHINE.get(), c -> {
            var renderer = new com.crazyalloy.revival.client.renderer.CasinoMobRenderer<>(c,
                    new com.crazyalloy.revival.client.model.SlotMachineModel(c.bakeLayer(ModModelLayers.SLOT_MACHINE)), 0.6F, "slot_machine", 1.0F);
            renderer.addLayer(new com.crazyalloy.revival.client.renderer.LightsLayer<>(renderer, "slot_machine"));
            return renderer;
        });
        event.registerEntityRenderer(ModEntities.THROWING_CARD.get(), com.crazyalloy.revival.client.renderer.ThrowingCardRenderer::new);
        event.registerEntityRenderer(ModEntities.RANDOM_DICE.get(), com.crazyalloy.revival.client.renderer.RandomDiceRenderer::new);
    }

    /** 1.0.0 Techville robots, drone and crab. */
    private static void registerTech(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.MAINTENANCE_ROBOT.get(), c -> {
            var renderer = new RevivalMobRenderer<>(c,
                    new com.crazyalloy.revival.client.model.MaintenanceRobotModel(c.bakeLayer(ModModelLayers.MAINTENANCE_ROBOT)), 0.5F, "maintenance_robot", 1.0F);
            renderer.addLayer(new com.crazyalloy.revival.client.renderer.LightsLayer<>(renderer, "maintenance_robot"));
            return renderer;
        });
        event.registerEntityRenderer(ModEntities.GARDENER_ROBOT.get(), c -> {
            var renderer = new RevivalMobRenderer<>(c,
                    new com.crazyalloy.revival.client.model.GardenerRobotModel(c.bakeLayer(ModModelLayers.GARDENER_ROBOT)), 0.5F, "gardener_robot", 1.0F);
            renderer.addLayer(new com.crazyalloy.revival.client.renderer.LightsLayer<>(renderer, "gardener_robot"));
            return renderer;
        });
        event.registerEntityRenderer(ModEntities.SECURITY_DRONE.get(), c -> {
            var renderer = new RevivalMobRenderer<>(c,
                    new com.crazyalloy.revival.client.model.SecurityDroneModel(c.bakeLayer(ModModelLayers.SECURITY_DRONE)), 0.4F, "security_drone", 1.0F);
            renderer.addLayer(new com.crazyalloy.revival.client.renderer.PhaseLightsLayer<>(renderer, "security_drone", 3, "blue", "yellow", "red", "yellow"));
            return renderer;
        });
        event.registerEntityRenderer(ModEntities.SCRAP_CRAB.get(), c -> new RevivalMobRenderer<>(c,
                new com.crazyalloy.revival.client.model.ScrapCrabModel(c.bakeLayer(ModModelLayers.SCRAP_CRAB)), 0.45F,
                new String[] {"scrap_crab_metal_box", "scrap_crab_monitor", "scrap_crab_computer_case"}, 1.0F));
        event.registerEntityRenderer(ModEntities.CABLE_WORM.get(), c -> {
            var renderer = new RevivalMobRenderer<>(c,
                    new com.crazyalloy.revival.client.model.CableWormModel(c.bakeLayer(ModModelLayers.CABLE_WORM)), 0.35F, "cable_worm", 1.0F);
            renderer.addLayer(new com.crazyalloy.revival.client.renderer.PhaseLightsLayer<>(renderer, "cable_worm", 5,
                    "off", "head", "charge1", "charge2", "charge3", "head"));
            return renderer;
        });
        event.registerEntityRenderer(ModEntities.SCRAP_COMPACTOR.get(), c -> {
            var renderer = new RevivalMobRenderer<>(c,
                    new com.crazyalloy.revival.client.model.ScrapCompactorModel(c.bakeLayer(ModModelLayers.SCRAP_COMPACTOR)), 0.9F, "scrap_compactor", 1.0F);
            renderer.addLayer(new com.crazyalloy.revival.client.renderer.PhaseLightsLayer<>(renderer, "scrap_compactor", 3,
                    "amber", "red", "red", "amber", "amber"));
            return renderer;
        });
        event.registerEntityRenderer(ModEntities.ENERGY_PULSE.get(), c -> new ThrownItemRenderer<>(c, 1.0F, true));
        event.registerEntityRenderer(ModEntities.OGRE.get(), c -> new RevivalMobRenderer<>(c,
                new com.crazyalloy.revival.client.model.OgreModel(c.bakeLayer(ModModelLayers.OGRE)), 0.9F, "ogre", 1.0F));
        event.registerEntityRenderer(ModEntities.GINGERBREAD_MINION.get(), c -> new RevivalMobRenderer<>(c,
                new GingerbreadModel(c.bakeLayer(ModModelLayers.GINGERBREAD_MINION), GingerbreadModel.Kind.WARRIOR), 0.3F, "gingerbread_minion", 0.7F));
        event.registerEntityRenderer(ModEntities.GINGERBREAD_SHELL.get(), ThrownItemRenderer::new);
        event.registerEntityRenderer(ModEntities.COTTON_CANDY_HOOK.get(), ThrownItemRenderer::new);
        registerAero(event);
        registerCorrupted(event);
    }

    /** 1.0.0 part 6 Corrupted Sector creatures, the boss and the bolts. */
    private static void registerCorrupted(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(com.crazyalloy.revival.corrupt.CorruptEntities.PARASITIC_VIRUS.get(), c -> {
            var renderer = new RevivalMobRenderer<>(c,
                    new com.crazyalloy.revival.corrupt.client.ParasiticVirusModel(c.bakeLayer(ModModelLayers.PARASITIC_VIRUS)), 0.25F, "parasitic_virus", 1.0F);
            renderer.addLayer(new com.crazyalloy.revival.client.renderer.PhaseLightsLayer<>(renderer, "parasitic_virus", 1, "on", "stunned"));
            return renderer;
        });
        event.registerEntityRenderer(com.crazyalloy.revival.corrupt.CorruptEntities.GLITCH.get(), c -> {
            var renderer = new com.crazyalloy.revival.corrupt.client.SteadyMobRenderer<>(c,
                    new com.crazyalloy.revival.corrupt.client.GlitchModel(c.bakeLayer(ModModelLayers.GLITCH)), 0.35F, "glitch", 1.1F);
            renderer.addLayer(new com.crazyalloy.revival.client.renderer.PhaseLightsLayer<>(renderer, "glitch", 1, "normal", "charge", "strike", "stable"));
            return renderer;
        });
        event.registerEntityRenderer(com.crazyalloy.revival.corrupt.CorruptEntities.GLITCH_ECHO.get(), com.crazyalloy.revival.corrupt.client.GlitchEchoRenderer::new);
        event.registerEntityRenderer(com.crazyalloy.revival.corrupt.CorruptEntities.DUPLICATOR.get(), c -> {
            var renderer = new RevivalMobRenderer<>(c,
                    new com.crazyalloy.revival.corrupt.client.DuplicatorModel(c.bakeLayer(ModModelLayers.DUPLICATOR)), 0.45F,
                    new String[] {"duplicator", "duplicator_copy"}, 1.0F);
            renderer.addLayer(new com.crazyalloy.revival.client.renderer.PhaseLightsLayer<>(renderer, "duplicator", -1, "original", "copy"));
            return renderer;
        });
        event.registerEntityRenderer(com.crazyalloy.revival.corrupt.CorruptEntities.HUNGRY_ARCHIVE.get(), c -> {
            var renderer = new RevivalMobRenderer<>(c,
                    new com.crazyalloy.revival.corrupt.client.HungryArchiveModel(c.bakeLayer(ModModelLayers.HUNGRY_ARCHIVE)), 0.6F, "hungry_archive", 1.4F);
            renderer.addLayer(new com.crazyalloy.revival.client.renderer.PhaseLightsLayer<>(renderer, "hungry_archive", 2, "idle", "open", "charge", "exposed"));
            return renderer;
        });
        event.registerEntityRenderer(com.crazyalloy.revival.corrupt.CorruptEntities.QUARANTINE_SENTINEL.get(), c -> {
            var renderer = new RevivalMobRenderer<>(c,
                    new com.crazyalloy.revival.corrupt.client.QuarantineSentinelModel(c.bakeLayer(ModModelLayers.QUARANTINE_SENTINEL)), 0.6F, "quarantine_sentinel", 1.25F);
            renderer.addLayer(new com.crazyalloy.revival.client.renderer.PhaseLightsLayer<>(renderer, "quarantine_sentinel", 1, "amber", "amber", "red", "cyan"));
            return renderer;
        });
        event.registerEntityRenderer(com.crazyalloy.revival.corrupt.CorruptEntities.ADMINISTRATOR.get(), c -> {
            var renderer = new com.crazyalloy.revival.corrupt.client.SteadyMobRenderer<>(c,
                    new com.crazyalloy.revival.corrupt.client.AdministratorModel(c.bakeLayer(ModModelLayers.ADMINISTRATOR)), 1.2F, "administrator", 2.0F);
            renderer.addLayer(new com.crazyalloy.revival.client.renderer.PhaseLightsLayer<>(renderer, "administrator", 4,
                    "idle", "sweep", "reorganize", "summon", "combo", "off"));
            return renderer;
        });
        event.registerEntityRenderer(com.crazyalloy.revival.corrupt.CorruptEntities.DATA_BOLT.get(), c -> new ThrownItemRenderer<>(c, 1.0F, true));
        registerRoyal(event);
    }

    /** 1.0.0 part 7: the Cloud King (worn cape in the final phase), the Royal Giant and the King's cloud mass. */
    private static void registerRoyal(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(com.crazyalloy.revival.royal.RoyalEntities.CLOUD_KING.get(), c -> new com.crazyalloy.revival.royal.client.CloudKingRenderer(c,
                new com.crazyalloy.revival.client.model.CloudKingModel(c.bakeLayer(ModModelLayers.CLOUD_KING))));
        event.registerEntityRenderer(com.crazyalloy.revival.royal.RoyalEntities.ROYAL_GIANT.get(), c -> new RevivalMobRenderer<>(c,
                new com.crazyalloy.revival.client.model.RoyalGiantModel(c.bakeLayer(ModModelLayers.ROYAL_GIANT)), 0.6F, "royal_giant", 2.4F));
        event.registerEntityRenderer(com.crazyalloy.revival.royal.RoyalEntities.CLOUD_MASS.get(), c -> new ThrownItemRenderer<>(c, 3.0F, true));
    }

    /** 1.0.0 Aero Gardens creatures and the transit bubble. */
    private static void registerAero(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(com.crazyalloy.revival.aero.AeroEntities.AERO_DOLPHIN.get(), c -> new RevivalMobRenderer<>(c,
                new com.crazyalloy.revival.aero.client.AeroDolphinModel(c.bakeLayer(ModModelLayers.AERO_DOLPHIN)), 0.6F, "aero_dolphin", 1.0F));
        event.registerEntityRenderer(com.crazyalloy.revival.aero.AeroEntities.AERO_FISH.get(), c -> new RevivalMobRenderer<>(c,
                new com.crazyalloy.revival.aero.client.AeroFishModel(c.bakeLayer(ModModelLayers.AERO_FISH)), 0.15F,
                new String[] {"aero_fish_yellow", "aero_fish_blue", "aero_fish_orange", "aero_fish_white"}, 1.0F));
        event.registerEntityRenderer(com.crazyalloy.revival.aero.AeroEntities.BUBBLE_GLIDER.get(), c -> {
            var renderer = new RevivalMobRenderer<>(c,
                    new com.crazyalloy.revival.aero.client.BubbleGliderModel(c.bakeLayer(ModModelLayers.BUBBLE_GLIDER)), 0.3F, "bubble_glider", 1.0F);
            renderer.addLayer(new com.crazyalloy.revival.client.renderer.LightsLayer<>(renderer, "bubble_glider"));
            return renderer;
        });
        event.registerEntityRenderer(com.crazyalloy.revival.aero.AeroEntities.AERO_ASSISTANT.get(), c -> RevivalMobRenderer.withGlowingEyes(new RevivalMobRenderer<>(c,
                new com.crazyalloy.revival.aero.client.AeroAssistantModel(c.bakeLayer(ModModelLayers.AERO_ASSISTANT)), 0.3F, "aero_assistant", 1.0F), "aero_assistant"));
        event.registerEntityRenderer(com.crazyalloy.revival.aero.AeroEntities.TRANSIT_BUBBLE.get(), com.crazyalloy.revival.aero.client.TransitBubbleRenderer::new);
    }

    @SubscribeEvent
    static void onFluidModels(RegisterFluidModelsEvent event) {
        event.register(new FluidModel.Unbaked(new Material(CrazyAlloyRevival.id("block/melted_chocolate_still")),
                new Material(CrazyAlloyRevival.id("block/melted_chocolate_flow")), null, null), ModFluids.MELTED_CHOCOLATE, ModFluids.FLOWING_MELTED_CHOCOLATE);
        event.register(new FluidModel.Unbaked(new Material(CrazyAlloyRevival.id("block/bubbaloo_still")),
                new Material(CrazyAlloyRevival.id("block/bubbaloo_flow")), null, null), ModFluids.BUBBALOO, ModFluids.FLOWING_BUBBALOO);
        event.register(new FluidModel.Unbaked(new Material(CrazyAlloyRevival.id("block/coolant_still")),
                new Material(CrazyAlloyRevival.id("block/coolant_flow")), null, null), ModFluids.COOLANT, ModFluids.FLOWING_COOLANT);
    }

    /** Thick, coloured fog when the camera is inside a candy liquid. */
    @SubscribeEvent
    static void onClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerFluidType(thickFog(0.30F, 0.17F, 0.09F), ModFluids.MELTED_CHOCOLATE_TYPE.get());
        event.registerFluidType(thickFog(0.95F, 0.45F, 0.70F), ModFluids.BUBBALOO_TYPE.get());
        event.registerFluidType(thickFog(0.20F, 0.85F, 0.75F), ModFluids.COOLANT_TYPE.get());
        // The AK47 is held up in both hands, like a loaded crossbow.
        event.registerItem(new net.neoforged.neoforge.client.extensions.common.IClientItemExtensions() {
            @Override
            public net.minecraft.client.model.HumanoidModel.@Nullable ArmPose getArmPose(net.minecraft.world.entity.LivingEntity entity,
                                                                                    net.minecraft.world.InteractionHand hand, ItemStack stack) {
                return net.minecraft.client.model.HumanoidModel.ArmPose.CROSSBOW_HOLD;
            }
        }, com.crazyalloy.revival.registry.ModItems.AK47.get());
    }

    private static IClientFluidTypeExtensions thickFog(float r, float g, float b) {
        return new IClientFluidTypeExtensions() {
            @Override
            public void modifyFogColor(Camera camera, float partialTick, ClientLevel level, int renderDistance, float darkenWorldAmount, Vector4f fluidFogColor) {
                fluidFogColor.set(r, g, b, 1.0F);
            }

            @Override
            public void modifyFogRender(Camera camera, @Nullable FogEnvironment environment, float renderDistance, float partialTick, FogData fogData) {
                fogData.environmentalStart = 0.0F;
                fogData.environmentalEnd = 3.0F;
                fogData.renderDistanceStart = 0.0F;
                fogData.renderDistanceEnd = 3.0F;
            }
        };
    }

    @SubscribeEvent
    static void onMenuScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.CHOCOLATE_FACTORY.get(), ChocolateFactoryScreen::new);
        event.register(ModMenus.ICE_CREAM_MACHINE.get(), IceCreamMachineScreen::new);
        event.register(ModMenus.MINERAL_CONVERTER.get(), com.crazyalloy.revival.client.screen.MineralConverterScreen::new);
        event.register(ModMenus.WIZARD_TRADING.get(), com.crazyalloy.revival.client.screen.WizardTradingScreen::new);
        event.register(ModMenus.WIZARD_STAFF.get(), com.crazyalloy.revival.client.screen.StaffScreen::new);
        event.register(ModMenus.ALLOY_TABLE.get(), com.crazyalloy.revival.client.screen.AlloyTableScreen::new);
    }

    /** The Alloy Table recipes sent by the server (requested in CommonEvents), for the screen's recipe guide. */
    @SubscribeEvent
    static void onRecipesReceived(net.neoforged.neoforge.client.event.RecipesReceivedEvent event) {
        com.crazyalloy.revival.client.AlloyTableRecipes.received(event.getRecipeMap());
    }

    @SubscribeEvent
    static void onLoggingOut(net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingOut event) {
        com.crazyalloy.revival.client.AlloyTableRecipes.clear();
    }

    /**
     * Adds a short gray description line to every Crazy Alloy item that has a "&lt;key&gt;.desc" translation
     * (optionally followed by ".desc.2" and ".desc.3").
     * Keeps item classes free of client code.
     */
    @SubscribeEvent
    static void onTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        var id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (!CrazyAlloyRevival.MOD_ID.equals(id.getNamespace())) {
            return;
        }
        String base = stack.getItem().getDescriptionId() + ".desc";
        int line = 1;
        for (String key : new String[] {base, base + ".2", base + ".3"}) {
            if (!Language.getInstance().has(key)) {
                break;
            }
            event.getToolTip().add(Math.min(line++, event.getToolTip().size()), Component.translatable(key).withStyle(ChatFormatting.GRAY));
        }
    }
}
