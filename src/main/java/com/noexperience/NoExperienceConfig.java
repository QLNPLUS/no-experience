package com.noexperience;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;

/**
 * Common config of the mod.
 *
 * <p>It is a common (not server) config on purpose: the menu rules are enforced on the server, but
 * the enchanting screen draws its "level requirement" from the client's own copy of the settings,
 * so both sides need to read the same options.
 */
public final class NoExperienceConfig {
    /** File name inside {@code config/}, same on every branch. */
    public static final String FILE_NAME = "no_experience-common.toml";

    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue ANVIL_WITHOUT_EXPERIENCE;
    public static final ForgeConfigSpec.BooleanValue ENCHANTING_TABLE_WITHOUT_EXPERIENCE;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        ANVIL_WITHOUT_EXPERIENCE = builder
                .comment(
                        "Anvils ignore experience: the result can be taken without levels, no levels are",
                        "consumed, and the anvil never becomes \"Too Expensive\". Repair materials are still",
                        "consumed and the anvil still wears out as usual.")
                .define("anvil_without_experience", true);
        ENCHANTING_TABLE_WITHOUT_EXPERIENCE = builder
                .comment(
                        "Enchanting tables ignore experience: every offered enchantment can be selected",
                        "without levels and no levels are consumed. Lapis lazuli is still required and is",
                        "still consumed.")
                .define("enchanting_table_without_experience", true);
        SPEC = builder.build();
    }

    private NoExperienceConfig() {}

    /** Registers the config file; called once from the mod constructor. */
    public static void register() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, SPEC, FILE_NAME);
    }

    public static boolean anvilWithoutExperience() {
        return enabled(ANVIL_WITHOUT_EXPERIENCE);
    }

    public static boolean enchantingTableWithoutExperience() {
        return enabled(ENCHANTING_TABLE_WITHOUT_EXPERIENCE);
    }

    /**
     * A mixin callback can run before the config file has been loaded. In that window the options
     * are treated as their default (enabled) instead of throwing and breaking the menu.
     */
    private static boolean enabled(ForgeConfigSpec.BooleanValue value) {
        try {
            return value.get();
        } catch (IllegalStateException | NullPointerException notLoadedYet) {
            return true;
        }
    }
}
