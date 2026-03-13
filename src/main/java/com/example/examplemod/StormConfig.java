package com.example.examplemod;

import net.minecraftforge.common.ForgeConfigSpec;

public class StormConfig {
    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.DoubleValue STORM_WIDTH;
    public static final ForgeConfigSpec.DoubleValue STORM_LENGTH;
    public static final ForgeConfigSpec.DoubleValue MIN_X;
    public static final ForgeConfigSpec.DoubleValue MAX_X;
    public static final ForgeConfigSpec.DoubleValue MIN_Z;
    public static final ForgeConfigSpec.DoubleValue MAX_Z;
    public static final ForgeConfigSpec.DoubleValue BASE_SPEED;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        builder.push("Storm Dimensions");
        STORM_WIDTH = builder.comment("Width of the storm (X axis)").defineInRange("width", 200.0, 10.0, 10000.0);
        STORM_LENGTH = builder.comment("Length of the storm (Z axis)").defineInRange("length", 200.0, 10.0, 10000.0);
        builder.pop();

        builder.push("Map Bounds");
        MIN_X = builder.comment("Minimum X coordinate the storm can reach before bouncing").defineInRange("minX", -2000.0, -30000000.0, 30000000.0);
        MAX_X = builder.comment("Maximum X coordinate the storm can reach before bouncing").defineInRange("maxX", 2000.0, -30000000.0, 30000000.0);
        MIN_Z = builder.comment("Minimum Z coordinate the storm can reach before bouncing").defineInRange("minZ", -2000.0, -30000000.0, 30000000.0);
        MAX_Z = builder.comment("Maximum Z coordinate the storm can reach before bouncing").defineInRange("maxZ", 2000.0, -30000000.0, 30000000.0);
        builder.pop();

        builder.push("Movement");
        BASE_SPEED = builder.comment("Base movement speed per tick").defineInRange("speed", 0.000001, 0.000001, 10.0);
        builder.pop();

        SPEC = builder.build();
    }
}


