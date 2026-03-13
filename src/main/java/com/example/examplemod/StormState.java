package com.example.examplemod;

import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.NotNull;

public class StormState extends SavedData {
    public double x = 0;
    public double z = 0;
    public double velX = StormConfig.BASE_SPEED.get();
    public double velZ = StormConfig.BASE_SPEED.get();

    // Required factory method for 1.20 SavedData
    public static StormState load(CompoundTag tag) {
        StormState state = new StormState();
        state.x = tag.getDouble("x");
        state.z = tag.getDouble("z");
        //state.velX = tag.getDouble("velX");
        //state.velZ = tag.getDouble("velZ");
        return state;
    }

    @Override
    public @NotNull CompoundTag save(@NotNull CompoundTag tag) {
        tag.putDouble("x", x);
        tag.putDouble("z", z);
        //tag.putDouble("velX", velX);
        //tag.putDouble("velZ", velZ);
        return tag;
    }

    public static StormState get(ServerLevel level) {
        // Grabs the existing storm data, or creates a new one if it's the first time
        return level.getDataStorage().computeIfAbsent(
                StormState::load,
                StormState::new,
                "toxic_storm_data"
        );
    }

    public void tickMovement() {
        x += velX;
        z += velZ;

        double halfW = StormConfig.STORM_WIDTH.get() / 2.0;
        double halfL = StormConfig.STORM_LENGTH.get() / 2.0;

        // Bounce Logic
        if (x - halfW < StormConfig.MIN_X.get() || x + halfW > StormConfig.MAX_X.get()) {
            velX *= -1;
            x += velX; // Immediate correction
        }
        if (z - halfL < StormConfig.MIN_Z.get() || z + halfL > StormConfig.MAX_Z.get()) {
            velZ *= -1;
            z += velZ; // Immediate correction
        }

        // Mark as dirty so the server knows to save these changes to disk
        this.setDirty();
    }

    public AABB getBoundingBox() {
        double halfW = StormConfig.STORM_WIDTH.get() / 2.0;
        double halfL = StormConfig.STORM_LENGTH.get() / 2.0;
        // From bottom of world to top of world
        return new AABB(x - halfW, -64, z - halfL, x + halfW, 320, z + halfL);
    }

    public static boolean isPlayerInStorm() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return false;

        double pX = mc.player.getX();
        double pZ = mc.player.getZ();

        double sX = ClientStormData.stormX;
        double sZ = ClientStormData.stormZ;
        double halfW = StormConfig.STORM_WIDTH.get() / 2.0;
        double halfL = StormConfig.STORM_LENGTH.get() / 2.0;

        return pX >= sX - halfW && pX <= sX + halfW &&
                pZ >= sZ - halfL && pZ <= sZ + halfL;
    }
}