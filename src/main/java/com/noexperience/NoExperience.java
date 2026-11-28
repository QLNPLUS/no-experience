package com.noexperience;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

/**
 * Mod entry point.
 *
 * <p>All behaviour lives in the event subscriber classes:
 * {@link ExperienceLock} (both sides, gameplay) and
 * {@link com.noexperience.client.ClientExperienceHud} (client, HUD); the anvil and enchanting
 * table options live in {@link NoExperienceConfig} and their mixins in
 * {@code com.noexperience.mixin}.
 */
@Mod(NoExperience.MOD_ID)
public final class NoExperience {
    /** Mod id, must match the value in {@code gradle.properties} and {@code META-INF/neoforge.mods.toml}. */
    public static final String MOD_ID = "no_experience";

    public NoExperience(IEventBus modEventBus, ModContainer modContainer) {
        NoExperienceConfig.register(modContainer);
    }
}
