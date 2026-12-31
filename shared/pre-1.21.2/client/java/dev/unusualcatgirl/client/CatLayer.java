package dev.unusualcatgirl.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;

final class CatLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    CatLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player, float limbSwing,
                       float limbSwingAmount, float partial, float age, float headYaw, float headPitch) {
        Cats.Cat cat = Cats.get(player.getId());
        if (cat == null || player.isInvisible() || player.isSpectator()) return;
        PlayerModel<AbstractClientPlayer> model = getParentModel();
        CatParts.render(cat, model.head, model.body, pose, buffers, light,
                LivingEntityRenderer.getOverlayCoords(player, 0.0F), partial);
    }
}
