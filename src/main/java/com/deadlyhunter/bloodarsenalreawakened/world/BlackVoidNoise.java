package com.deadlyhunter.bloodarsenalreawakened.world;

import net.minecraft.server.MinecraftServer;
import net.minecraftforge.server.ServerLifecycleHooks;

public final class BlackVoidNoise {
    public enum Region {
        BLOOD_SEA,
        ASHEN_WASTES,
        BONE_FIELDS,
        VEIN_THICKET
    }

    public record Column(int height, Region region) {}

    public static final int MIN_Y = -64;
    public static final int SEA_LEVEL = 40;
    private static final double SHORE = 0.43D;
    private static final long SALT = 0x5EEDB10DL;

    private static volatile MinecraftServer cachedServer;
    private static volatile long cachedSeed;

    private BlackVoidNoise() {}

    public static long seed() {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) return SALT;
        if (server != cachedServer) {
            cachedSeed = server.getWorldData().worldGenOptions().seed() ^ SALT;
            cachedServer = server;
        }
        return cachedSeed;
    }

    public static Column column(int x, int z, long seed) {
        double rx = x * 0.8D - z * 0.6D;
        double rz = x * 0.6D + z * 0.8D;
        double warpX = (fbm2D(x / 95.0D, z / 95.0D, seed + 91L, 2) - 0.5D) * 140.0D;
        double warpZ = (fbm2D(x / 95.0D, z / 95.0D, seed + 97L, 2) - 0.5D) * 140.0D;
        double c = fbm2D((rx + warpX) / 300.0D, (rz + warpZ) / 300.0D, seed + 11L, 4);
        double t = fbm2D((rz - warpZ) / 210.0D, (rx + warpX) / 210.0D, seed + 23L, 3);

        double land = smoothstep(SHORE - 0.03D, SHORE + 0.05D, c);
        double base = SEA_LEVEL + (c - SHORE) * 150.0D;

        double wWaste = 1.0D - smoothstep(0.40D, 0.46D, t);
        double wVein = smoothstep(0.55D, 0.61D, t);
        double wBone = Math.max(0.0D, 1.0D - wWaste - wVein);

        double waste = (fbm2D(x / 38.0D, z / 38.0D, seed + 31L, 2) - 0.5D) * 9.0D;
        double bone = (fbm2D(x / 70.0D, z / 70.0D, seed + 41L, 3) - 0.5D) * 24.0D;
        double ridge = 1.0D - Math.abs(2.0D * fbm2D(x / 36.0D, z / 36.0D, seed + 57L, 3) - 1.0D);
        double vein = (fbm2D(x / 55.0D, z / 55.0D, seed + 51L, 4) - 0.5D) * 40.0D + ridge * 16.0D;
        double seabed = (fbm2D(x / 28.0D, z / 28.0D, seed + 61L, 2) - 0.5D) * 7.0D;

        double h = base + land * (wWaste * waste + wBone * bone + wVein * vein) + (1.0D - land) * seabed;
        int height = (int) Math.round(Math.max(MIN_Y + 8, Math.min(220, h)));

        Region region;
        if (height < SEA_LEVEL - 1 || c < SHORE - 0.02D) {
            region = Region.BLOOD_SEA;
        } else if (wVein >= wWaste && wVein >= wBone) {
            region = Region.VEIN_THICKET;
        } else if (wBone >= wWaste) {
            region = Region.BONE_FIELDS;
        } else {
            region = Region.ASHEN_WASTES;
        }
        return new Column(height, region);
    }

    public static long hash(long x, long y, long z, long seed) {
        long h = seed * 6364136223846793005L + 1442695040888963407L;
        h ^= x * 0x9E3779B97F4A7C15L;
        h = Long.rotateLeft(h, 31);
        h *= 0xBF58476D1CE4E5B9L;
        h ^= y * 0xC2B2AE3D27D4EB4FL;
        h = Long.rotateLeft(h, 29);
        h *= 0x94D049BB133111EBL;
        h ^= z * 0x9E3779B97F4A7C15L;
        h = Long.rotateLeft(h, 27);
        return h;
    }

    public static double rand01(long x, long y, long z, long seed) {
        return (hash(x, y, z, seed) >>> 11) * 0x1.0p-53;
    }

    public static double val2D(double x, double z, long seed) {
        long xi = (long) Math.floor(x);
        long zi = (long) Math.floor(z);
        double sx = smooth(x - xi);
        double sz = smooth(z - zi);
        double v00 = rand01(xi, 0, zi, seed);
        double v10 = rand01(xi + 1, 0, zi, seed);
        double v01 = rand01(xi, 0, zi + 1, seed);
        double v11 = rand01(xi + 1, 0, zi + 1, seed);
        return lerp(lerp(v00, v10, sx), lerp(v01, v11, sx), sz);
    }

    public static double val3D(double x, double y, double z, long seed) {
        long xi = (long) Math.floor(x);
        long yi = (long) Math.floor(y);
        long zi = (long) Math.floor(z);
        double sx = smooth(x - xi);
        double sy = smooth(y - yi);
        double sz = smooth(z - zi);
        double x00 = lerp(rand01(xi, yi, zi, seed), rand01(xi + 1, yi, zi, seed), sx);
        double x10 = lerp(rand01(xi, yi + 1, zi, seed), rand01(xi + 1, yi + 1, zi, seed), sx);
        double x01 = lerp(rand01(xi, yi, zi + 1, seed), rand01(xi + 1, yi, zi + 1, seed), sx);
        double x11 = lerp(rand01(xi, yi + 1, zi + 1, seed), rand01(xi + 1, yi + 1, zi + 1, seed), sx);
        return lerp(lerp(x00, x10, sy), lerp(x01, x11, sy), sz);
    }

    public static double fbm2D(double x, double z, long seed, int octaves) {
        double sum = 0.0D;
        double amp = 1.0D;
        double freq = 1.0D;
        double max = 0.0D;
        for (int i = 0; i < octaves; i++) {
            sum += amp * val2D(x * freq, z * freq, seed + i * 1013L);
            max += amp;
            amp *= 0.5D;
            freq *= 2.0D;
        }
        return sum / max;
    }

    private static double smooth(double t) {
        return t * t * (3.0D - 2.0D * t);
    }

    private static double smoothstep(double edge0, double edge1, double x) {
        double t = Math.max(0.0D, Math.min(1.0D, (x - edge0) / (edge1 - edge0)));
        return smooth(t);
    }

    private static double lerp(double a, double b, double t) {
        return a + (b - a) * t;
    }
}
