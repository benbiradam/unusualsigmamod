package dev.unusualcatgirl.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.unusualcatgirl.Platform;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

/** Draws the ears, whiskers and tail as one batch with one small grey texture, plus the eyes when it is dark. */
final class CatParts {
    private static final RenderType FUR = RenderType.entityCutoutNoCull(Platform.id("textures/entity/fur.png"));
    private static final RenderType GLOW = RenderType.entityTranslucentEmissive(Platform.id("textures/entity/glow.png"));
    private static final int FULL_BRIGHT = 0xF000F0;
    private static final float PIXEL = 1.0F / 16.0F;

    private static final int SEGMENT_LENGTH = 2;
    // Thickness of each tail segment in pixels: slim at the base, fluffy in the middle, round tip.
    private static final float[] THICKNESS = {1.9F, 2.1F, 2.3F, 2.5F, 2.6F, 2.5F, 2.2F, 1.6F};

    private static final CatMesh EAR = CatMesh.ear();
    private static final CatMesh[] WHISKERS = {CatMesh.whiskers(1), CatMesh.whiskers(-1)};
    private static final ModelPart[] TAIL = new ModelPart[CatPhysics.TAIL];
    // Reused for every cat. Rendering happens on one thread only.
    private static final Quaternionf ROTATION = new Quaternionf();
    private static final int[] PALETTE = new int[3];

    static {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        for (int i = 0; i < TAIL.length; i++) {
            float t = THICKNESS[i];
            // Slightly longer than a segment, so bends never show a gap.
            root.addOrReplaceChild("tail" + i, CubeListBuilder.create().texOffs(8 * (i % 4), 32 + 8 * (i / 4))
                    .addBox(-t / 2, -t / 2, -0.4F, t, t, SEGMENT_LENGTH + 0.8F), PartPose.ZERO);
        }

        ModelPart baked = LayerDefinition.create(mesh, 64, 64).bakeRoot();
        for (int i = 0; i < TAIL.length; i++) TAIL[i] = baked.getChild("tail" + i);
    }

    private CatParts() {}

    static void render(Cats.Cat cat, ModelPart head, ModelPart body, PoseStack pose, MultiBufferSource buffers,
                       int light, int overlay, float partial) {
        VertexConsumer fur = buffers.getBuffer(FUR);
        CatPhysics physics = cat.physics;
        int color = 0xFF000000 | cat.color;

        if (head.visible) {
            PALETTE[CatMesh.FUR] = color;
            PALETTE[CatMesh.PINK] = mix(cat.color, 0xF2A7B5, 0.80F);
            PALETTE[CatMesh.WHISKER] = cat.whiskerColor;
            pose.pushPose();
            head.translateAndRotate(pose);
            for (int i = 0; i < 2; i++) { // left, right
                float side = i == 0 ? 1.0F : -1.0F; // +x is the player's left
                float earRoll = physics.earRoll(i, partial);

                pose.pushPose();
                pose.translate(side * 2.3F * PIXEL, -7.8F * PIXEL, -0.4F * PIXEL);
                pose.mulPose(ROTATION.rotationZYX(side * earRoll, side * -0.28F, physics.earPitch(i, partial)));
                EAR.draw(pose.last(), fur, light, overlay, PALETTE);
                pose.popPose();

                // Just in front of the second skin layer. They twitch together with the ears.
                pose.pushPose();
                pose.translate(side * 2.0F * PIXEL, -2.0F * PIXEL, -4.6F * PIXEL);
                pose.mulPose(ROTATION.rotationZYX(side * (0.20F - earRoll) * 0.35F, side * -0.2F, 0.0F));
                WHISKERS[i].draw(pose.last(), fur, light, overlay, PALETTE);
                pose.popPose();
            }
            pose.popPose();
        }

        if (body.visible) {
            float puff = physics.puff(partial);
            pose.pushPose();
            body.translateAndRotate(pose);
            pose.translate(0.0F, 10.6F * PIXEL, 1.6F * PIXEL);
            for (int i = 0; i < TAIL.length; i++) {
                pose.mulPose(ROTATION.rotationYXZ(physics.tailYaw(i, partial), physics.tailPitch(i, partial), 0.0F));
                boolean fluffed = puff > 0.02F;
                if (fluffed) {
                    float size = 1.0F + puff * 0.75F * Math.min(1.0F, (i + 1) / 3.0F);
                    pose.pushPose();
                    pose.scale(size, size, 1.0F);
                }
                // The last two segments get a soft second tone, like many real cats.
                int tint = i < TAIL.length - 2 ? color : tipColor(cat.color);
                ClientPlatform.draw(TAIL[i], pose, fur, light, overlay, tint);
                if (fluffed) pose.popPose();
                pose.translate(0.0F, 0.0F, SEGMENT_LENGTH * PIXEL);
            }
            pose.popPose();
        }

        // Last, because asking for another render type finishes the fur batch.
        float glow = cat.glow(partial);
        if (head.visible && glow > 0.02F && cat.eyes.cells() != 0L) {
            pose.pushPose();
            head.translateAndRotate(pose);
            renderEyes(cat.eyes, glow, pose.last(), buffers.getBuffer(GLOW), overlay);
            pose.popPose();
        }
    }

