package org.ywzj.decoration.all;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.Registries;
import java.util.function.Supplier;
import org.ywzj.decoration.YwzjDecoration;
import org.ywzj.decoration.block.DecorationBlock;
import org.ywzj.decoration.block.SewingMachineBlock;


public class AllBlocks {

    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, YwzjDecoration.MOD_ID);

    public static final Supplier<Block> DECORATION_BLOCK = registerBlock("decoration_block",
            () -> new DecorationBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOL)
                    .sound(SoundType.WOOL)
                    .strength(0.5F)
                    .dynamicShape()
                    .noOcclusion()
                    .isViewBlocking((state, level, pos) -> false)));

    public static final Supplier<Block> SEWING_MACHINE = registerBlock("sewing_machine",
            () -> new SewingMachineBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .sound(SoundType.METAL)
                    .strength(2.5F)
                    .noOcclusion()
                    .isViewBlocking((state, level, pos) -> false)));

    public static <T extends Block> Supplier<T> registerBlock(String name, Supplier<T> block) {
        return BLOCKS.register(name, block);
    }

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }

}
