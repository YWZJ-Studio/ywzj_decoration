package org.ywzj.decoration.all;

import com.sighs.apricityui.screen.ApricityContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.Registries;
import java.util.function.Supplier;
import org.ywzj.decoration.YwzjDecoration;
import org.ywzj.decoration.menu.SewingMachineMenu;

public class AllMenus {

    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, YwzjDecoration.MOD_ID);

    public static final Supplier<MenuType<ApricityContainerMenu>> SEWING_MACHINE =
            MENUS.register("sewing_machine", () -> IMenuTypeExtension.create(SewingMachineMenu::new));

    public static void register(IEventBus eventBus) {
        MENUS.register(eventBus);
    }
}
