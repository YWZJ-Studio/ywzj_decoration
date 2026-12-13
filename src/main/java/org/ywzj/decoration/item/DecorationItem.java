package org.ywzj.decoration.item;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.fml.loading.FMLEnvironment;
import org.ywzj.decoration.all.AllBlocks;
import org.ywzj.decoration.blockentity.DecorationBlockEntity;
import org.ywzj.decoration.client.render.item.DecorationItemRenderer;
import org.ywzj.decoration.client.resource.ClientAssetsManager;
import org.ywzj.decoration.client.resource.display.BaseDisplay;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

public class DecorationItem extends Item implements Equipable {

    private final ResourceLocation displayId;

    public DecorationItem(ResourceLocation displayId, Properties properties) {
        super(properties);
        this.displayId = Objects.requireNonNull(displayId);
    }

    public ResourceLocation getDisplayId() {
        return displayId;
    }

    @Override
    public EquipmentSlot getEquipmentSlot() {
        return EquipmentSlot.HEAD;
    }

    @Override
    public EquipmentSlot getEquipmentSlot(ItemStack stack) {
        return EquipmentSlot.HEAD;
    }

    @Override
    public boolean canEquip(ItemStack stack, EquipmentSlot armorType, Entity entity) {
        return armorType == EquipmentSlot.HEAD;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (player.isShiftKeyDown()) {
            return toggleHeadSlot(level, player, hand);
        }
        return super.use(level, player, hand);
    }

    private static InteractionResultHolder<ItemStack> toggleHeadSlot(Level level, Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (level.isClientSide()) {
            return InteractionResultHolder.sidedSuccess(held, true);
        }
        ItemStack current = player.getItemBySlot(EquipmentSlot.HEAD);
        if (current.getItem() instanceof DecorationItem) {
            player.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
            giveBack(player, current);
        } else {
            player.setItemSlot(EquipmentSlot.HEAD, held.copyAndClear());
            if (!current.isEmpty()) {
                giveBack(player, current);
            }
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), false);
    }

    private static void giveBack(Player player, ItemStack stack) {
        if (!stack.isEmpty() && !player.getInventory().add(stack.copy())) {
            player.drop(stack.copy(), false);
        }
    }

    @Override
    public Component getName(ItemStack itemStack) {
        if (FMLEnvironment.dist.isClient()) {
            String description = descriptionOf(displayId);
            if (description != null) {
                return Component.translatable(description);
            }
        }
        return super.getName(itemStack);
    }

    @OnlyIn(Dist.CLIENT)
    @Nullable
    private static String descriptionOf(ResourceLocation displayId) {
        BaseDisplay display = ClientAssetsManager.INSTANCE.getDecorationDisplay(displayId).orElse(null);
        if (display == null || display.getDescription() == null || display.getDescription().isBlank()) {
            return null;
        }
        return display.getDescription();
    }

    @Override
    public void appendHoverText(ItemStack itemStack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(itemStack, level, tooltip, flag);
        if (FMLEnvironment.dist.isClient()) {
            appendItemDescription(tooltip);
        }
    }

    @OnlyIn(Dist.CLIENT)
    private void appendItemDescription(List<Component> tooltip) {
        BaseDisplay display = ClientAssetsManager.INSTANCE.getDecorationDisplay(displayId).orElse(null);
        if (display == null || display.getItemDescription() == null || display.getItemDescription().isBlank()) {
            return;
        }
        String text = Component.translatable(display.getItemDescription()).getString();
        for (String line : text.split("\\R", -1)) {
            tooltip.add(Component.literal(applyColorCodes(line)));
        }
    }

    private static String applyColorCodes(String text) {
        StringBuilder builder = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            char current = text.charAt(i);
            if (current == '&' && i + 1 < text.length() && "0123456789abcdefklmnor".indexOf(Character.toLowerCase(text.charAt(i + 1))) >= 0) {
                builder.append('\u00A7').append(Character.toLowerCase(text.charAt(i + 1)));
                i++;
            } else {
                builder.append(current);
            }
        }
        return builder.toString();
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {

            private DecorationItemRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                Minecraft minecraft = Minecraft.getInstance();
                if (renderer == null) {
                    renderer = new DecorationItemRenderer(minecraft.getBlockEntityRenderDispatcher(), minecraft.getEntityModels());
                }
                return renderer;
            }

        });
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        if (player == null) {
            return InteractionResult.PASS;
        }
        if (player.isShiftKeyDown()) {
            toggleHeadSlot(level, player, context.getHand());
            return InteractionResult.sidedSuccess(level.isClientSide());
        }

        BlockPlaceContext placeContext = new BlockPlaceContext(context);
        if (!placeContext.canPlace()) {
            return InteractionResult.FAIL;
        }
        BlockState state = AllBlocks.DECORATION_BLOCK.get().getStateForPlacement(placeContext);
        if (state == null) {
            return InteractionResult.FAIL;
        }
        BlockPos pos = placeContext.getClickedPos();
        if (!level.setBlock(pos, state, 11)) {
            return InteractionResult.FAIL;
        }
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof DecorationBlockEntity decoration) {
            decoration.setDisplayId(displayId);
            decoration.setYRot(player.getYRot() + 180.0F);
            decoration.setChanged();
            level.sendBlockUpdated(pos, state, state, 3);
        }
        if (!player.getAbilities().instabuild) {
            context.getItemInHand().shrink(1);
        }
        level.playSound(player, pos, SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
        return InteractionResult.sidedSuccess(level.isClientSide());
    }
}
