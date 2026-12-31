package dev.unusualcatgirl.client;

/**
 * The jiggle. Every joint of the tail and both ears is a damped spring that chases a target pose.
 *
 * <p>All springs live in flat arrays that are allocated once per player. A tick is a few dozen
 * multiplications and creates no garbage. This class knows nothing about Minecraft, so it can be tested alone.
 *
 * <p>Angles are radians in model space: positive tail pitch lifts the tail, positive yaw swings it to the
 * player's left.
 */
final class CatPhysics {
    public static final int TAIL = 8;

    private static final int PITCH = 0;
    private static final int YAW = TAIL;
    private static final int EAR_PITCH = TAIL * 2; // left, right
    private static final int EAR_ROLL = EAR_PITCH + 2; // left, right, positive = outwards
    private static final int PUFF = EAR_ROLL + 2;
    private static final int SPRINGS = PUFF + 1;

    public enum Pose { STANDING, SNEAKING, FLAT, SITTING, SLEEPING }

    /** How the player moved during this tick, in the player's own frame. Reused, so nothing is allocated. */
    public static final class Motion {
        public Pose pose = Pose.STANDING;
        /** Blocks per tick. */
        public float forward, left, up;
        /** Radians per tick, positive = turning right. */
        public float bodyTurn, headTurn;
        /** Radians per tick, positive = looking down. */
        public float headNod;
        /** Walk cycle, and how strongly the player is walking (0 to 1). */
        public float stride, strideAmount;
        /** Just got hurt, or is about to die. */
        public boolean hurt, weak;
        /** Multiplier for the bounciness. */
        public float jiggle = 1.0F;
    }

    // Resting curve of a relaxed cat: down from the back, then the tip curls up again.
    private static final float[] RELAXED = {-0.95F, 0.02F, 0.10F, 0.22F, 0.30F, 0.32F, 0.28F, 0.22F};
    // Streaming behind a running cat.
    private static final float[] RUNNING = {-0.08F, 0.08F, 0.06F, 0.02F, 0.00F, 0.02F, 0.08F, 0.12F};
    // Low and stretched out, like a cat that is about to pounce.
    private static final float[] HUNTING = {-0.95F, 0.16F, 0.12F, 0.06F, 0.04F, 0.06F, 0.12F, 0.16F};
    // The body lies flat (swimming, crawling, gliding), so "behind" is towards the feet.
    private static final float[] FLAT = {-1.30F, 0.02F, 0.02F, 0.02F, 0.04F, 0.05F, 0.06F, 0.06F};
    // Resting on the seat, tip up.
    private static final float[] SITTING = {-0.35F, 0.02F, 0.04F, 0.10F, 0.18F, 0.26F, 0.30F, 0.30F};

    private final float[] position = new float[SPRINGS];
    private final float[] previous = new float[SPRINGS];
    private final float[] velocity = new float[SPRINGS];
    private final float[] target = new float[SPRINGS];

    private int random;
    private int scaredTicks;
    private float sway;
    private float lastForward, lastLeft, lastUp;

    public CatPhysics(int seed) {
        random = seed * 0x9E3779B9 | 1;
        sway = nextFloat() * 6.28F;
        aim(new Motion(), 0.0F);
        System.arraycopy(target, 0, position, 0, SPRINGS);
        System.arraycopy(target, 0, previous, 0, SPRINGS);
    }

    public void tick(Motion m) {
        System.arraycopy(position, 0, previous, 0, SPRINGS);

        // Teleports and lag spikes must not launch the tail into orbit.
        float forward = clamp(m.forward, 1.5F), left = clamp(m.left, 1.5F), up = clamp(m.up, 1.5F);
        float accelLeft = left - lastLeft, accelForward = forward - lastForward, accelUp = up - lastUp;
        lastForward = forward;
        lastLeft = left;
        lastUp = up;

        if (m.hurt) scaredTicks = 50;
        else if (scaredTicks > 0) scaredTicks--;

        aim(m, up);
        push(m, accelForward, accelLeft, accelUp);
        fidget(m);

        for (int i = 0; i < SPRINGS; i++) {
            float stiffness, damping;
            if (i < EAR_PITCH) {
                // The tip is looser than the base, so motion travels down the tail like a whip.
                float tip = (i % TAIL) / (float) (TAIL - 1);
                stiffness = 0.24F - 0.12F * tip;
                damping = 0.30F - 0.12F * tip;
            } else if (i < PUFF) {
                stiffness = 0.42F;
                damping = 0.34F;
            } else {
                stiffness = 0.10F;
                damping = 0.55F;
            }
            float v = velocity[i] + (target[i] - position[i]) * stiffness;
            v = clamp(v * (1.0F - damping), 0.6F);
            velocity[i] = v;
            float limit = i == 0 ? 1.7F : i < EAR_PITCH ? 0.85F : 1.4F;
            position[i] = clamp(position[i] + v, limit);
        }
    }

