package dev.unusualcatgirl.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;

final class ClientPlatform {
    private ClientPlatform() {}

    static ResourceLocation skin(AbstractClientPlayer player) {
        return player.getSkin().texture();
    }

    static void draw(ModelPart part, PoseStack pose, VertexConsumer out, int light, int overlay, int argb) {
        part.render(pose, out, light, overlay, argb);
    }

    static void vertex(VertexConsumer out, float x, float y, float z, int argb, float u, float v, int overlay, int light,
                       float nx, float ny, float nz) {
        out.addVertex(x, y, z, argb, u, v, overlay, light, nx, ny, nz);
    }
}
