package org.ywzj.decoration.all;

import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.ywzj.decoration.YwzjDecoration;

public class AllSounds {

    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, YwzjDecoration.MOD_ID);

    public static final RegistryObject<SoundEvent> FUMO_SQUEAKY =
            SOUNDS.register("fumo_squeaky",
                    () -> SoundEvent.createVariableRangeEvent(YwzjDecoration.modLocation("fumo_squeaky")));

    public static void register(IEventBus eventBus) {
        SOUNDS.register(eventBus);
    }

}
