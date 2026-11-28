package org.ywzj.decoration;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.ywzj.decoration.all.*;
import org.ywzj.decoration.network.Channel;
import org.ywzj.decoration.resource.DecorationPackLoader;

@Mod(YwzjDecoration.MOD_ID)
public class YwzjDecoration {

    public static final String MOD_ID = "ywzj_decoration";
    public static final String PROTOCOL = "2.1";
    public static final Logger LOGGER = LogManager.getLogger(YwzjDecoration.class);

    public YwzjDecoration(IEventBus modEventBus) {
        DecorationPackLoader.INSTANCE.scanDecorationPacks();
        AllBlocks.register(modEventBus);
        AllBlockEntities.register(modEventBus);
        AllItems.register(modEventBus);
        AllMenus.register(modEventBus);
        AllRecipes.register(modEventBus);
        AllTabs.register(modEventBus);
        modEventBus.register(Channel.class);
    }

    public static ResourceLocation modLocation(String name) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, name);
    }

    public static ResourceLocation resourceLocation(String location) {
        return ResourceLocation.parse(location);
    }

}
