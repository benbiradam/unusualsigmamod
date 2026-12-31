package dev.unusualsigma.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * Smooth shapes that Minecraft's boxes cannot do: the curved ears and the flat whiskers. A mesh is computed once
 * when the game starts and is only copied to the screen afterwards. Units are skin pixels, y points down.
 */
final class CatMesh {
    /** Which colour of the palette a face uses. */
    static final int FUR = 0, PINK = 1, WHISKER = 2;

    private static final int STRIDE = 8; // x y z, normal x y z, u v

    // Rows are closer together near the tip, where the outline bends the most.
    private static final float[] EAR_ROWS = {0.0F, 0.22F, 0.43F, 0.62F, 0.78F, 0.90F, 0.97F, 1.0F};
    private static final float[] EAR_COLUMNS = {-1.0F, -0.68F, 0.0F, 0.68F, 1.0F};
    private static final float EAR_HALF_WIDTH = 2.3F, EAR_HEIGHT = 4.1F;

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

    // --- ear ----------------------------------------------------------------------------------

    /** A cupped ear: hollow and pink in front, round and furry behind, with curved sides and a soft tip. */
    static CatMesh ear() {
        int rows = EAR_ROWS.length - 1, columns = EAR_COLUMNS.length - 1;
        CatMesh mesh = new CatMesh(rows * columns * 2);
        for (int side = 0; side < 2; side++) {
            boolean back = side == 1;
            for (int r = 0; r < rows; r++) {
                for (int c = 0; c < columns; c++) {
                    float h0 = EAR_ROWS[r], h1 = EAR_ROWS[r + 1], c0 = EAR_COLUMNS[c], c1 = EAR_COLUMNS[c + 1];
                    boolean inside = !back && c > 0 && c < columns - 1 && r < rows - 2;
                    mesh.faceColors[mesh.faces++] = (byte) (inside ? PINK : FUR);
                    mesh.earVertex(c0, h0, back);
                    mesh.earVertex(c1, h0, back);
                    mesh.earVertex(c1, h1, back);
                    mesh.earVertex(c0, h1, back);
                }
            }
        }
        return mesh;
    }

    private void earVertex(float across, float up, boolean back) {
        float[] p = earPoint(across, up, back);
        // The normal comes from two tiny steps along the surface.
        float e = 0.02F;
        float[] a = earPoint(across - e, up, back), b = earPoint(across + e, up, back);
        float[] c = earPoint(across, Math.max(0.0F, up - e), back), d = earPoint(across, Math.min(0.985F, up + e), back);
        float ux = b[0] - a[0], uy = b[1] - a[1], uz = b[2] - a[2];
        float vx = d[0] - c[0], vy = d[1] - c[1], vz = d[2] - c[2];
        float nx = uy * vz - uz * vy, ny = uz * vx - ux * vz, nz = ux * vy - uy * vx;
        float length = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
        if (length < 1.0E-6F) {
            nx = ny = 0.0F;
            nz = length = 1.0F;
        }
        float sign = (nz > 0) == back ? 1.0F : -1.0F; // front faces -z, back faces +z
        add(p, sign * nx / length, sign * ny / length, sign * nz / length,
                (8 + p[0] * 2) / 64.0F, (12 + p[1] * 2) / 64.0F);
    }

    /** @param across -1 to 1 between the edges, @param up 0 at the head to 1 at the tip */
    private static float[] earPoint(float across, float up, boolean back) {
        float half = EAR_HALF_WIDTH * (float) Math.pow(Math.max(0.0, 1.0 - Math.pow(up, 1.45)), 0.78);
        float bowl = Math.max(0.0F, 1.0F - across * across) * (1.0F - 0.75F * up);
        return new float[] {across * half, -up * EAR_HEIGHT, bowl * (back ? 1.25F : 0.60F)};
    }

    // --- whiskers -----------------------------------------------------------------------------

    /** Three flat, slightly drooping whiskers for one cheek. @param side 1 = left, -1 = right */
    static CatMesh whiskers(int side) {
        int pieces = 3;
        CatMesh mesh = new CatMesh(3 * pieces);
        for (int i = 0; i < 3; i++) {
            float slope = (i - 1) * 0.24F, start = (i - 1) * 0.55F, length = i == 1 ? 4.6F : 4.1F;
            for (int k = 0; k < pieces; k++) {
                mesh.faceColors[mesh.faces++] = WHISKER;
                float t0 = k / (float) pieces, t1 = (k + 1) / (float) pieces;
                mesh.whiskerEdge(side, t0, length, start, slope, 1);
                mesh.whiskerEdge(side, t1, length, start, slope, -1);
            }
        }
        return mesh;
    }

    private void whiskerEdge(int side, float t, float length, float start, float slope, int direction) {
        float x = side * t * length;
        float y = start + slope * t * length + 0.55F * t * t; // droops towards the end
        float z = 0.9F * t * t; // swept back a little, so they also show from the side
        float half = 0.11F * (1.0F - 0.65F * t);
        for (int e = direction; Math.abs(e) <= 1; e -= 2 * direction) {
            add(new float[] {x, y + e * half, z}, 0.0F, 0.0F, -1.0F, 63 / 64.0F, 63 / 64.0F);
        }
    }

    private void add(float[] p, float nx, float ny, float nz, float u, float v) {
        float[] vertex = {p[0] / 16.0F, p[1] / 16.0F, p[2] / 16.0F, nx, ny, nz, u, v};
        System.arraycopy(vertex, 0, vertices, size, STRIDE);
        size += STRIDE;
    }
}
