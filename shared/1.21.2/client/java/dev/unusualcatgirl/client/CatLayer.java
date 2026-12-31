package dev.unusualcatgirl.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.PlayerRenderState;

final class CatLayer extends RenderLayer<PlayerRenderState, PlayerModel> {
    CatLayer(RenderLayerParent<PlayerRenderState, PlayerModel> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, PlayerRenderState state, float headYaw, float headPitch) {
        Cats.Cat cat = Cats.get(state.id);
        if (cat == null || state.isInvisible || state.isSpectator) return;
        PlayerModel model = getParentModel();
        float partial = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
        CatParts.render(cat, model.head, model.body, pose, buffers, light,
                LivingEntityRenderer.getOverlayCoords(state, 0.0F), partial);
    }
}
