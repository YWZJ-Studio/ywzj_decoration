package org.ywzj.decoration.all;

import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.ywzj.decoration.YwzjDecoration;
import org.ywzj.decoration.command.RootCommand;
import org.ywzj.decoration.item.DecorationItem;
import org.ywzj.decoration.resource.DecorationPackLoader;

public class AllEvents {

    private static final float FUMO_SQUEAK_FALL_DISTANCE = 8.0F;

    @Mod.EventBusSubscriber(modid = YwzjDecoration.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static class AllModEvents {

        @SubscribeEvent
        public static void onAddPackFinders(AddPackFindersEvent event) {
            event.addRepositorySource(DecorationPackLoader.INSTANCE);
        }

    }

    @Mod.EventBusSubscriber(modid = YwzjDecoration.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
    public static class AllForgeEvents {

        @SubscribeEvent
        public static void onRegisterCommands(RegisterCommandsEvent event) {
            RootCommand.register(event.getDispatcher());
        }

        @SubscribeEvent
        public static void onLivingFall(LivingFallEvent event) {
            if (!(event.getEntity() instanceof Player player) || player.level().isClientSide()) {
                return;
            }
            if (event.getDistance() <= FUMO_SQUEAK_FALL_DISTANCE) {
                return;
            }
            if (!(player.getItemBySlot(EquipmentSlot.HEAD).getItem() instanceof DecorationItem)) {
                return;
            }
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                    AllSounds.FUMO_SQUEAKY.get(), SoundSource.PLAYERS,
                    0.9F, 0.9F + player.level().random.nextFloat() * 0.15F);
        }

    }

}
