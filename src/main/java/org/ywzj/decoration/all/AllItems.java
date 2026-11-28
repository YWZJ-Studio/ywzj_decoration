package org.ywzj.decoration.all;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.Registries;
import java.util.function.Supplier;
import org.ywzj.decoration.YwzjDecoration;
import org.ywzj.decoration.item.DecorationItem;
import org.ywzj.decoration.item.PlainTextureItem;
import org.ywzj.decoration.resource.DecorationPackLoader;

import java.util.LinkedHashMap;
import java.util.Map;

public class AllItems {

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, YwzjDecoration.MOD_ID);
    private static final Map<ResourceLocation, Supplier<DecorationItem>> DECORATIONS = new LinkedHashMap<>();

    public static final Supplier<PlainTextureItem> PLAIN_TEXTURE_ITEM =
            registerItem(AllTabs.Category.NONE, "plain_texture_item", () -> new PlainTextureItem(new Item.Properties().stacksTo(1)));

    public static final Supplier<BlockItem> SEWING_MACHINE =
            registerItem(AllTabs.Category.MISC, "sewing_machine",
                    () -> new BlockItem(AllBlocks.SEWING_MACHINE.get(), new Item.Properties()));

    public static ItemStack createDecorationItemStack(ResourceLocation displayId) {
        Supplier<DecorationItem> item = DECORATIONS.get(displayId);
        return item == null ? ItemStack.EMPTY : item.get().getDefaultInstance();
    }

    public static <T extends Item> Supplier<T> registerItem(AllTabs.Category category, String name, Supplier<T> item) {
        Supplier<T> registryObject = ITEMS.register(name, item);
        if (AllTabs.Category.MISC.equals(category)) {
            AllTabs.MISC_ITEMS.add(registryObject);
        }
        return registryObject;
    }

    public static void register(IEventBus eventBus) {
        Map<String, DeferredRegister<Item>> registers = new LinkedHashMap<>();
        registers.put(YwzjDecoration.MOD_ID, ITEMS);
        for (DecorationPackLoader.DecorationPack pack : DecorationPackLoader.INSTANCE.getDecorationPacks()) {
            for (ResourceLocation displayId : pack.listDecorations()) {
                DeferredRegister<Item> register = registers.computeIfAbsent(displayId.getNamespace(),
                        namespace -> DeferredRegister.create(Registries.ITEM, namespace));
                Supplier<DecorationItem> item = register.register(displayId.getPath(),
                        () -> new DecorationItem(displayId, new Item.Properties().stacksTo(1)));
                DECORATIONS.put(displayId, item);
            }
        }
        registers.values().forEach(register -> register.register(eventBus));
    }

}
