package dev.unusualcatgirl.client;

import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CatPhysicsTest {
    private static float tailYaw(CatPhysics cat) {
        float sum = 0;
        for (int i = 0; i < CatPhysics.TAIL; i++) sum += cat.tailYaw(i, 1.0F);
        return sum;
    }

    private static float tailPitch(CatPhysics cat) {
        float sum = 0;
        for (int i = 0; i < CatPhysics.TAIL; i++) sum += cat.tailPitch(i, 1.0F);
        return sum;
    }

    /** Two cats with the same seed fidget identically, so any difference comes from the movement. */
    private static CatPhysics[] twins() {
        return new CatPhysics[] {new CatPhysics(7), new CatPhysics(7)};
    }

    @Test
    void tailLagsBehindATurn() {
        CatPhysics[] cat = twins();
        CatPhysics.Motion turning = new CatPhysics.Motion();
        turning.bodyTurn = 0.4F; // to the right
        for (int i = 0; i < 3; i++) {
            cat[0].tick(turning);
            cat[1].tick(new CatPhysics.Motion());
        }
        assertTrue(tailYaw(cat[0]) < tailYaw(cat[1]) - 0.2F);
    }

    @Test
    void tailLiftsWhileFalling() {
        CatPhysics[] cat = twins();
        CatPhysics.Motion falling = new CatPhysics.Motion();
        falling.up = -0.8F;
        for (int i = 0; i < 20; i++) {
            cat[0].tick(falling);
            cat[1].tick(new CatPhysics.Motion());
        }
        assertTrue(tailPitch(cat[0]) > tailPitch(cat[1]) + 0.3F);
    }

    @Test
    void jiggleFadesOut() {
        CatPhysics[] cat = twins();
        CatPhysics.Motion jump = new CatPhysics.Motion();
        jump.up = 0.42F;
        cat[0].tick(jump);
        cat[1].tick(new CatPhysics.Motion());
        assertTrue(Math.abs(cat[0].earRoll(0, 1) - cat[1].earRoll(0, 1)) > 0.05F, "ears should bounce");
        for (int i = 0; i < 200; i++) {
            cat[0].tick(new CatPhysics.Motion());
            cat[1].tick(new CatPhysics.Motion());
        }
        assertEquals(cat[1].earRoll(0, 1), cat[0].earRoll(0, 1), 0.01F);
        assertEquals(tailPitch(cat[1]), tailPitch(cat[0]), 0.05F);
    }

    @Test
    void puffsUpWhenHurtAndCalmsDown() {
        CatPhysics cat = new CatPhysics(1);
        CatPhysics.Motion hurt = new CatPhysics.Motion();
        hurt.hurt = true;
        for (int i = 0; i < 20; i++) cat.tick(hurt);
        assertTrue(cat.puff(1) > 0.8F);
        for (int i = 0; i < 200; i++) cat.tick(new CatPhysics.Motion());
        assertEquals(0.0F, cat.puff(1), 0.01F);
    }

    @Test
    void survivesNonsense() {
        CatPhysics cat = new CatPhysics(3);
        CatPhysics.Motion m = new CatPhysics.Motion();
        Random random = new Random(3);
        for (int i = 0; i < 20_000; i++) {
            m.pose = CatPhysics.Pose.values()[random.nextInt(5)];
            m.forward = random.nextInt(50) == 0 ? Float.NaN : (random.nextFloat() - 0.5F) * 1000;
            m.left = random.nextInt(50) == 0 ? Float.POSITIVE_INFINITY : (random.nextFloat() - 0.5F) * 1000;
            m.up = (random.nextFloat() - 0.5F) * 1000;
            m.bodyTurn = (random.nextFloat() - 0.5F) * 6;
            m.headTurn = m.bodyTurn;
            m.jiggle = 3.0F;
            cat.tick(m);
            for (int s = 0; s < CatPhysics.TAIL; s++) {
                assertTrue(Math.abs(cat.tailYaw(s, 0.5F)) <= 0.86F);
                assertTrue(Math.abs(cat.tailPitch(s, 0.5F)) <= 1.71F);
            }
            assertTrue(Math.abs(cat.earRoll(0, 0.5F)) <= 1.41F);
        }
    }
}