    /** Where every joint wants to be. */
    private void aim(Motion m, float up) {
        boolean scared = scaredTicks > 0 || m.weak;
        float speed = Math.min(1.0F, Math.abs(m.forward) * 4.5F);
        float[] pose = switch (m.pose) {
            case SNEAKING -> HUNTING;
            case FLAT -> FLAT;
            case SITTING, SLEEPING -> SITTING;
            case STANDING -> RELAXED;
        };

        // Awake cats sway slowly. A scared or hunting cat lashes its tail faster.
        sway += scared ? 0.42F : m.pose == Pose.SNEAKING ? 0.20F : 0.09F;
        if (sway > 628.3185F) sway -= 628.3185F;
        float swayAmount = m.pose == Pose.SLEEPING ? 0.0F : scared ? 0.13F : 0.09F;

        // Falling air lifts the tail, jumping presses it down.
        float air = clamp(-up * 0.35F, 0.28F);

        for (int i = 0; i < TAIL; i++) {
            float along = (i + 1) / (float) TAIL;
            float pitch = pose[i];
            if (m.pose == Pose.STANDING) pitch += (RUNNING[i] - pitch) * speed;
            target[PITCH + i] = pitch + air * (1.0F - along * 0.5F) + 0.03F * sin(sway * 0.7F - i * 0.5F);
            target[YAW + i] = m.pose == Pose.SLEEPING
                    ? 0.36F // curled up
                    : swayAmount * (0.4F + along) * sin(sway - i * 0.55F);
        }

        // Ears: forward when curious, sideways and back ("airplane ears") when scared.
        float earPitch = scared ? -0.55F : m.pose == Pose.SLEEPING ? -0.25F : m.pose == Pose.SNEAKING ? 0.12F : 0.0F;
        float earRoll = scared ? 0.75F : m.pose == Pose.SLEEPING ? 0.35F : 0.20F;
        earPitch -= Math.max(0.0F, m.forward) * 0.45F; // wind
        for (int ear = 0; ear < 2; ear++) {
            target[EAR_PITCH + ear] = earPitch;
            target[EAR_ROLL + ear] = earRoll + clamp(-up * 0.2F, 0.2F);
        }
        target[PUFF] = scaredTicks > 0 ? 1.0F : 0.0F;
    }

    /** Inertia: when the body speeds up, turns or stops, the soft parts lag behind. */
    private void push(Motion m, float accelForward, float accelLeft, float accelUp) {
        float j = m.jiggle;
        float turn = clamp(m.bodyTurn, 0.8F);
        float step = m.strideAmount * j;
        for (int i = 0; i < TAIL; i++) {
            float along = (i + 1) / (float) TAIL;
            velocity[YAW + i] += j * (-turn * 0.16F - accelLeft * 0.5F) * (0.5F + along)
                    + step * 0.030F * sin(m.stride * 0.6662F - i * 0.5F);
            velocity[PITCH + i] += j * (-accelUp * 0.30F + accelForward * 0.22F) * (0.5F + along)
                    + step * 0.022F * sin(m.stride * 1.3324F - i * 0.6F);
        }

        float headTurn = clamp(m.headTurn, 0.8F);
        float bounce = step * 0.050F * sin(m.stride * 1.3324F);
        float pitch = j * (accelUp * -0.35F - accelForward * 0.55F + clamp(m.headNod, 0.8F) * -0.30F) + bounce;
        float roll = j * (-accelUp * 0.45F) + bounce;
        velocity[EAR_PITCH] += pitch;
        velocity[EAR_PITCH + 1] += pitch;
        // Turning right throws both ears to the left: the left one outwards, the right one inwards.
        velocity[EAR_ROLL] += roll + j * headTurn * 0.22F;
        velocity[EAR_ROLL + 1] += roll - j * headTurn * 0.22F;
    }

    /** Cats are never completely still. */
    private void fidget(Motion m) {
        if (nextInt(110) == 0) { // ear flick
            int ear = nextInt(2);
            velocity[EAR_ROLL + ear] += 0.45F;
            velocity[EAR_PITCH + ear] -= 0.30F;
        }
        if (m.pose != Pose.SLEEPING && nextInt(m.pose == Pose.SNEAKING ? 25 : 90) == 0) { // tail tip flick
            float flick = nextInt(2) == 0 ? 0.22F : -0.22F;
            for (int i = TAIL - 3; i < TAIL; i++) velocity[YAW + i] += flick;
        }
    }

    public float tailPitch(int segment, float partial) {
        return lerp(PITCH + segment, partial);
    }

    public float tailYaw(int segment, float partial) {
        return lerp(YAW + segment, partial);
    }

    /** @param ear 0 = left, 1 = right */
    public float earPitch(int ear, float partial) {
        return lerp(EAR_PITCH + ear, partial);
    }

    public float earRoll(int ear, float partial) {
        return lerp(EAR_ROLL + ear, partial);
    }

    /** 0 = sleek, 1 = bottle brush. */
    public float puff(float partial) {
        return lerp(PUFF, partial);
    }

    private float lerp(int i, float partial) {
        return previous[i] + (position[i] - previous[i]) * partial;
    }

    private static float sin(float x) {
        return (float) Math.sin(x);
    }

    private static float clamp(float value, float limit) {
        // Written so that NaN becomes 0 instead of breaking the tail forever.
        return value > limit ? limit : value < -limit ? -limit : value == value ? value : 0.0F;
    }

    private int nextInt(int bound) {
        random ^= random << 13;
        random ^= random >>> 17;
        random ^= random << 5;
        return (random >>> 1) % bound;
    }

    private float nextFloat() {
        return nextInt(1 << 16) / 65536.0F;
    }
}
