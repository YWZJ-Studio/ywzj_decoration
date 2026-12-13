package org.ywzj.decoration.client.render.item;

import com.github.mcmodderanchor.simplebedrockmodel.v1.client.model.SlotModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.ywzj.decoration.client.resource.ClientAssetsManager;
import org.ywzj.decoration.client.resource.display.BaseDisplay;
import org.ywzj.decoration.client.resource.display.DecorationBedrockModel;
import org.ywzj.decoration.item.DecorationItem;

import javax.annotation.Nonnull;

@OnlyIn(Dist.CLIENT)
public class DecorationItemRenderer extends BlockEntityWithoutLevelRenderer {

    private static final SlotModel ICON_MODEL = new SlotModel();

    public DecorationItemRenderer(BlockEntityRenderDispatcher dispatcher, EntityModelSet modelSet) {
        super(dispatcher, modelSet);
    }

    @Override
    public void renderByItem(@Nonnull ItemStack itemStack, @Nonnull ItemDisplayContext transformType,
                             @Nonnull PoseStack poseStack, @Nonnull MultiBufferSource buffer,
                             int packedLight, int packedOverlay) {
        if (!(itemStack.getItem() instanceof DecorationItem decorationItem)) {
            return;
        }
        if (transformType == ItemDisplayContext.HEAD) {
            return;
        }
        BaseDisplay display = ClientAssetsManager.INSTANCE.getDecorationDisplay(decorationItem.getDisplayId()).orElse(null);
        poseStack.pushPose();
        try {
            poseStack.translate(0.5D, 0.5D, 0.5D);
            if (display != null) {
                ResourceLocation slotTexture = display.getSlotTexture();
                DecorationBedrockModel model = display.getModel();
                ResourceLocation texture = display.getTexture();
                if (slotTexture != null) {
                    renderIcon(poseStack, buffer, slotTexture, packedLight, packedOverlay);
                    return;
                } else if (model != null && texture != null && model.hasBakedModel()) {
                    centerOnModel(poseStack, model);
                    model.renderToBuffer(poseStack, buffer, texture, packedLight);
                    return;
                }
            }
            renderIcon(poseStack, buffer, MissingTextureAtlasSprite.getLocation(), packedLight, packedOverlay);
        } finally {
            poseStack.popPose();
        }
    }

    private static void renderIcon(PoseStack poseStack, MultiBufferSource buffer, ResourceLocation texture,
                                   int packedLight, int packedOverlay) {
        // SlotModel is centered in X/Y, but its texture plane lies at Z = 8/16.
        // Keep the icon on the item's rotation pivot in every display context.
        poseStack.translate(0.0D, 0.0D, -0.5D);
        VertexConsumer iconBuffer = buffer.getBuffer(RenderType.entityTranslucent(texture));
        ICON_MODEL.renderToBuffer(poseStack, iconBuffer, packedLight, packedOverlay, 1.0F, 1.0F, 1.0F, 1.0F);
    }

    public static void centerOnModel(PoseStack poseStack, DecorationBedrockModel model) {
        AABB boundingBox = model.getRenderBoundingBox();
        if (boundingBox == null) {
            return;
        }
        Vec3 center = boundingBox.getCenter();
        poseStack.translate(-center.x, -center.y, -center.z);
    }

}
