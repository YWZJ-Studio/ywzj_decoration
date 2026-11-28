package org.ywzj.decoration.network.message;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.ywzj.decoration.blockentity.SewingMachineBlockEntity;
import org.ywzj.decoration.menu.SewingMachineMenu;
import org.ywzj.decoration.recipe.SewingRecipe;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import org.ywzj.decoration.YwzjDecoration;

public record ClientSewingAction(int containerId, ResourceLocation recipeId) implements CustomPacketPayload {

    public static final Type<ClientSewingAction> TYPE = new Type<>(YwzjDecoration.modLocation("sewing_action"));
    public static final StreamCodec<FriendlyByteBuf, ClientSewingAction> CODEC = StreamCodec.ofMember(ClientSewingAction::encode, ClientSewingAction::decode);

    @Override
    public Type<ClientSewingAction> type() {
        return TYPE;
    }


    public void encode(FriendlyByteBuf buffer) {
        buffer.writeVarInt(containerId);
        buffer.writeResourceLocation(recipeId);
    }

    public static ClientSewingAction decode(FriendlyByteBuf buffer) {
        return new ClientSewingAction(buffer.readVarInt(), buffer.readResourceLocation());
    }

    public static void handle(ClientSewingAction message, IPayloadContext context) {
        context.enqueueWork(() -> {
            ServerPlayer player = (ServerPlayer) context.player();
            if (player == null || player.isSpectator()
                    || !(player.containerMenu instanceof SewingMachineMenu menu)
                    || menu.containerId != message.containerId || !menu.stillValid(player)
                    || !player.level().mayInteract(player, menu.getBlockPos())) {
                return;
            }
            SewingMachineBlockEntity machine = menu.getMachine();
            if (machine == null || !machine.getOutput().isEmpty()) {
                return;
            }
            var recipe = player.level().getRecipeManager().byKey(message.recipeId).orElse(null);
            if (recipe == null || !(recipe.value() instanceof SewingRecipe sewing)) {
                return;
            }
            int[] consumption = sewing.planConsumption(player.getInventory());
            if (consumption == null) {
                return;
            }
            for (int slot = 0; slot < consumption.length; slot++) {
                if (consumption[slot] > 0) {
                    player.getInventory().items.get(slot).shrink(consumption[slot]);
                }
            }
            player.getInventory().setChanged();
            machine.getOutput().setItem(0, sewing.getResultItem(player.level().registryAccess()));
            menu.broadcastChanges();
        });
    }
}
