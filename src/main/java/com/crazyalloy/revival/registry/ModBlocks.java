package com.crazyalloy.revival.registry;

import com.crazyalloy.revival.CrazyAlloyRevival;
import com.crazyalloy.revival.block.BubbalooBlock;
import com.crazyalloy.revival.block.ChocolateFactoryBlock;
import com.crazyalloy.revival.block.IceCreamDragonEggBlock;
import com.crazyalloy.revival.block.IceCreamMachineBlock;
import com.crazyalloy.revival.block.IceCreamPortalBlock;
import com.crazyalloy.revival.block.InfestedJellyBeanBlock;
import com.crazyalloy.revival.block.JellyBeanBlock;
import com.crazyalloy.revival.block.LicoricePlantBlock;
import com.crazyalloy.revival.block.MineralConverterBlock;
import com.crazyalloy.revival.block.OrangeJellyBeanBlock;
import com.crazyalloy.revival.block.RedJellyBeanBlock;
import com.crazyalloy.revival.block.YellowJellyBeanBlock;

import com.crazyalloy.revival.worldgen.ModTreeGrowers;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.UntintedParticleLeavesBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(CrazyAlloyRevival.MOD_ID);

    // --- Sweet Forest ground -------------------------------------------------------------
    public static final DeferredBlock<Block> CHOCOLATE_SOIL = BLOCKS.registerSimpleBlock("chocolate_soil",
            p -> p.mapColor(MapColor.COLOR_BROWN).strength(0.5F).sound(SoundType.ROOTED_DIRT));
    public static final DeferredBlock<Block> CHOCOLATE_GRASS_BLOCK = BLOCKS.registerSimpleBlock("chocolate_grass_block",
            p -> p.mapColor(MapColor.COLOR_PINK).strength(0.6F).sound(SoundType.GRASS));

    // --- Chocolate building family ------------------------------------------------------
    private static BlockBehaviour.Properties chocolateStone(BlockBehaviour.Properties p) {
        return p.mapColor(MapColor.COLOR_BROWN).instrument(NoteBlockInstrument.BASEDRUM)
                .requiresCorrectToolForDrops().strength(1.5F, 6.0F).sound(SoundType.MUD_BRICKS);
    }

    public static final DeferredBlock<Block> CHOCOLATE_BLOCK = BLOCKS.registerSimpleBlock("chocolate_block", ModBlocks::chocolateStone);
    public static final DeferredBlock<Block> CHOCOLATE_BRICKS = BLOCKS.registerSimpleBlock("chocolate_bricks", ModBlocks::chocolateStone);
    public static final DeferredBlock<StairBlock> CHOCOLATE_BRICK_STAIRS = BLOCKS.registerBlock("chocolate_brick_stairs",
            p -> new StairBlock(CHOCOLATE_BRICKS.get().defaultBlockState(), p), ModBlocks::chocolateStone);
    public static final DeferredBlock<SlabBlock> CHOCOLATE_BRICK_SLAB = BLOCKS.registerBlock("chocolate_brick_slab",
            SlabBlock::new, ModBlocks::chocolateStone);
    public static final DeferredBlock<WallBlock> CHOCOLATE_BRICK_WALL = BLOCKS.registerBlock("chocolate_brick_wall",
            WallBlock::new, p -> chocolateStone(p).forceSolidOn());
    public static final DeferredBlock<Block> CHISELED_CHOCOLATE_BRICKS = BLOCKS.registerSimpleBlock("chiseled_chocolate_bricks", ModBlocks::chocolateStone);

    // --- Sweetwood trees ----------------------------------------------------------------
    public static final DeferredBlock<RotatedPillarBlock> SWEETWOOD_LOG = BLOCKS.registerBlock("sweetwood_log",
            RotatedPillarBlock::new,
            p -> p.mapColor(MapColor.TERRACOTTA_WHITE).instrument(NoteBlockInstrument.BASS).strength(2.0F).sound(SoundType.CHERRY_WOOD).ignitedByLava());
    public static final DeferredBlock<Block> SWEETWOOD_PLANKS = BLOCKS.registerSimpleBlock("sweetwood_planks",
            p -> p.mapColor(MapColor.TERRACOTTA_WHITE).instrument(NoteBlockInstrument.BASS).strength(2.0F, 3.0F).sound(SoundType.CHERRY_WOOD).ignitedByLava());
    public static final DeferredBlock<UntintedParticleLeavesBlock> COTTON_CANDY_LEAVES = BLOCKS.registerBlock("cotton_candy_leaves",
            p -> new UntintedParticleLeavesBlock(0.02F, ParticleTypes.CHERRY_LEAVES, p),
            p -> p.mapColor(MapColor.COLOR_PINK).strength(0.2F).randomTicks().sound(SoundType.WOOL).noOcclusion()
                    .isSuffocating((s, l, pos) -> false).isViewBlocking((s, l, pos) -> false)
                    .isRedstoneConductor((s, l, pos) -> false).ignitedByLava().pushReaction(PushReaction.DESTROY));
    public static final DeferredBlock<SaplingBlock> SWEETWOOD_SAPLING = BLOCKS.registerBlock("sweetwood_sapling",
            p -> new SaplingBlock(ModTreeGrowers.SWEETWOOD, p),
            p -> p.mapColor(MapColor.COLOR_PINK).noCollision().randomTicks().instabreak().sound(SoundType.CHERRY_SAPLING).pushReaction(PushReaction.DESTROY));

    private static BlockBehaviour.Properties candyWood(BlockBehaviour.Properties p) {
        return p.mapColor(MapColor.TERRACOTTA_WHITE).instrument(NoteBlockInstrument.BASS).strength(2.0F, 3.0F).sound(SoundType.CHERRY_WOOD).ignitedByLava();
    }

    // Candy wood set. It reuses the cherry block set and wood type for its sounds, so no new types are registered.
    public static final DeferredBlock<StairBlock> SWEETWOOD_STAIRS = BLOCKS.registerBlock("sweetwood_stairs",
            p -> new StairBlock(SWEETWOOD_PLANKS.get().defaultBlockState(), p), ModBlocks::candyWood);
    public static final DeferredBlock<SlabBlock> SWEETWOOD_SLAB = BLOCKS.registerBlock("sweetwood_slab", SlabBlock::new, ModBlocks::candyWood);
    public static final DeferredBlock<FenceBlock> SWEETWOOD_FENCE = BLOCKS.registerBlock("sweetwood_fence", FenceBlock::new, ModBlocks::candyWood);
    public static final DeferredBlock<FenceGateBlock> SWEETWOOD_FENCE_GATE = BLOCKS.registerBlock("sweetwood_fence_gate",
            p -> new FenceGateBlock(WoodType.CHERRY, p), p -> candyWood(p).forceSolidOn());
    public static final DeferredBlock<DoorBlock> SWEETWOOD_DOOR = BLOCKS.registerBlock("sweetwood_door",
            p -> new DoorBlock(BlockSetType.CHERRY, p), p -> candyWood(p).strength(3.0F).noOcclusion().pushReaction(PushReaction.DESTROY));
    public static final DeferredBlock<ButtonBlock> SWEETWOOD_BUTTON = BLOCKS.registerBlock("sweetwood_button",
            p -> new ButtonBlock(BlockSetType.CHERRY, 30, p), p -> p.noCollision().strength(0.5F).pushReaction(PushReaction.DESTROY));
    public static final DeferredBlock<PressurePlateBlock> SWEETWOOD_PRESSURE_PLATE = BLOCKS.registerBlock("sweetwood_pressure_plate",
            p -> new PressurePlateBlock(BlockSetType.CHERRY, p),
            p -> p.mapColor(MapColor.TERRACOTTA_WHITE).forceSolidOn().instrument(NoteBlockInstrument.BASS).noCollision().strength(0.5F).ignitedByLava().pushReaction(PushReaction.DESTROY));

    // --- Gingerbread ---------------------------------------------------------------------
    private static BlockBehaviour.Properties gingerbread(BlockBehaviour.Properties p) {
        return p.mapColor(MapColor.COLOR_ORANGE).instrument(NoteBlockInstrument.BASS).strength(1.2F, 3.0F).sound(SoundType.PACKED_MUD);
    }

    public static final DeferredBlock<Block> GINGERBREAD_BLOCK = BLOCKS.registerSimpleBlock("gingerbread_block", ModBlocks::gingerbread);
    public static final DeferredBlock<Block> FROSTED_GINGERBREAD_BLOCK = BLOCKS.registerSimpleBlock("frosted_gingerbread_block", ModBlocks::gingerbread);
    public static final DeferredBlock<StairBlock> GINGERBREAD_STAIRS = BLOCKS.registerBlock("gingerbread_stairs",
            p -> new StairBlock(GINGERBREAD_BLOCK.get().defaultBlockState(), p), ModBlocks::gingerbread);
    public static final DeferredBlock<SlabBlock> GINGERBREAD_SLAB = BLOCKS.registerBlock("gingerbread_slab", SlabBlock::new, ModBlocks::gingerbread);

    // --- Vegetation ----------------------------------------------------------------------
    public static final DeferredBlock<FlowerBlock> LOLLIPOP_FLOWER = BLOCKS.registerBlock("lollipop_flower",
            p -> new FlowerBlock(MobEffects.SPEED, 6.0F, p),
            p -> p.mapColor(MapColor.COLOR_RED).noCollision().instabreak().sound(SoundType.GRASS)
                    .offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.DESTROY));

    public static final DeferredBlock<LicoricePlantBlock> RED_LICORICE_PLANT = BLOCKS.registerBlock("red_licorice_plant",
            LicoricePlantBlock::new,
            p -> p.mapColor(MapColor.COLOR_MAGENTA).noCollision().instabreak().sound(SoundType.SWEET_BERRY_BUSH)
                    .offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.DESTROY));

    // --- Liquids -------------------------------------------------------------------------
    public static final DeferredBlock<LiquidBlock> MELTED_CHOCOLATE = BLOCKS.registerBlock("melted_chocolate",
            p -> new LiquidBlock(ModFluids.MELTED_CHOCOLATE.get(), p),
            p -> p.mapColor(MapColor.COLOR_BROWN).replaceable().noCollision().strength(100.0F).pushReaction(PushReaction.DESTROY).noLootTable().liquid().sound(SoundType.EMPTY));
    public static final DeferredBlock<BubbalooBlock> BUBBALOO = BLOCKS.registerBlock("bubbaloo",
            p -> new BubbalooBlock(ModFluids.BUBBALOO.get(), p),
            p -> p.mapColor(MapColor.COLOR_PINK).replaceable().noCollision().strength(100.0F).lightLevel(s -> 8).pushReaction(PushReaction.DESTROY).noLootTable().liquid().sound(SoundType.EMPTY));

    // --- Jelly Bean Fields -----------------------------------------------------------------
    private static BlockBehaviour.Properties jelly(BlockBehaviour.Properties p, MapColor color) {
        return p.mapColor(color).strength(0.8F).sound(SoundType.SLIME_BLOCK)
                .speedFactor(JellyBeanBlock.SPEED_FACTOR).jumpFactor(JellyBeanBlock.JUMP_FACTOR);
    }

    public static final DeferredBlock<JellyBeanBlock> GREEN_JELLY_BEAN_BLOCK = BLOCKS.registerBlock("green_jelly_bean_block",
            JellyBeanBlock::new, p -> jelly(p, MapColor.COLOR_LIGHT_GREEN));
    public static final DeferredBlock<YellowJellyBeanBlock> YELLOW_JELLY_BEAN_BLOCK = BLOCKS.registerBlock("yellow_jelly_bean_block",
            YellowJellyBeanBlock::new, p -> jelly(p, MapColor.COLOR_YELLOW));
    public static final DeferredBlock<RedJellyBeanBlock> RED_JELLY_BEAN_BLOCK = BLOCKS.registerBlock("red_jelly_bean_block",
            RedJellyBeanBlock::new, p -> jelly(p, MapColor.COLOR_RED));
    public static final DeferredBlock<OrangeJellyBeanBlock> ORANGE_JELLY_BEAN_BLOCK = BLOCKS.registerBlock("orange_jelly_bean_block",
            OrangeJellyBeanBlock::new, p -> jelly(p, MapColor.COLOR_ORANGE));
    public static final DeferredBlock<JellyBeanBlock> PURPLE_JELLY_BEAN_BLOCK = BLOCKS.registerBlock("purple_jelly_bean_block",
            JellyBeanBlock::new, p -> jelly(p, MapColor.COLOR_PURPLE));
    public static final DeferredBlock<InfestedJellyBeanBlock> INFESTED_PURPLE_JELLY_BEAN_BLOCK = BLOCKS.registerBlock("infested_purple_jelly_bean_block",
            InfestedJellyBeanBlock::new, p -> jelly(p, MapColor.COLOR_PURPLE));

    // --- Tourmaline ----------------------------------------------------------------------
    public static final DeferredBlock<DropExperienceBlock> TOURMALINE_ORE = BLOCKS.registerBlock("tourmaline_ore",
            p -> new DropExperienceBlock(UniformInt.of(2, 5), p),
            p -> p.mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(3.0F, 3.0F));
    public static final DeferredBlock<DropExperienceBlock> DEEPSLATE_TOURMALINE_ORE = BLOCKS.registerBlock("deepslate_tourmaline_ore",
            p -> new DropExperienceBlock(UniformInt.of(2, 5), p),
            p -> p.mapColor(MapColor.DEEPSLATE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(4.5F, 3.0F).sound(SoundType.DEEPSLATE));
    public static final DeferredBlock<Block> TOURMALINE_BLOCK = BLOCKS.registerSimpleBlock("tourmaline_block",
            p -> p.mapColor(MapColor.COLOR_MAGENTA).instrument(NoteBlockInstrument.BELL).requiresCorrectToolForDrops().strength(5.0F, 6.0F).sound(SoundType.AMETHYST));

    // --- Alloy System (0.8.0): the ores and the Alloy Table ---------------------------------
    // Cobalt, Chromite and Lead: the conventional metals (stone-tier like iron). Jade: a special material that, like
    // Tourmaline, only the Alloy Picker can mine (block tag crazyalloy_revival:needs_alloy_tool).
    public static final DeferredBlock<DropExperienceBlock> COBALT_ORE = ore("cobalt_ore", 0, 0, false);
    public static final DeferredBlock<DropExperienceBlock> DEEPSLATE_COBALT_ORE = ore("deepslate_cobalt_ore", 0, 0, true);
    public static final DeferredBlock<DropExperienceBlock> CHROMITE_ORE = ore("chromite_ore", 1, 3, false);
    public static final DeferredBlock<DropExperienceBlock> DEEPSLATE_CHROMITE_ORE = ore("deepslate_chromite_ore", 1, 3, true);
    public static final DeferredBlock<DropExperienceBlock> LEAD_ORE = ore("lead_ore", 0, 0, false);
    public static final DeferredBlock<DropExperienceBlock> DEEPSLATE_LEAD_ORE = ore("deepslate_lead_ore", 0, 0, true);
    public static final DeferredBlock<DropExperienceBlock> JADE_ORE = ore("jade_ore", 3, 7, false);
    public static final DeferredBlock<DropExperienceBlock> DEEPSLATE_JADE_ORE = ore("deepslate_jade_ore", 3, 7, true);
    /** The Alloy Table: a dark square top on four legs; opens the 7x7 alloy crafting grid. */
    public static final DeferredBlock<com.crazyalloy.revival.block.AlloyTableBlock> ALLOY_TABLE = BLOCKS.registerBlock("alloy_table",
            com.crazyalloy.revival.block.AlloyTableBlock::new,
            p -> p.mapColor(MapColor.COLOR_BLACK).instrument(NoteBlockInstrument.BASEDRUM).strength(3.0F, 6.0F).sound(SoundType.DEEPSLATE_TILES).noOcclusion());

    private static DeferredBlock<DropExperienceBlock> ore(String name, int minXp, int maxXp, boolean deepslate) {
        return BLOCKS.registerBlock(name, p -> new DropExperienceBlock(UniformInt.of(minXp, maxXp), p), p -> deepslate
                ? p.mapColor(MapColor.DEEPSLATE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(4.5F, 3.0F).sound(SoundType.DEEPSLATE)
                : p.mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(3.0F, 3.0F));
    }

    // --- Machines ------------------------------------------------------------------------
    public static final DeferredBlock<ChocolateFactoryBlock> CHOCOLATE_FACTORY = BLOCKS.registerBlock("chocolate_factory",
            ChocolateFactoryBlock::new,
            p -> p.mapColor(MapColor.COLOR_BROWN).requiresCorrectToolForDrops().strength(3.5F).sound(SoundType.METAL)
                    .lightLevel(state -> state.getValue(ChocolateFactoryBlock.LIT) ? 9 : 0));

    public static final DeferredBlock<IceCreamMachineBlock> ICE_CREAM_MACHINE = BLOCKS.registerBlock("ice_cream_machine",
            IceCreamMachineBlock::new,
            p -> p.mapColor(MapColor.QUARTZ).requiresCorrectToolForDrops().strength(3.0F).sound(SoundType.METAL).noOcclusion());

    // --- Candy Cave (stage 5) ------------------------------------------------------------
    private static BlockBehaviour.Properties candyRock(BlockBehaviour.Properties p, MapColor color) {
        return p.mapColor(color).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.5F, 6.0F).sound(SoundType.CALCITE);
    }

    public static final DeferredBlock<Block> PINK_CANDY_ROCK = BLOCKS.registerSimpleBlock("pink_candy_rock", p -> candyRock(p, MapColor.COLOR_PINK));
    public static final DeferredBlock<Block> PURPLE_CANDY_ROCK = BLOCKS.registerSimpleBlock("purple_candy_rock", p -> candyRock(p, MapColor.COLOR_PURPLE));
    /** Small sugar crystals on cave floors, walls and ceilings (revival proposal): a faint light in the dark. */
    public static final DeferredBlock<AmethystClusterBlock> SUGAR_CRYSTAL = BLOCKS.registerBlock("sugar_crystal",
            p -> new AmethystClusterBlock(5.0F, 6.0F, p),
            p -> p.mapColor(MapColor.COLOR_PINK).forceSolidOn().noOcclusion().sound(SoundType.AMETHYST_CLUSTER).strength(1.0F)
                    .lightLevel(state -> 4).pushReaction(PushReaction.DESTROY));

    // --- Ice Cream Dimension (stage 6) ---------------------------------------------------
    /** Solid scoops of ice cream: the ground of the Ice Cream Dimension and, in chocolate, the frame of its portal. */
    private static BlockBehaviour.Properties iceCream(BlockBehaviour.Properties p, MapColor color) {
        return p.mapColor(color).strength(0.8F).sound(SoundType.SNOW).instrument(NoteBlockInstrument.FLUTE);
    }

    public static final DeferredBlock<Block> VANILLA_ICE_CREAM_BLOCK = BLOCKS.registerSimpleBlock("vanilla_ice_cream_block", p -> iceCream(p, MapColor.TERRACOTTA_WHITE));
    public static final DeferredBlock<Block> CHOCOLATE_ICE_CREAM_BLOCK = BLOCKS.registerSimpleBlock("chocolate_ice_cream_block", p -> iceCream(p, MapColor.COLOR_BROWN));
    public static final DeferredBlock<Block> STRAWBERRY_ICE_CREAM_BLOCK = BLOCKS.registerSimpleBlock("strawberry_ice_cream_block", p -> iceCream(p, MapColor.COLOR_PINK));
    public static final DeferredBlock<Block> MINT_ICE_CREAM_BLOCK = BLOCKS.registerSimpleBlock("mint_ice_cream_block", p -> iceCream(p, MapColor.COLOR_LIGHT_GREEN));
    public static final DeferredBlock<IceCreamPortalBlock> ICE_CREAM_PORTAL = BLOCKS.registerBlock("ice_cream_portal", IceCreamPortalBlock::new,
            p -> p.noCollision().randomTicks().strength(-1.0F).sound(SoundType.GLASS).lightLevel(s -> 11).pushReaction(PushReaction.BLOCK).noLootTable());
    public static final DeferredBlock<IceCreamDragonEggBlock> ICE_CREAM_DRAGON_EGG = BLOCKS.registerBlock("ice_cream_dragon_egg", IceCreamDragonEggBlock::new,
            p -> p.mapColor(MapColor.COLOR_PINK).strength(3.0F, 9.0F).sound(SoundType.CALCITE).lightLevel(s -> 3).noOcclusion().pushReaction(PushReaction.BLOCK));

    // --- The Bank (stage 7, Overworld) ---------------------------------------------------------
    public static final DeferredBlock<MineralConverterBlock> MINERAL_CONVERTER = BLOCKS.registerBlock("mineral_converter", MineralConverterBlock::new,
            p -> p.mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(3.5F, 6.0F).sound(SoundType.METAL));

    // --- Mystic Grove (stage 8, enchanted tab) ---------------------------------------------------
    public static final DeferredBlock<Block> MYSTIC_DIRT = BLOCKS.registerSimpleBlock("mystic_dirt",
            p -> p.mapColor(MapColor.COLOR_CYAN).strength(0.5F).sound(SoundType.ROOTED_DIRT));
    public static final DeferredBlock<Block> MYSTIC_GRASS_BLOCK = BLOCKS.registerSimpleBlock("mystic_grass_block",
            p -> p.mapColor(MapColor.WARPED_WART_BLOCK).strength(0.6F).sound(SoundType.GRASS));
    public static final DeferredBlock<RotatedPillarBlock> MYSTIC_LOG = BLOCKS.registerBlock("mystic_log",
            RotatedPillarBlock::new,
            p -> p.mapColor(MapColor.TERRACOTTA_CYAN).instrument(NoteBlockInstrument.BASS).strength(2.0F).sound(SoundType.WOOD).ignitedByLava());
    public static final DeferredBlock<Block> MYSTIC_PLANKS = BLOCKS.registerSimpleBlock("mystic_planks", ModBlocks::mysticWood);
    /** Dark teal leaves; now and then a spore drifts down from them. */
    public static final DeferredBlock<UntintedParticleLeavesBlock> MYSTIC_LEAVES = BLOCKS.registerBlock("mystic_leaves",
            p -> new UntintedParticleLeavesBlock(0.01F, ParticleTypes.SPORE_BLOSSOM_AIR, p),
            p -> p.mapColor(MapColor.COLOR_CYAN).strength(0.2F).randomTicks().sound(SoundType.AZALEA_LEAVES).noOcclusion()
                    .isSuffocating((s, l, pos) -> false).isViewBlocking((s, l, pos) -> false)
                    .isRedstoneConductor((s, l, pos) -> false).ignitedByLava().pushReaction(PushReaction.DESTROY));
    /** Revival addition: one sapling grows a tall mystic tree; four in a square grow a giant one. */
    public static final DeferredBlock<SaplingBlock> MYSTIC_SAPLING = BLOCKS.registerBlock("mystic_sapling",
            p -> new SaplingBlock(ModTreeGrowers.MYSTIC, p),
            p -> p.mapColor(MapColor.COLOR_CYAN).noCollision().randomTicks().instabreak().sound(SoundType.GRASS).pushReaction(PushReaction.DESTROY));

    /** Small mushrooms of the Mystic Grove floor (see MysticMushroomBlock). */
    public static final DeferredBlock<com.crazyalloy.revival.block.MysticMushroomBlock> PURPLE_MUSHROOM = BLOCKS.registerBlock("purple_mushroom",
            com.crazyalloy.revival.block.MysticMushroomBlock::new,
            p -> p.mapColor(MapColor.COLOR_PURPLE).noCollision().instabreak().sound(SoundType.GRASS).pushReaction(PushReaction.DESTROY).offsetType(BlockBehaviour.OffsetType.XZ));
    public static final DeferredBlock<com.crazyalloy.revival.block.MysticMushroomBlock> BLUE_MUSHROOM = BLOCKS.registerBlock("blue_mushroom",
            com.crazyalloy.revival.block.MysticMushroomBlock::new,
            p -> p.mapColor(MapColor.COLOR_BLUE).noCollision().instabreak().sound(SoundType.GRASS).pushReaction(PushReaction.DESTROY).offsetType(BlockBehaviour.OffsetType.XZ));

    // --- 0.9.0: the Cloud Dimension and the Giant Beanstalk ------------------------------------------
    /** The soft white ground of the Cloud Dimension; cushions falls (see CloudBlock). */
    public static final DeferredBlock<com.crazyalloy.revival.block.CloudBlock> CLOUD_BLOCK = BLOCKS.registerBlock("cloud_block",
            com.crazyalloy.revival.block.CloudBlock::new,
            p -> p.mapColor(MapColor.SNOW).strength(0.4F).sound(SoundType.WOOL).instrument(NoteBlockInstrument.GUITAR));
    /** The planted Mysterious Bean: a small green sprout (its item is the bean itself). */
    public static final DeferredBlock<com.crazyalloy.revival.block.MysteriousBeanBlock> MYSTERIOUS_BEAN = BLOCKS.registerBlock("mysterious_bean",
            com.crazyalloy.revival.block.MysteriousBeanBlock::new,
            p -> p.mapColor(MapColor.PLANT).noCollision().instabreak().sound(SoundType.GRASS).pushReaction(PushReaction.DESTROY));
    private static BlockBehaviour.Properties beanstalk(BlockBehaviour.Properties p) {
        return p.mapColor(MapColor.COLOR_LIGHT_GREEN).instrument(NoteBlockInstrument.BASS).strength(1.5F).sound(SoundType.BAMBOO_WOOD);
    }
    /** The lime-green stalk of the Giant Beanstalk; the tops of the blocks show concentric rings. */
    public static final DeferredBlock<RotatedPillarBlock> GIANT_BEANSTALK = BLOCKS.registerBlock("giant_beanstalk",
            RotatedPillarBlock::new, ModBlocks::beanstalk);
    /** The root of a beanstalk, where the bean was: it grows the beanstalk segment by segment. */
    public static final DeferredBlock<com.crazyalloy.revival.block.GiantBeanstalkRootBlock> GIANT_BEANSTALK_ROOT = BLOCKS.registerBlock("giant_beanstalk_root",
            com.crazyalloy.revival.block.GiantBeanstalkRootBlock::new, ModBlocks::beanstalk);
    /** The big flat leaves of the beanstalk, half a block thick: its spiral staircase. */
    public static final DeferredBlock<SlabBlock> BEANSTALK_LEAF = BLOCKS.registerBlock("beanstalk_leaf", SlabBlock::new,
            p -> p.mapColor(MapColor.PLANT).strength(0.8F).sound(SoundType.AZALEA_LEAVES).ignitedByLava());
    /** The glowing pad that leads to the Cloud Dimension and back (see CloudTeleportBlock). */
    public static final DeferredBlock<com.crazyalloy.revival.block.CloudTeleportBlock> CLOUD_TELEPORT = BLOCKS.registerBlock("cloud_teleport",
            com.crazyalloy.revival.block.CloudTeleportBlock::new,
            p -> p.mapColor(MapColor.COLOR_LIGHT_BLUE).noCollision().strength(-1.0F, 3600000.0F).lightLevel(s -> 12)
                    .sound(SoundType.AMETHYST).noLootTable().pushReaction(PushReaction.BLOCK));

    /** 0.9.0 part 2: the base of an updraft (see UpdraftBlock). */
    public static final DeferredBlock<com.crazyalloy.revival.block.UpdraftBlock> UPDRAFT_VENT = BLOCKS.registerBlock("updraft_vent",
            com.crazyalloy.revival.block.UpdraftBlock::new,
            p -> p.mapColor(MapColor.SNOW).strength(0.6F).sound(SoundType.WOOL).lightLevel(s -> 4));
    /** Dark storm cloud of the Charged Cloud regions. */
    public static final DeferredBlock<com.crazyalloy.revival.block.ChargedCloudBlock> CHARGED_CLOUD = BLOCKS.registerBlock("charged_cloud",
            com.crazyalloy.revival.block.ChargedCloudBlock::new,
            p -> p.mapColor(MapColor.COLOR_GRAY).strength(0.5F).sound(SoundType.WOOL).instrument(NoteBlockInstrument.GUITAR));
    /** Where a Charged Cloud strikes, after a visible charge (see StormNodeBlock). */
    public static final DeferredBlock<com.crazyalloy.revival.block.StormNodeBlock> STORM_NODE = BLOCKS.registerBlock("storm_node",
            com.crazyalloy.revival.block.StormNodeBlock::new,
            p -> p.mapColor(MapColor.COLOR_PURPLE).strength(1.0F).sound(SoundType.WOOL)
                    .lightLevel(s -> 3 + 4 * s.getValue(com.crazyalloy.revival.block.StormNodeBlock.CHARGE)));
    /** Padded block woven from Cloud Fiber: takes 90% of the fall damage away. */
    public static final DeferredBlock<com.crazyalloy.revival.block.CloudCushionBlock> CLOUD_CUSHION = BLOCKS.registerBlock("cloud_cushion",
            com.crazyalloy.revival.block.CloudCushionBlock::new,
            p -> p.mapColor(MapColor.SNOW).strength(0.8F).sound(SoundType.WOOL).ignitedByLava());
    /** Thick, soft rug of Cloud Fiber. */
    public static final DeferredBlock<net.minecraft.world.level.block.CarpetBlock> CLOUD_CARPET = BLOCKS.registerBlock("cloud_carpet",
            net.minecraft.world.level.block.CarpetBlock::new,
            p -> p.mapColor(MapColor.SNOW).strength(0.1F).sound(SoundType.WOOL).ignitedByLava());
    /** Condenses vapour into water (see CloudCondenserBlock). */
    public static final DeferredBlock<com.crazyalloy.revival.block.CloudCondenserBlock> CLOUD_CONDENSER = BLOCKS.registerBlock("cloud_condenser",
            com.crazyalloy.revival.block.CloudCondenserBlock::new,
            p -> p.mapColor(MapColor.METAL).strength(3.5F).sound(SoundType.METAL).requiresCorrectToolForDrops().noOcclusion());

    private static BlockBehaviour.Properties mysticWood(BlockBehaviour.Properties p) {
        return p.mapColor(MapColor.TERRACOTTA_CYAN).instrument(NoteBlockInstrument.BASS).strength(2.0F, 3.0F).sound(SoundType.WOOD).ignitedByLava();
    }

    // Mystic wood set. It reuses the dark oak block set and wood type for its sounds, so no new types are registered.
    public static final DeferredBlock<StairBlock> MYSTIC_STAIRS = BLOCKS.registerBlock("mystic_stairs",
            p -> new StairBlock(MYSTIC_PLANKS.get().defaultBlockState(), p), ModBlocks::mysticWood);
    public static final DeferredBlock<SlabBlock> MYSTIC_SLAB = BLOCKS.registerBlock("mystic_slab", SlabBlock::new, ModBlocks::mysticWood);
    public static final DeferredBlock<FenceBlock> MYSTIC_FENCE = BLOCKS.registerBlock("mystic_fence", FenceBlock::new, ModBlocks::mysticWood);
    public static final DeferredBlock<FenceGateBlock> MYSTIC_FENCE_GATE = BLOCKS.registerBlock("mystic_fence_gate",
            p -> new FenceGateBlock(WoodType.DARK_OAK, p), p -> mysticWood(p).forceSolidOn());
    public static final DeferredBlock<DoorBlock> MYSTIC_DOOR = BLOCKS.registerBlock("mystic_door",
            p -> new DoorBlock(BlockSetType.DARK_OAK, p), p -> mysticWood(p).strength(3.0F).noOcclusion().pushReaction(PushReaction.DESTROY));
    public static final DeferredBlock<ButtonBlock> MYSTIC_BUTTON = BLOCKS.registerBlock("mystic_button",
            p -> new ButtonBlock(BlockSetType.DARK_OAK, 30, p), p -> p.noCollision().strength(0.5F).pushReaction(PushReaction.DESTROY));
    public static final DeferredBlock<PressurePlateBlock> MYSTIC_PRESSURE_PLATE = BLOCKS.registerBlock("mystic_pressure_plate",
            p -> new PressurePlateBlock(BlockSetType.DARK_OAK, p),
            p -> p.mapColor(MapColor.TERRACOTTA_CYAN).forceSolidOn().instrument(NoteBlockInstrument.BASS).noCollision().strength(0.5F).ignitedByLava().pushReaction(PushReaction.DESTROY));

    // --- Techville (1.0.0, Tech tab) ----------------------------------------------------------
    private static BlockBehaviour.Properties concrete(BlockBehaviour.Properties p) {
        return p.mapColor(MapColor.QUARTZ).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.8F, 6.0F);
    }

    private static BlockBehaviour.Properties metal(BlockBehaviour.Properties p) {
        return p.mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(3.0F, 6.0F).sound(SoundType.METAL);
    }

    public static final DeferredBlock<Block> TECHVILLE_CONCRETE = BLOCKS.registerSimpleBlock("techville_concrete", ModBlocks::concrete);
    public static final DeferredBlock<Block> CRACKED_TECHVILLE_CONCRETE = BLOCKS.registerSimpleBlock("cracked_techville_concrete", ModBlocks::concrete);
    public static final DeferredBlock<Block> METAL_FLOOR = BLOCKS.registerSimpleBlock("metal_floor", ModBlocks::metal);
    public static final DeferredBlock<Block> RUSTY_METAL_FLOOR = BLOCKS.registerSimpleBlock("rusty_metal_floor", p -> metal(p).mapColor(MapColor.TERRACOTTA_ORANGE));
    public static final DeferredBlock<Block> ASPHALT = BLOCKS.registerSimpleBlock("asphalt",
            p -> p.mapColor(MapColor.COLOR_GRAY).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.5F, 6.0F));
    /** Asphalt with a dashed line along its axis (x or z: the road direction). */
    public static final DeferredBlock<RotatedPillarBlock> ASPHALT_LINE = BLOCKS.registerBlock("asphalt_line", RotatedPillarBlock::new,
            p -> p.mapColor(MapColor.COLOR_GRAY).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.5F, 6.0F));
    public static final DeferredBlock<Block> HAZARD_FLOOR = BLOCKS.registerSimpleBlock("hazard_floor", p -> metal(p).mapColor(MapColor.COLOR_YELLOW));
    public static final DeferredBlock<net.minecraft.world.level.block.TransparentBlock> TECH_GLASS = BLOCKS.registerBlock("tech_glass",
            net.minecraft.world.level.block.TransparentBlock::new,
            p -> p.mapColor(MapColor.COLOR_LIGHT_BLUE).strength(0.6F).sound(SoundType.GLASS).noOcclusion()
                    .isValidSpawn((s, l, pos, t) -> false).isRedstoneConductor((s, l, pos) -> false).isSuffocating((s, l, pos) -> false).isViewBlocking((s, l, pos) -> false));
    /** Heap of discarded electronics: the Scrap Crabs' home ground; drops Scrap Metal. */
    public static final DeferredBlock<Block> SCRAP_PILE = BLOCKS.registerSimpleBlock("scrap_pile",
            p -> p.mapColor(MapColor.COLOR_GRAY).strength(1.0F, 2.0F).sound(SoundType.METAL));
    /** A tree trunk grown round old cables (Cable Growth). */
    public static final DeferredBlock<RotatedPillarBlock> WIRED_LOG = BLOCKS.registerBlock("wired_log", RotatedPillarBlock::new,
            p -> p.mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(2.0F).sound(SoundType.WOOD).ignitedByLava());
    /** Loose cables hanging from branches and ledges. */
    public static final DeferredBlock<net.minecraft.world.level.block.HangingRootsBlock> HANGING_CABLES = BLOCKS.registerBlock("hanging_cables",
            net.minecraft.world.level.block.HangingRootsBlock::new,
            p -> p.mapColor(MapColor.COLOR_BLACK).replaceable().noCollision().instabreak().sound(SoundType.HANGING_ROOTS)
                    .offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.DESTROY));
    /** Cyan bell flower of the robots' gardens; it glows faintly. */
    public static final DeferredBlock<FlowerBlock> SIGNAL_FLOWER = BLOCKS.registerBlock("signal_flower",
            p -> new FlowerBlock(MobEffects.NIGHT_VISION, 5.0F, p),
            p -> p.mapColor(MapColor.COLOR_CYAN).noCollision().instabreak().sound(SoundType.GRASS).lightLevel(s -> 5)
                    .offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.DESTROY));
    public static final DeferredBlock<SaplingBlock> WIRED_SAPLING = BLOCKS.registerBlock("wired_sapling",
            p -> new SaplingBlock(ModTreeGrowers.WIRED, p),
            p -> p.mapColor(MapColor.PLANT).noCollision().randomTicks().instabreak().sound(SoundType.GRASS).pushReaction(PushReaction.DESTROY));
    public static final DeferredBlock<com.crazyalloy.revival.block.tech.PlanterBoxBlock> PLANTER_BOX = BLOCKS.registerBlock("planter_box",
            com.crazyalloy.revival.block.tech.PlanterBoxBlock::new,
            p -> p.mapColor(MapColor.DIRT).strength(1.5F).sound(SoundType.ROOTED_DIRT));
    public static final DeferredBlock<com.crazyalloy.revival.block.tech.MaintenancePanelBlock> MAINTENANCE_PANEL = BLOCKS.registerBlock("maintenance_panel",
            com.crazyalloy.revival.block.tech.MaintenancePanelBlock::new,
            p -> metal(p).mapColor(MapColor.QUARTZ).lightLevel(com.crazyalloy.revival.block.tech.MaintenancePanelBlock::light));
    public static final DeferredBlock<com.crazyalloy.revival.block.tech.ServiceLampBlock> SERVICE_LAMP = BLOCKS.registerBlock("service_lamp",
            com.crazyalloy.revival.block.tech.ServiceLampBlock::new,
            p -> p.mapColor(MapColor.METAL).strength(1.5F).sound(SoundType.LANTERN).noOcclusion()
                    .lightLevel(com.crazyalloy.revival.block.tech.ServiceLampBlock::light));
    public static final DeferredBlock<com.crazyalloy.revival.block.tech.ChargingStationBlock> CHARGING_STATION = BLOCKS.registerBlock("charging_station",
            com.crazyalloy.revival.block.tech.ChargingStationBlock::new,
            p -> metal(p).noOcclusion().lightLevel(com.crazyalloy.revival.block.tech.ChargingStationBlock::light));
    public static final DeferredBlock<com.crazyalloy.revival.block.tech.SignalLightBlock> SIGNAL_LIGHT = BLOCKS.registerBlock("signal_light",
            com.crazyalloy.revival.block.tech.SignalLightBlock::new,
            p -> p.mapColor(MapColor.COLOR_RED).strength(1.0F).sound(SoundType.LANTERN).noOcclusion()
                    .lightLevel(s -> s.getValue(com.crazyalloy.revival.block.tech.SignalLightBlock.LIT) ? 11 : 1));
    public static final DeferredBlock<com.crazyalloy.revival.block.tech.SignalTowerControlBlock> SIGNAL_TOWER_CONTROL = BLOCKS.registerBlock("signal_tower_control",
            com.crazyalloy.revival.block.tech.SignalTowerControlBlock::new,
            p -> metal(p).strength(5.0F, 9.0F).lightLevel(com.crazyalloy.revival.block.tech.SignalTowerControlBlock::light));

    // --- Scrap Caverns and the Abandoned Tech Company (1.0.0, part 2) -----------------------
    private static BlockBehaviour.Properties scrap(BlockBehaviour.Properties p) {
        return p.mapColor(MapColor.COLOR_GRAY).strength(1.0F, 2.0F).sound(SoundType.METAL);
    }

    /** Heap of green circuit boards and chips: Damaged Components, sometimes a Circuit Board. */
    public static final DeferredBlock<Block> CIRCUIT_SCRAP = BLOCKS.registerSimpleBlock("circuit_scrap", p -> scrap(p).mapColor(MapColor.COLOR_GREEN));
    /** Tangle of old cables: Recovered Cables. */
    public static final DeferredBlock<Block> CABLE_SCRAP = BLOCKS.registerSimpleBlock("cable_scrap", p -> scrap(p).mapColor(MapColor.COLOR_BLACK).sound(SoundType.HANGING_ROOTS));
    /** Scrap pressed into a dense block by a Scrap Compactor (or by hand from nine Scrap Metal). */
    public static final DeferredBlock<Block> COMPACTED_SCRAP = BLOCKS.registerSimpleBlock("compacted_scrap", p -> metal(p).strength(2.5F, 6.0F).mapColor(MapColor.COLOR_BROWN));
    public static final DeferredBlock<com.crazyalloy.revival.block.tech.DiscardedMonitorBlock> DISCARDED_MONITOR = BLOCKS.registerBlock("discarded_monitor",
            com.crazyalloy.revival.block.tech.DiscardedMonitorBlock::new,
            p -> p.mapColor(MapColor.SAND).strength(1.0F, 2.0F).sound(SoundType.METAL).noOcclusion().lightLevel(com.crazyalloy.revival.block.tech.DiscardedMonitorBlock::light));
    public static final DeferredBlock<com.crazyalloy.revival.block.tech.DecorFacingBlock> COMPUTER_CARCASS = BLOCKS.registerBlock("computer_carcass",
            com.crazyalloy.revival.block.tech.DecorFacingBlock::full, p -> p.mapColor(MapColor.COLOR_GRAY).strength(1.5F, 3.0F).sound(SoundType.METAL));
    /** A thick bundle of industrial cables (along an axis), on cavern walls and ceilings. */
    public static final DeferredBlock<RotatedPillarBlock> CABLE_BUNDLE = BLOCKS.registerBlock("cable_bundle", RotatedPillarBlock::new,
            p -> p.mapColor(MapColor.COLOR_BLACK).strength(1.2F, 3.0F).sound(SoundType.HANGING_ROOTS));
    /** See-through steel grating for catwalks and platforms. */
    public static final DeferredBlock<net.minecraft.world.level.block.TransparentBlock> METAL_GRATING = BLOCKS.registerBlock("metal_grating",
            net.minecraft.world.level.block.TransparentBlock::new,
            p -> metal(p).noOcclusion().isValidSpawn((s, l, pos, t) -> false).isRedstoneConductor((s, l, pos) -> false)
                    .isSuffocating((s, l, pos) -> false).isViewBlocking((s, l, pos) -> false));
    public static final DeferredBlock<com.crazyalloy.revival.block.tech.DecorFacingBlock> BROKEN_CONVEYOR = BLOCKS.registerBlock("broken_conveyor",
            com.crazyalloy.revival.block.tech.DecorFacingBlock::conveyor, p -> metal(p).noOcclusion());
    public static final DeferredBlock<com.crazyalloy.revival.block.tech.CoolantBlock> COOLANT = BLOCKS.registerBlock("coolant",
            p -> new com.crazyalloy.revival.block.tech.CoolantBlock(ModFluids.COOLANT.get(), p),
            p -> p.mapColor(MapColor.COLOR_CYAN).replaceable().noCollision().strength(100.0F).lightLevel(s -> 6).pushReaction(PushReaction.DESTROY).noLootTable().liquid().sound(SoundType.EMPTY));
    public static final DeferredBlock<com.crazyalloy.revival.block.tech.CoolantValveBlock> COOLANT_VALVE = BLOCKS.registerBlock("coolant_valve",
            com.crazyalloy.revival.block.tech.CoolantValveBlock::new, p -> metal(p).mapColor(MapColor.COLOR_ORANGE));
    public static final DeferredBlock<com.crazyalloy.revival.block.tech.BatteryModuleBlock> BATTERY_MODULE = BLOCKS.registerBlock("battery_module",
            com.crazyalloy.revival.block.tech.BatteryModuleBlock::new,
            p -> metal(p).strength(2.0F, 4.0F).noOcclusion().lightLevel(com.crazyalloy.revival.block.tech.BatteryModuleBlock::light));
    public static final DeferredBlock<com.crazyalloy.revival.block.tech.CircuitBreakerBlock> CIRCUIT_BREAKER = BLOCKS.registerBlock("circuit_breaker",
            com.crazyalloy.revival.block.tech.CircuitBreakerBlock::new, p -> metal(p).strength(2.0F, 4.0F).noOcclusion());
    /** Nexite (provisional name): dark rock with angular cyan inclusions that hold patterns of energy. */
    public static final DeferredBlock<DropExperienceBlock> NEXITE_ORE = BLOCKS.registerBlock("nexite_ore",
            p -> new DropExperienceBlock(UniformInt.of(2, 5), p),
            p -> p.mapColor(MapColor.COLOR_CYAN).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(3.5F, 3.0F).lightLevel(s -> 3));
    public static final DeferredBlock<DropExperienceBlock> DEEPSLATE_NEXITE_ORE = BLOCKS.registerBlock("deepslate_nexite_ore",
            p -> new DropExperienceBlock(UniformInt.of(2, 5), p),
            p -> p.mapColor(MapColor.DEEPSLATE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(5.0F, 3.0F).sound(SoundType.DEEPSLATE).lightLevel(s -> 3));
    public static final DeferredBlock<Block> NEXITE_BLOCK = BLOCKS.registerSimpleBlock("nexite_block",
            p -> p.mapColor(MapColor.COLOR_CYAN).requiresCorrectToolForDrops().strength(5.0F, 6.0F).sound(SoundType.AMETHYST).lightLevel(s -> 5));
    public static final DeferredBlock<com.crazyalloy.revival.block.tech.ComponentProcessorBlock> COMPONENT_PROCESSOR = BLOCKS.registerBlock("component_processor",
            com.crazyalloy.revival.block.tech.ComponentProcessorBlock::new,
            p -> metal(p).lightLevel(com.crazyalloy.revival.block.tech.ComponentProcessorBlock::light));
    public static final DeferredBlock<com.crazyalloy.revival.block.tech.PowerJunctionBlock> POWER_JUNCTION = BLOCKS.registerBlock("power_junction",
            com.crazyalloy.revival.block.tech.PowerJunctionBlock::new,
            p -> metal(p).strength(5.0F, 9.0F).lightLevel(com.crazyalloy.revival.block.tech.PowerJunctionBlock::light));
    public static final DeferredBlock<com.crazyalloy.revival.block.tech.SecurityShutterBlock> SECURITY_SHUTTER = BLOCKS.registerBlock("security_shutter",
            com.crazyalloy.revival.block.tech.SecurityShutterBlock::new, p -> metal(p).strength(25.0F, 1200.0F).noOcclusion());
    public static final DeferredBlock<com.crazyalloy.revival.block.tech.ServerRackBlock> SERVER_RACK = BLOCKS.registerBlock("server_rack",
            com.crazyalloy.revival.block.tech.ServerRackBlock::new,
            p -> metal(p).mapColor(MapColor.COLOR_BLACK).lightLevel(s -> s.getValue(com.crazyalloy.revival.block.tech.ServerRackBlock.ACTIVE) ? 5 : 0));
    public static final DeferredBlock<com.crazyalloy.revival.block.tech.GuideLightBlock> GUIDE_LIGHT = BLOCKS.registerBlock("guide_light",
            com.crazyalloy.revival.block.tech.GuideLightBlock::new,
            p -> metal(p).lightLevel(s -> s.getValue(com.crazyalloy.revival.block.tech.GuideLightBlock.LIT) ? 10 : 0));
    public static final DeferredBlock<com.crazyalloy.revival.block.tech.OfficeComputerBlock> OFFICE_COMPUTER = BLOCKS.registerBlock("office_computer",
            com.crazyalloy.revival.block.tech.OfficeComputerBlock::new,
            p -> p.mapColor(MapColor.QUARTZ).strength(1.5F, 3.0F).sound(SoundType.METAL).noOcclusion().lightLevel(s -> 3));
    public static final DeferredBlock<com.crazyalloy.revival.block.tech.DisplayScreenBlock> DISPLAY_SCREEN = BLOCKS.registerBlock("display_screen",
            com.crazyalloy.revival.block.tech.DisplayScreenBlock::new,
            p -> p.mapColor(MapColor.COLOR_LIGHT_BLUE).strength(1.5F, 3.0F).sound(SoundType.GLASS).lightLevel(com.crazyalloy.revival.block.tech.DisplayScreenBlock::light));
    public static final DeferredBlock<com.crazyalloy.revival.block.tech.GatewayComputerBlock> GATEWAY_COMPUTER = BLOCKS.registerBlock("gateway_computer",
            com.crazyalloy.revival.block.tech.GatewayComputerBlock::new,
            p -> metal(p).mapColor(MapColor.QUARTZ).strength(30.0F, 1200.0F).noOcclusion().lightLevel(com.crazyalloy.revival.block.tech.GatewayComputerBlock::light));
    public static final DeferredBlock<com.crazyalloy.revival.block.tech.ServiceExitBlock> SERVICE_EXIT = BLOCKS.registerBlock("service_exit",
            com.crazyalloy.revival.block.tech.ServiceExitBlock::new, p -> metal(p).strength(25.0F, 1200.0F).noOcclusion());
    /** The company's emblem (it has no name yet), on a light panel. */
    public static final DeferredBlock<com.crazyalloy.revival.block.tech.DecorFacingBlock> COMPANY_LOGO = BLOCKS.registerBlock("company_logo",
            com.crazyalloy.revival.block.tech.DecorFacingBlock::full, p -> concrete(p).lightLevel(s -> 4));

    // --- 1.0.0 classics: Mystic tab ----------------------------------------------------------
    public static final DeferredBlock<com.crazyalloy.revival.block.classic.OnionCropBlock> ONION_CROP = BLOCKS.registerBlock("onion_crop",
            com.crazyalloy.revival.block.classic.OnionCropBlock::new,
            p -> p.mapColor(MapColor.PLANT).noCollision().randomTicks().instabreak().sound(SoundType.CROP).pushReaction(PushReaction.DESTROY));
    /** Decorative garden gnome, turned to face the player; no magic. */
    public static final DeferredBlock<com.crazyalloy.revival.block.tech.DecorFacingBlock> GNOME_STATUE = BLOCKS.registerBlock("gnome_statue",
            p -> new com.crazyalloy.revival.block.tech.DecorFacingBlock(p, Block.box(4.0, 0.0, 4.0, 12.0, 15.0, 12.0)),
            p -> p.mapColor(MapColor.COLOR_RED).strength(1.0F, 3.0F).sound(SoundType.DECORATED_POT).noOcclusion());
    /** The moving light of the Miner's Hat (no item, no drop). */
    public static final DeferredBlock<com.crazyalloy.revival.block.classic.MinerLightBlock> MINER_LIGHT = BLOCKS.registerBlock("miner_light",
            com.crazyalloy.revival.block.classic.MinerLightBlock::new,
            p -> p.replaceable().noCollision().noLootTable().air().strength(0.0F).sound(SoundType.EMPTY)
                    .pushReaction(PushReaction.DESTROY).lightLevel(com.crazyalloy.revival.block.classic.MinerLightBlock::light));

    private ModBlocks() {}
}
