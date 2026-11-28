package org.ywzj.decoration.all;

import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import org.ywzj.decoration.YwzjDecoration;
import org.ywzj.decoration.command.RootCommand;
import org.ywzj.decoration.resource.DecorationPackLoader;

public class AllEvents {

    @EventBusSubscriber(modid = YwzjDecoration.MOD_ID)
    public static class AllModEvents {

        @SubscribeEvent
        public static void onAddPackFinders(AddPackFindersEvent event) {
            event.addRepositorySource(consumer -> DecorationPackLoader.INSTANCE.loadPacks(event.getPackType(), consumer));
        }

    }

    @EventBusSubscriber(modid = YwzjDecoration.MOD_ID)
    public static class AllForgeEvents {

        @SubscribeEvent
        public static void onRegisterCommands(RegisterCommandsEvent event) {
            RootCommand.register(event.getDispatcher());
        }

    }

}
