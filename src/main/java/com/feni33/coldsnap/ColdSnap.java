package com.feni33.coldsnap;

import com.feni33.coldsnap.effect.ModEffects;
import com.feni33.coldsnap.event.TemperatureHandler;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Cold Snap - temperature matters, warmth brings you back, winter changes the world.
 *
 * Loader: NeoForge 26.3.0.x, Minecraft 26.3, Java 25.
 */
@Mod(ColdSnap.MOD_ID)
public class ColdSnap {

    public static final String MOD_ID = "coldsnap";

    public ColdSnap(IEventBus modBus) {
        // Registries go on the mod event bus.
        ModEffects.EFFECTS.register(modBus);

        // Gameplay listeners go on the NeoForge event bus.
        NeoForge.EVENT_BUS.register(TemperatureHandler.class);
    }

    /** Builds a namespaced ResourceLocation for this mod. */
    public static net.minecraft.resources.ResourceLocation id(String path) {
        return net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
