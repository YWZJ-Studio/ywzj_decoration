package org.ywzj.decoration.all;

import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.Registries;
import java.util.function.Supplier;
import org.ywzj.decoration.YwzjDecoration;
import org.ywzj.decoration.blockentity.DecorationBlockEntity;
import org.ywzj.decoration.blockentity.SewingMachineBlockEntity;

public class AllBlockEntities {

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, YwzjDecoration.MOD_ID);

    public static final Supplier<BlockEntityType<DecorationBlockEntity>> DECORATION_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("decoration_block_entity", () ->
                    BlockEntityType.Builder.of(DecorationBlockEntity::new, AllBlocks.DECORATION_BLOCK.get()).build(null));

    public static final Supplier<BlockEntityType<SewingMachineBlockEntity>> SEWING_MACHINE =
            BLOCK_ENTITIES.register("sewing_machine", () ->
                    BlockEntityType.Builder.of(SewingMachineBlockEntity::new, AllBlocks.SEWING_MACHINE.get()).build(null));

    public static void register(IEventBus eventBus) {
        BLOCK_ENTITIES.register(eventBus);
    }

}
