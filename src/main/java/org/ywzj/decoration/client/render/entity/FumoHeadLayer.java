package org.ywzj.decoration.client.render.entity;

import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BakedModelInstance;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.ywzj.decoration.client.resource.ClientAssetsManager;
import org.ywzj.decoration.client.resource.display.BaseDisplay;
import org.ywzj.decoration.client.resource.display.DecorationBedrockModel;
import org.ywzj.decoration.item.DecorationItem;

import java.util.HashMap;
import java.util.Map;


@OnlyIn(Dist.CLIENT)
public class FumoHeadLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final float HEAD_SCALE = 0.5F; //缩放
    private static final float HEAD_TOP = 0.5F; //偏移

    private final Map<ResourceLocation, CachedInstance> instances = new HashMap<>();

    public FumoHeadLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight,
                       AbstractClientPlayer player, float limbSwing, float limbSwingAmount,
                       float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        if (player.isInvisible()) {
            return;
        }
        ItemStack headStack = player.getItemBySlot(EquipmentSlot.HEAD);
        if (!(headStack.getItem() instanceof DecorationItem decorationItem)) {
            return;
        }
        BaseDisplay display = ClientAssetsManager.INSTANCE.getDecorationDisplay(decorationItem.getDisplayId()).orElse(null);
        if (display == null) {
            return;
        }
        DecorationBedrockModel model = display.getModel();
        ResourceLocation texture = display.getTexture();
        if (model == null || texture == null || !model.hasBakedModel()) {
            return;
        }
        BakedModelInstance instance = instanceOf(display, model);

        float modelBottom = 0.0F;
        AABB bounds = model.getGeometryBoundingBox();
        if (bounds != null) {
            modelBottom = (float) bounds.minY;
        }

        poseStack.pushPose();
        try {
            this.getParentModel().getHead().translateAndRotate(poseStack);
            poseStack.translate(0.0D, HEAD_SCALE * modelBottom - HEAD_TOP, 0.0D);
            poseStack.scale(HEAD_SCALE, -HEAD_SCALE, -HEAD_SCALE);
            model.renderToBuffer(instance, poseStack, bufferSource, texture, packedLight);
        } finally {
            poseStack.popPose();
        }
    }

    private BakedModelInstance instanceOf(BaseDisplay display, DecorationBedrockModel model) {
        CachedInstance cached = instances.get(display.getDisplayId());
        if (cached == null || cached.model() != model) {
            cached = new CachedInstance(model, model.createBakedInstance());
            instances.put(display.getDisplayId(), cached);
        }
        return cached.instance();
    }

    private record CachedInstance(DecorationBedrockModel model, BakedModelInstance instance) {}
}
