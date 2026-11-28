package com.noexperience.mixin;

import com.noexperience.NoExperienceConfig;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.EnchantmentMenu;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Makes the enchanting table usable without experience.
 *
 * <p>Vanilla checks the player's level twice when a button is pressed (once for the button tier,
 * once for the offered enchantment power) and then calls {@code onEnchantmentPerformed}, which
 * consumes 1-3 levels. While {@code enchanting_table_without_experience} is enabled the level
 * reads answer with a level that always satisfies the check, and the level cost is passed as 0.
 * Lapis lazuli and the item itself are handled entirely by vanilla and stay required.
 */
@Mixin(value = EnchantmentMenu.class, remap = false)
public abstract class EnchantmentMenuMixin {
    @Redirect(
            method = "clickMenuButton",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/world/entity/player/Player;experienceLevel:I",
                    opcode = Opcodes.GETFIELD
            )
    )
    private int noexperience$ignoreLevelRequirement(Player player) {
        return NoExperienceConfig.enchantingTableWithoutExperience() ? Integer.MAX_VALUE : player.experienceLevel;
    }
}
