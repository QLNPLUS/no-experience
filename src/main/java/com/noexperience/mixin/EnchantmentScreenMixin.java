package com.noexperience.mixin;

import com.noexperience.NoExperienceConfig;
import net.minecraft.client.gui.screens.inventory.EnchantmentScreen;
import net.minecraft.client.player.LocalPlayer;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Client half of {@code enchanting_table_without_experience}: the enchanting screen greys the
 * buttons out and prints "Requires N levels" from the client's own experience level. The server
 * rule already accepts the click, so the screen must not claim otherwise.
 */
@Mixin(value = EnchantmentScreen.class, remap = false)
public abstract class EnchantmentScreenMixin {
    @Redirect(
            method = {"extractBackground", "extractRenderState"},
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/client/player/LocalPlayer;experienceLevel:I",
                    opcode = Opcodes.GETFIELD
            )
    )
    private int noexperience$ignoreLevelRequirement(LocalPlayer player) {
        return NoExperienceConfig.enchantingTableWithoutExperience() ? Integer.MAX_VALUE : player.experienceLevel;
    }
}
