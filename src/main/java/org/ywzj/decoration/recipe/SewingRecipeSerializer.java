package org.ywzj.decoration.recipe;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;

public class SewingRecipeSerializer implements RecipeSerializer<SewingRecipe> {
    // Packs can specify a direct item/tag or a nested ingredient (including alternatives).
    private static final MapCodec<Ingredient> INGREDIENT = Codec.mapEither(
            Ingredient.CODEC_NONEMPTY.fieldOf("ingredient"), Ingredient.MAP_CODEC_NONEMPTY
    ).xmap(either -> either.map(value -> value, value -> value), Either::left);
    private static final MapCodec<SewingIngredient> MATERIAL = RecordCodecBuilder.mapCodec(instance -> instance.group(
            INGREDIENT.forGetter(SewingIngredient::ingredient),
            Codec.intRange(1, 4096).optionalFieldOf("count", 1).forGetter(SewingIngredient::count)
    ).apply(instance, SewingIngredient::new));
    private static final MapCodec<SewingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            ItemStack.STRICT_CODEC.fieldOf("result").forGetter(SewingRecipe::result),
            MATERIAL.codec().listOf(1, 64).fieldOf("materials").forGetter(SewingRecipe::getMaterials)
    ).apply(instance, SewingRecipe::new));
    private static final StreamCodec<RegistryFriendlyByteBuf, SewingIngredient> MATERIAL_STREAM = StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC, SewingIngredient::ingredient,
            ByteBufCodecs.VAR_INT, SewingIngredient::count, SewingIngredient::new);
    private static final StreamCodec<RegistryFriendlyByteBuf, SewingRecipe> STREAM = StreamCodec.composite(
            ItemStack.STREAM_CODEC, SewingRecipe::result,
            MATERIAL_STREAM.apply(ByteBufCodecs.list(64)), SewingRecipe::getMaterials, SewingRecipe::new);

    @Override
    public MapCodec<SewingRecipe> codec() {
        return CODEC;
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, SewingRecipe> streamCodec() {
        return STREAM;
    }
}