    /** Lights up the eye pixels of the skin, with a soft halo that grows with the darkness. */
    private static void renderEyes(EyeFinder.Eyes eyes, float glow, PoseStack.Pose pose, VertexConsumer out, int overlay) {
        int core = (int) (glow * 255) << 24 | eyes.color();
        int halo = (int) (glow * 80) << 24 | eyes.color();
        float grow = 0.45F * glow;
        float z = eyes.raised() ? -4.53F : -4.03F;
        for (long left = eyes.cells(); left != 0L; left &= left - 1) {
            int cell = Long.numberOfTrailingZeros(left);
            float x = cell % 8 - 4.0F, y = cell / 8 - 8.0F; // x = 0 in the skin is the player's right side
            square(pose, out, x, y, x + 1.0F, y + 1.0F, z, core, overlay);
            square(pose, out, x - grow, y - grow, x + 1.0F + grow, y + 1.0F + grow, z - 0.02F, halo, overlay);
        }
    }

    private static void square(PoseStack.Pose pose, VertexConsumer out, float x0, float y0, float x1, float y1, float z,
                               int color, int overlay) {
        Matrix4f m = pose.pose();
        for (int corner = 0; corner < 4; corner++) {
            float x = (corner == 1 || corner == 2 ? x1 : x0) * PIXEL, y = (corner < 2 ? y1 : y0) * PIXEL, w = z * PIXEL;
            ClientPlatform.vertex(out,
                    m.m00() * x + m.m10() * y + m.m20() * w + m.m30(),
                    m.m01() * x + m.m11() * y + m.m21() * w + m.m31(),
                    m.m02() * x + m.m12() * y + m.m22() * w + m.m32(),
                    color, 0.5F, 0.5F, overlay, FULL_BRIGHT, 0.0F, 1.0F, 0.0F);
        }
    }

    /** Dark fur gets a lighter tip, light fur a darker one. */
    private static int tipColor(int rgb) {
        int brightness = ((rgb >> 16 & 255) * 3 + (rgb >> 8 & 255) * 6 + (rgb & 255)) / 10;
        return brightness < 90 ? mix(rgb, 0xFFFFFF, 0.22F) : mix(rgb, 0x000000, 0.22F);
    }

    private static int mix(int a, int b, float amount) {
        int r = (int) ((a >> 16 & 255) * (1 - amount) + (b >> 16 & 255) * amount);
        int g = (int) ((a >> 8 & 255) * (1 - amount) + (b >> 8 & 255) * amount);
        int bl = (int) ((a & 255) * (1 - amount) + (b & 255) * amount);
        return 0xFF000000 | r << 16 | g << 8 | bl;
    }
}
