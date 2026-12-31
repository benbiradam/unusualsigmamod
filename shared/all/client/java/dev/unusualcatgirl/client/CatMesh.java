package dev.unusualcatgirl.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * Blocky shapes with a curve, which Minecraft's boxes cannot do: the ears and the whiskers. A mesh is computed once
 * when the game starts and is only copied to the screen afterwards. Units are skin pixels, y points down.
 */
final class CatMesh {
    /** Which colour of the palette a face uses. */
    static final int FUR = 0, PINK = 1, WHISKER = 2;

    private static final int STRIDE = 8; // x y z, normal x y z, u v

    private final float[] vertices;
    private final byte[] faceColors;

    private int size, faces; // only used while building

    private CatMesh(int faceCount) {
        vertices = new float[faceCount * 4 * STRIDE];
        faceColors = new byte[faceCount];
    }

    void draw(PoseStack.Pose pose, VertexConsumer out, int light, int overlay, int[] palette) {
        Matrix4f m = pose.pose();
        Matrix3f n = pose.normal();
        float[] d = vertices;
        for (int face = 0, i = 0; face < faceColors.length; face++) {
            int color = palette[faceColors[face]];
            for (int corner = 0; corner < 4; corner++, i += STRIDE) {
                float x = d[i], y = d[i + 1], z = d[i + 2], nx = d[i + 3], ny = d[i + 4], nz = d[i + 5];
                ClientPlatform.vertex(out,
                        m.m00() * x + m.m10() * y + m.m20() * z + m.m30(),
                        m.m01() * x + m.m11() * y + m.m21() * z + m.m31(),
                        m.m02() * x + m.m12() * y + m.m22() * z + m.m32(),
                        color, d[i + 6], d[i + 7], overlay, light,
                        n.m00() * nx + n.m10() * ny + n.m20() * nz,
                        n.m01() * nx + n.m11() * ny + n.m21() * nz,
                        n.m02() * nx + n.m12() * ny + n.m22() * nz);
            }
        }
    }

    /**
     * A chunky slab with flat faces. The sides go up in three straight pieces that lean in more and more,
     * so the outline is curved without looking round.
     */
    static CatMesh ear() {
        float[] height = {0.0F, 1.3F, 2.9F, 4.2F};
        float[] half = {2.25F, 2.0F, 1.2F, 0.3F};
        float[] pink = {1.3F, 1.1F, 0.4F}; // the inside stops below the tip
        float front = -0.6F, back = 0.6F;
        int rows = half.length - 1;

        CatMesh mesh = new CatMesh(rows * 4 + (pink.length - 1) * 2 + 1);
        for (int r = 0; r < rows; r++) {
            float y0 = -height[r], y1 = -height[r + 1], w0 = half[r], w1 = half[r + 1];
            if (r < pink.length - 1) {
                float p0 = pink[r], p1 = pink[r + 1];
                mesh.quad(FUR, -w0, y0, front, -p0, y0, front, -p1, y1, front, -w1, y1, front);
                mesh.quad(PINK, -p0, y0, front, p0, y0, front, p1, y1, front, -p1, y1, front);
                mesh.quad(FUR, p0, y0, front, w0, y0, front, w1, y1, front, p1, y1, front);
            } else {
                mesh.quad(FUR, -w0, y0, front, w0, y0, front, w1, y1, front, -w1, y1, front);
            }
            mesh.quad(FUR, w0, y0, back, -w0, y0, back, -w1, y1, back, w1, y1, back);
            mesh.quad(FUR, w0, y0, front, w0, y0, back, w1, y1, back, w1, y1, front);
            mesh.quad(FUR, -w0, y0, back, -w0, y0, front, -w1, y1, front, -w1, y1, back);
        }
        float top = -height[rows], tip = half[rows];
        mesh.quad(FUR, -tip, top, front, tip, top, front, tip, top, back, -tip, top, back);
        return mesh;
    }

    /** Two flat whiskers for one cheek: chunky little squares that step along a curve. @param side 1 = left, -1 = right */
    static CatMesh whiskers(int side) {
        float[][] steps = {{-0.55F, -0.85F, -0.95F}, {0.45F, 0.75F, 1.15F}};
        float length = 1.1F, half = 0.2F;
        CatMesh mesh = new CatMesh(steps.length * 3);
        for (float[] whisker : steps) {
            for (int k = 0; k < whisker.length; k++) {
                float x0 = side * k * length, x1 = side * (k + 1) * length, y = whisker[k];
                mesh.quad(WHISKER, x0, y + half, 0, x1, y + half, 0, x1, y - half, 0, x0, y - half, 0);
            }
        }
        return mesh;
    }

    /** One flat face. The corners go around it, starting at the bottom. */
    private void quad(int color, float... p) {
        faceColors[faces++] = (byte) color;
        float ax = p[3] - p[0], ay = p[4] - p[1], az = p[5] - p[2];
        float bx = p[9] - p[0], by = p[10] - p[1], bz = p[11] - p[2];
        float nx = ay * bz - az * by, ny = az * bx - ax * bz, nz = ax * by - ay * bx;
        float length = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
        boolean side = Math.abs(nx) > Math.abs(nz);
        if (color == WHISKER) { // both cheeks get the same light
            nx = ny = 0.0F;
            nz = -length;
        }
        for (int i = 0; i < 12; i += 3) {
            // One texture pixel per skin pixel, like the rest of the player. Whiskers use the plain white corner.
            float u = color == WHISKER ? 63 : 8 + (side ? p[i + 2] : p[i]);
            float v = color == WHISKER ? 63 : 12 + p[i + 1];
            float[] vertex = {p[i] / 16, p[i + 1] / 16, p[i + 2] / 16, nx / length, ny / length, nz / length, u / 64, v / 64};
            System.arraycopy(vertex, 0, vertices, size, STRIDE);
            size += STRIDE;
        }
    }
}
