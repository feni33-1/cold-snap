package com.feni33.coldsnap.event;

import com.feni33.coldsnap.effect.ModEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Computes how cold a player is and applies the matching effect.
 *
 * The model is deliberately small: one number, "warmth", that sources raise and drains that
 * lower. There is no thirst bar and no hunger-style HUD - a warning message appears only when
 * the player is actually in trouble.
 *
 * TODO(26.3): confirm the tick event class and method names against the 26.3 sources -
 * PlayerTickEvent.Post with getEntity() is the 1.21 shape and may have moved.
 */
public final class TemperatureHandler {

    private TemperatureHandler() {
    }

    /** How far from a heat source the player still counts as warm. */
    private static final double HEAT_SOURCE_RADIUS = 6.0D;

    /** Scan box used to find nearby heat sources. */
    private static final int HEAT_SCAN_RANGE = 6;

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (player.isCreative() || player.isSpectator()) {
            return;
        }

        // Recompute at most once a second.
        if (player.tickCount % 20 != 0) {
            return;
        }

        ServerLevel level = player.serverLevel();
        int warmth = computeWarmth(level, player);

        if (warmth <= 0) {
            applyCold(player, 0);
        } else if (warmth >= 4) {
            applyWarmth(player);
        } else {
            clearColdGradually(player);
        }
    }

    /**
     * Higher is warmer. Zero or below means the player is losing heat.
     *
     * This is pure logic with no 26.x API beyond the block and biome queries, so it is the safest
     * place in the mod to start reading.
     */
    public static int computeWarmth(ServerLevel level, ServerPlayer player) {
        int warmth = 0;

        // Time of day: nights are colder than days.
        if (!level.isDay()) {
            warmth -= 1;
        }

        // Weather: rain and snow are colder than clear skies.
        if (level.isRaining() || level.isThundering()) {
            warmth -= 1;
        }

        // Biome: snowy biomes are the harshest, deserts the safest.
        var biome = level.getBiome(player.blockPosition());
        if (biome.is(BiomeTags.IS_TAIGA)) {
            warmth -= 1;
        }
        var biomeKey = biome.unwrapKey();
        if (biomeKey.isPresent() && biomeKey.get().location().getPath().contains("snow")) {
            warmth -= 2;
        }

        // Nearby heat sources.
        if (hasNearbyHeatSource(level, player.blockPosition())) {
            warmth += 5;
        }

        // Leather armour keeps the worst of it off.
        if (isWearingLeather(player)) {
            warmth += 2;
        }

        // Being high up in the open is colder.
        if (player.getY() > level.getSeaLevel() + 64) {
            warmth -= 1;
        }

        return warmth;
    }

    /** True when a fire, campfire, lava, torch or lantern is close by. */
    private static boolean hasNearbyHeatSource(ServerLevel level, BlockPos centre) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dx = -HEAT_SCAN_RANGE; dx <= HEAT_SCAN_RANGE; dx++) {
            for (int dy = -2; dy <= 3; dy++) {
                for (int dz = -HEAT_SCAN_RANGE; dz <= HEAT_SCAN_RANGE; dz++) {
                    cursor.set(centre.getX() + dx, centre.getY() + dy, centre.getZ() + dz);
                    if (cursor.distSqr(centre) > HEAT_SOURCE_RADIUS * HEAT_SOURCE_RADIUS) {
                        continue;
                    }
                    BlockState state = level.getBlockState(cursor);
                    if (isHeatSource(state)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static boolean isHeatSource(BlockState state) {
        return state.is(Blocks.CAMPFIRE)
                || state.is(Blocks.SOUL_CAMPFIRE)
                || state.is(Blocks.FIRE)
                || state.is(Blocks.SOUL_FIRE)
                || state.is(Blocks.LAVA)
                || state.is(Blocks.MAGMA_BLOCK)
                || state.is(Blocks.TORCH)
                || state.is(Blocks.WALL_TORCH)
                || state.is(Blocks.LANTERN);
    }

    private static boolean isWearingLeather(ServerPlayer player) {
        int leatherPieces = 0;
        for (var stack : player.getArmorSlots()) {
            if (!stack.isEmpty() && stack.is(ItemTags.LEATHER_ARMOR)) {
                leatherPieces++;
            }
        }
        return leatherPieces >= 2;
    }

    /**
     * Applies cold of the given level. Level 0 begins the chill; higher levels are harsher.
     */
    private static void applyCold(ServerPlayer player, int level) {
        // TODO: escalate the amplifier based on how long the player has been cold, and send the
        // warning messages from the language file (message.coldsnap.getting_cold / freezing).
        player.addEffect(new MobEffectInstance(ModEffects.COLD_SNAP, 200, level, false, false, true));
    }

    private static void applyWarmth(ServerPlayer player) {
        // TODO: send message.coldsnap.warming_up on the transition, not every tick.
        player.removeEffect(ModEffects.COLD_SNAP);
        player.addEffect(new MobEffectInstance(ModEffects.WARMED, 100, 0, false, false, true));
    }

    private static void clearColdGradually(ServerPlayer player) {
        // TODO: shorten the remaining cold duration instead of removing it outright.
    }
}
