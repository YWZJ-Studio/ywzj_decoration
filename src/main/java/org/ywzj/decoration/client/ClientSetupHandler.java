package org.ywzj.decoration.client;

import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import org.ywzj.decoration.YwzjDecoration;
import org.ywzj.decoration.all.AllBlockEntities;
import org.ywzj.decoration.all.AllMenus;
import org.ywzj.decoration.client.render.entity.DecorationBlockRenderer;
import org.ywzj.decoration.client.resource.ClientAssetsManager;
import org.ywzj.decoration.client.screen.SewingMachineScreen;

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(value = Dist.CLIENT, modid = YwzjDecoration.MOD_ID)
public class ClientSetupHandler {

    @SuppressWarnings("removal")
    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(
                AllBlockEntities.DECORATION_BLOCK_ENTITY.get(), DecorationBlockRenderer::new);
    }

    @SubscribeEvent
    public static void onRegisterScreens(RegisterMenuScreensEvent event) {
        event.register(AllMenus.SEWING_MACHINE.get(), SewingMachineScreen::new);
    }

    @SubscribeEvent
    public static void onRegisterResourceListener(RegisterClientReloadListenersEvent event) {
        ClientAssetsManager.INSTANCE.registerListeners(event::registerReloadListener);
    }

}
