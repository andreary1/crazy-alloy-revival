package com.crazyalloy.revival.registry;

import com.crazyalloy.revival.CrazyAlloyRevival;
import com.crazyalloy.revival.block.entity.ChocolateFactoryBlockEntity;
import com.crazyalloy.revival.block.entity.IceCreamMachineBlockEntity;
import com.crazyalloy.revival.block.entity.MineralConverterBlockEntity;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, CrazyAlloyRevival.MOD_ID);

    public static final Supplier<BlockEntityType<ChocolateFactoryBlockEntity>> CHOCOLATE_FACTORY = BLOCK_ENTITIES.register("chocolate_factory",
            () -> new BlockEntityType<>(ChocolateFactoryBlockEntity::new, ModBlocks.CHOCOLATE_FACTORY.get()));

    public static final Supplier<BlockEntityType<IceCreamMachineBlockEntity>> ICE_CREAM_MACHINE = BLOCK_ENTITIES.register("ice_cream_machine",
            () -> new BlockEntityType<>(IceCreamMachineBlockEntity::new, ModBlocks.ICE_CREAM_MACHINE.get()));

    public static final Supplier<BlockEntityType<MineralConverterBlockEntity>> MINERAL_CONVERTER = BLOCK_ENTITIES.register("mineral_converter",
            () -> new BlockEntityType<>(MineralConverterBlockEntity::new, ModBlocks.MINERAL_CONVERTER.get()));

    /** 0.9.0: grows a Giant Beanstalk from its root, one layer at a time. */
    public static final Supplier<BlockEntityType<com.crazyalloy.revival.block.entity.GiantBeanstalkBlockEntity>> GIANT_BEANSTALK = BLOCK_ENTITIES.register("giant_beanstalk",
            () -> new BlockEntityType<>(com.crazyalloy.revival.block.entity.GiantBeanstalkBlockEntity::new, ModBlocks.GIANT_BEANSTALK_ROOT.get()));
    public static final Supplier<BlockEntityType<com.crazyalloy.revival.block.entity.UpdraftBlockEntity>> UPDRAFT = BLOCK_ENTITIES.register("updraft",
            () -> new BlockEntityType<>(com.crazyalloy.revival.block.entity.UpdraftBlockEntity::new, ModBlocks.UPDRAFT_VENT.get()));
    public static final Supplier<BlockEntityType<com.crazyalloy.revival.block.entity.StormNodeBlockEntity>> STORM_NODE = BLOCK_ENTITIES.register("storm_node",
            () -> new BlockEntityType<>(com.crazyalloy.revival.block.entity.StormNodeBlockEntity::new, ModBlocks.STORM_NODE.get()));
    public static final Supplier<BlockEntityType<com.crazyalloy.revival.block.entity.CloudCondenserBlockEntity>> CLOUD_CONDENSER = BLOCK_ENTITIES.register("cloud_condenser",
            () -> new BlockEntityType<>(com.crazyalloy.revival.block.entity.CloudCondenserBlockEntity::new, ModBlocks.CLOUD_CONDENSER.get()));

    /** 1.0.0 Techville: stored energy of a Charging Station. */
    public static final Supplier<BlockEntityType<com.crazyalloy.revival.block.tech.ComponentProcessorBlockEntity>> COMPONENT_PROCESSOR = BLOCK_ENTITIES.register("component_processor",
            () -> new BlockEntityType<>(com.crazyalloy.revival.block.tech.ComponentProcessorBlockEntity::new, ModBlocks.COMPONENT_PROCESSOR.get()));
    public static final Supplier<BlockEntityType<com.crazyalloy.revival.block.tech.ChargingStationBlockEntity>> CHARGING_STATION = BLOCK_ENTITIES.register("charging_station",
            () -> new BlockEntityType<>(com.crazyalloy.revival.block.tech.ChargingStationBlockEntity::new, ModBlocks.CHARGING_STATION.get()));

    private ModBlockEntities() {}
}
