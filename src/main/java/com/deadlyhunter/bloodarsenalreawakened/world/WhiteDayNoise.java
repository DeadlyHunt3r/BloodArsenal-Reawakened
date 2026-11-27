package com.deadlyhunter.bloodarsenalreawakened.world;

import static com.deadlyhunter.bloodarsenalreawakened.world.BlackVoidNoise.fbm2D;

public final class WhiteDayNoise {
    public enum Region {
        LIGHT_SEA,
        HALLOWED_HIGHLANDS,
        FEATHER_FIELDS,
        CRYSTAL_GROVES
    }

    public record Column(Region region, boolean island, int top, int bottom, int cloudTop) {
        public int surface() {
            if (island) return top;
            if (cloudTop > 0) return cloudTop;
            return LIGHT_SEA_LEVEL;
        }
    }

    public static final int MIN_Y = -64;
    public static final int LIGHT_SEA_LEVEL = 12;
    public static final int CLOUD_LEVEL = 34;
    private static final long SALT = 0x5EEDD4A1L;

    private WhiteDayNoise() {}

    public static long seed() {
        return BlackVoidNoise.seed() ^ SALT;
    }

    public static Column column(int x, int z, long seed) {
        double rx = x * 0.8D - z * 0.6D;
        double rz = x * 0.6D + z * 0.8D;
        double warpX = (fbm2D(x / 80.0D, z / 80.0D, seed + 91L, 2) - 0.5D) * 120.0D;
        double warpZ = (fbm2D(x / 80.0D, z / 80.0D, seed + 97L, 2) - 0.5D) * 120.0D;

        double m = fbm2D((rx + warpX) / 170.0D, (rz + warpZ) / 170.0D, seed + 11L, 4);
        double mask = smoothstep(0.54D, 0.63D, m);
        double shard = fbm2D(x / 38.0D, z / 38.0D, seed + 71L, 2);
        double shardMask = smoothstep(0.72D, 0.8D, shard) * (1.0D - smoothstep(0.42D, 0.5D, m));

        double t = fbm2D((rz - warpZ) / 230.0D, (rx + warpX) / 230.0D, seed + 23L, 3);
        double wHigh = 1.0D - smoothstep(0.42D, 0.48D, t);
        double wCrystal = smoothstep(0.55D, 0.61D, t);
        double wFeather = Math.max(0.0D, 1.0D - wHigh - wCrystal);

        if (mask > 0.04D) {
            double terrace = Math.floor((fbm2D(x / 46.0D, z / 46.0D, seed + 31L, 3) - 0.5D) * 16.0D / 3.0D) * 3.0D;
            double hills = (fbm2D(x / 34.0D, z / 34.0D, seed + 41L, 3) - 0.5D) * 26.0D;
            double meadow = (fbm2D(x / 60.0D, z / 60.0D, seed + 51L, 3) - 0.5D) * 10.0D;
            double detail = wHigh * terrace + wCrystal * hills + wFeather * meadow;
            int top = (int) Math.round(84.0D + mask * 18.0D + detail * mask);
            double thickness = mask * (26.0D + fbm2D(x / 22.0D, z / 22.0D, seed + 61L, 2) * 26.0D) + 2.0D;
            int bottom = (int) Math.round(top - thickness);
            Region region = wCrystal >= wHigh && wCrystal >= wFeather ? Region.CRYSTAL_GROVES
                    : wHigh >= wFeather ? Region.HALLOWED_HIGHLANDS : Region.FEATHER_FIELDS;
            return new Column(region, true, top, bottom, 0);
        }
        if (shardMask > 0.05D) {
            int top = (int) Math.round(58.0D + fbm2D(x / 120.0D, z / 120.0D, seed + 81L, 2) * 40.0D);
            int bottom = (int) Math.round(top - 2.0D - shardMask * 14.0D);
            return new Column(Region.LIGHT_SEA, true, top, bottom, 0);
        }
        double cloud = fbm2D(x / 28.0D, z / 28.0D, seed + 101L, 3);
        int cloudTop = cloud > 0.6D ? CLOUD_LEVEL + (cloud > 0.68D ? 1 : 0) : 0;
        return new Column(Region.LIGHT_SEA, false, 0, 0, cloudTop);
    }

    private static double smoothstep(double edge0, double edge1, double x) {
        double t = Math.max(0.0D, Math.min(1.0D, (x - edge0) / (edge1 - edge0)));
        return t * t * (3.0D - 2.0D * t);
    }
}
