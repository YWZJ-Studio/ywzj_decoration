package org.ywzj.decoration.all;

import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.Registries;
import java.util.function.Supplier;
import org.ywzj.decoration.YwzjDecoration;
import org.ywzj.decoration.recipe.SewingRecipe;
import org.ywzj.decoration.recipe.SewingRecipeSerializer;

public class AllRecipes {

    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, YwzjDecoration.MOD_ID);
    public static final DeferredRegister<RecipeType<?>> TYPES =
            DeferredRegister.create(Registries.RECIPE_TYPE, YwzjDecoration.MOD_ID);

    public static final Supplier<RecipeSerializer<SewingRecipe>> SEWING_SERIALIZER =
            SERIALIZERS.register("sewing", SewingRecipeSerializer::new);
    public static final Supplier<RecipeType<SewingRecipe>> SEWING = TYPES.register("sewing", () -> new RecipeType<>() {
        @Override
        public String toString() {
            return YwzjDecoration.MOD_ID + ":sewing";
        }
    });

    public static void register(IEventBus eventBus) {
        SERIALIZERS.register(eventBus);
        TYPES.register(eventBus);
    }
}
