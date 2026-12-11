package com.crazyalloy.revival.gametest;

import com.crazyalloy.revival.CrazyAlloyRevival;
import com.crazyalloy.revival.registry.ModBlocks;
import com.crazyalloy.revival.registry.ModFluids;
import com.crazyalloy.revival.registry.ThickFluidType;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

/**
 * Game tests for the 1.0.0 bug fixes: entities in the mod's thick liquids (Melted Chocolate, Coolant, Bubbaloo) move,
 * sink and swim up instead of freezing in place. (The Ogre House door hinges are checked in ClassicsGameTests, the
 * Aero Dolphin's rider on the client in AeroGameTests.)
 */
@EventBusSubscriber(modid = CrazyAlloyRevival.MOD_ID)
public final class BugfixGameTests {
    private static final Identifier PLATFORM = CrazyAlloyRevival.id("gametest/platform");
    private static final Map<String, Consumer<GameTestHelper>> SOLO = new LinkedHashMap<>();

    static {
        SOLO.put("melted_chocolate_lets_a_mob_swim_up", h -> swimUp(h, ModBlocks.MELTED_CHOCOLATE.get()));
        SOLO.put("coolant_lets_a_mob_swim_up", h -> swimUp(h, ModBlocks.COOLANT.get()));
        SOLO.put("thick_liquids_sink_a_still_mob", BugfixGameTests::sink);
        SOLO.put("thick_liquid_types_move_entities", BugfixGameTests::types);
    }

    private BugfixGameTests() {}

    private static ResourceKey<Consumer<GameTestHelper>> functionKey(String name) {
        return ResourceKey.create(Registries.TEST_FUNCTION, CrazyAlloyRevival.id(name));
    }

    @SubscribeEvent
    public static void registerFunctions(RegisterEvent event) {
        event.register(Registries.TEST_FUNCTION, helper -> SOLO.forEach((name, fn) -> helper.register(CrazyAlloyRevival.id(name), fn)));
    }

    @SubscribeEvent
    public static void registerTests(RegisterGameTestsEvent event) {
        int i = 0;
        for (String name : SOLO.keySet()) {
            Holder<TestEnvironmentDefinition<?>> solo = event.registerEnvironment(CrazyAlloyRevival.id("bugfix_solo_" + i++));
            event.registerTest(CrazyAlloyRevival.id(name),
                    new FunctionGameTestInstance(functionKey(name), new TestData<>(solo, PLATFORM, 400, 0, true, Rotation.NONE, false, 1, 1, true, 0)));
        }
    }

    /** A glass-walled pool, 3 x 3 inside (x/z 2..4) and 3 deep (y 1..3), filled with the given liquid source. */
    private static void pool(GameTestHelper helper, Block liquid) {
        for (int x = 1; x <= 5; x++) {
            for (int z = 1; z <= 5; z++) {
                for (int y = 1; y <= 3; y++) {
                    boolean inside = x >= 2 && x <= 4 && z >= 2 && z <= 4;
                    helper.setBlock(new BlockPos(x, y, z), inside ? liquid : Blocks.GLASS);
                }
            }
        }
    }

    /** A pig dropped at the bottom of the pool must float up to the surface (it used to stay frozen at the bottom). */
    private static void swimUp(GameTestHelper helper, Block liquid) {
        pool(helper, liquid);
        Pig pig = helper.spawn(EntityType.PIG, 3, 1, 3);
        pig.setInvulnerable(true);
        double start = pig.getY();
        helper.succeedWhen(() -> {
            helper.assertTrue(pig.isAlive(), "the pig died in " + liquid);
            helper.assertTrue(pig.getY() > start + 1.6, "the pig should swim up in " + liquid + ": y " + (pig.getY() - start) + " above the bottom");
        });
    }

    /** An armor stand (no AI, no swimming) at the top of each liquid must sink to the bottom (it used to hang where it was). */
    private static void sink(GameTestHelper helper) {
        Block[] liquids = {ModBlocks.MELTED_CHOCOLATE.get(), ModBlocks.COOLANT.get(), ModBlocks.BUBBALOO.get()};
        ArmorStand[] pigs = new ArmorStand[liquids.length];
        double bottom = helper.absoluteVec(new net.minecraft.world.phys.Vec3(0, 1, 0)).y;
        for (int i = 0; i < liquids.length; i++) {
            int x0 = 1 + i * 6;
            for (int x = x0; x <= x0 + 4; x++) {
                for (int z = 1; z <= 5; z++) {
                    for (int y = 1; y <= 3; y++) {
                        boolean inside = x >= x0 + 1 && x <= x0 + 3 && z >= 2 && z <= 4;
                        helper.setBlock(new BlockPos(x, y, z), inside ? liquids[i] : Blocks.GLASS);
                    }
                }
            }
            pigs[i] = helper.spawn(EntityType.ARMOR_STAND, x0 + 2, 3, 3);
            pigs[i].setInvulnerable(true);
        }
        helper.succeedWhen(() -> {
            for (int i = 0; i < liquids.length; i++) {
                helper.assertTrue(pigs[i].getY() < bottom + 0.5, liquids[i] + ": an armor stand should sink, y " + (pigs[i].getY() - bottom) + " above the bottom");
            }
        });
    }

    private static void types(GameTestHelper helper) {
        for (var type : new net.neoforged.neoforge.fluids.FluidType[] {ModFluids.MELTED_CHOCOLATE_TYPE.get(), ModFluids.COOLANT_TYPE.get(), ModFluids.BUBBALOO_TYPE.get()}) {
            helper.assertTrue(type instanceof ThickFluidType t && t.acceleration() > 0.0F && t.drag() > 0.0 && t.drag() < 1.0,
                    type + " must be a thick fluid type that moves entities");
        }
        helper.succeed();
    }
}
