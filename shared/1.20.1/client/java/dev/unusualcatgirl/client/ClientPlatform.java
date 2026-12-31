package dev.unusualcatgirl.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;

final class ClientPlatform {
    private ClientPlatform() {}

    static ResourceLocation skin(AbstractClientPlayer player) {
        return player.getSkinTextureLocation();
    }

    static void draw(ModelPart part, PoseStack pose, VertexConsumer out, int light, int overlay, int argb) {
        part.render(pose, out, light, overlay, (argb >> 16 & 255) / 255.0F, (argb >> 8 & 255) / 255.0F,
                (argb & 255) / 255.0F, (argb >>> 24) / 255.0F);
    }

    static void vertex(VertexConsumer out, float x, float y, float z, int argb, float u, float v, int overlay, int light,
                       float nx, float ny, float nz) {
        out.vertex(x, y, z, (argb >> 16 & 255) / 255.0F, (argb >> 8 & 255) / 255.0F, (argb & 255) / 255.0F,
                (argb >>> 24) / 255.0F, u, v, overlay, light, nx, ny, nz);
    }
}
