package com.example.examplemod;

import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;

import java.util.Random;

import static com.example.examplemod.StormState.isPlayerInStorm;

public class StormEvents {

    // --- SERVER LOGIC ---
    @Mod.EventBusSubscriber(modid = Desertpunk.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
    public static class ServerEvents {
        @SubscribeEvent
        public static void onServerTick(TickEvent.ServerTickEvent event) {
            // Ensure we only process logic once per tick, not twice (START and END phases)
            if (event.phase != TickEvent.Phase.END) return;

            // Optional: Hardcode to Overworld, or apply to all dimensions. We will use Overworld.
            ServerLevel overworld = event.getServer().getLevel(ServerLevel.OVERWORLD);
            if (overworld == null) return;

            StormState state = StormState.get(overworld);
            state.tickMovement();

            AABB stormBox = state.getBoundingBox();

            // Apply effects to players inside the AABB
            for (Player player : overworld.players()) {
                if (stormBox.contains(player.position())) {
                    // Apply poison. 100 ticks = 5 seconds. Level 1 = Poison II.
                    // We only re-apply it if they don't have it or it's running out to avoid lag.
                    if (!player.hasEffect(MobEffects.POISON) || player.getEffect(MobEffects.POISON).getDuration() < 20) {
                        player.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 1, false, true));
                        player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 100, 0, false, true)); // Adds nausea for effect
                    }
                }
            }

            // Sync with all clients every 5 ticks to save network bandwidth
            if (overworld.getGameTime() % 5 == 0) {
                StormNetwork.INSTANCE.send(PacketDistributor.ALL.noArg(), new StormNetwork.SyncStormPacket(state.x, state.z));
            }
        }
    }

    // --- CLIENT LOGIC ---
    @Mod.EventBusSubscriber(modid = Desertpunk.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
    public static class ClientEvents {
        private static final Random random = new Random();

        @SubscribeEvent
        public static void onClientTick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END) return;

            Minecraft mc = Minecraft.getInstance();
            if (mc.level == null || mc.player == null) return;

            double x = ClientStormData.stormX;
            double z = ClientStormData.stormZ;
            double halfW = StormConfig.STORM_WIDTH.get() / 2.0;
            double halfL = StormConfig.STORM_LENGTH.get() / 2.0;

            // Spawn perimeter wall particles
            // We spawn them relative to the player's Y level so they form a visible "wall" in front of the player
            double playerY = mc.player.getY();

            for (int i = 0; i < 100; i++) {
                int edge = random.nextInt(4);
                double pX = 0, pZ = 0;
                double randPos = random.nextDouble();

                // Pick a random spot on one of the 4 borders
                switch (edge) {
                    case 0 -> { pX = x - halfW + (randPos * StormConfig.STORM_WIDTH.get()); pZ = z - halfL; } // North edge
                    case 1 -> { pX = x - halfW + (randPos * StormConfig.STORM_WIDTH.get()); pZ = z + halfL; } // South edge
                    case 2 -> { pX = x - halfW; pZ = z - halfL + (randPos * StormConfig.STORM_LENGTH.get()); } // West edge
                    case 3 -> { pX = x + halfW; pZ = z - halfL + (randPos * StormConfig.STORM_LENGTH.get()); } // East edge
                }

                // Vary the Y height heavily so it looks like a towering storm wall
                double pY = playerY + (random.nextDouble() * 30 - 10);

                // Add nasty looking particles
                mc.level.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, pX, pY, pZ, 0, 0.05, 0);
                mc.level.addParticle(ParticleTypes.SQUID_INK, pX, pY, pZ, 0, 0, 0);
                if (random.nextBoolean()) {
                    mc.level.addParticle(ParticleTypes.ENTITY_EFFECT, pX, pY, pZ, 0.2, 0.8, 0.2); // Greenish tint
                }
            }
        }

        @SubscribeEvent
        public static void onFogColor(ViewportEvent.ComputeFogColor event) {
            if (isPlayerInStorm()) {
                // Set to a toxic mustard/green color
                event.setRed(0.4f);
                event.setGreen(0.6f);
                event.setBlue(0.1f);
            }
        }

        // 2. Change the Fog Density (Thickness)
        @SubscribeEvent
        public static void onFogRender(ViewportEvent.RenderFog event) {
            if (isPlayerInStorm()) {
                // Bring the fog incredibly close to the player to obscure vision
                event.setNearPlaneDistance(10.0f);
                event.setFarPlaneDistance(50.0f); // 50 blocks of visibility

                // Tells Forge to use our custom distance values instead of the default chunk rendering
                event.setCanceled(true);
            }
        }
    }


}