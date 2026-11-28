package com.noexperience.mixin;

import com.noexperience.NoExperienceConfig;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Skips the level cost of {@link Player#onEnchantmentPerformed}, the hook the enchanting table
 * calls when an enchantment is taken. It has to live here rather than in the menu: the menu calls
 * it from inside a lambda, which the menu mixin cannot address reliably.
 *
 * <p>The rest of the method still runs, including the enchantment seed reset.
 */
@Mixin(value = Player.class, remap = false)
public abstract class PlayerMixin {
    @Redirect(
            method = "onEnchantmentPerformed",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;giveExperienceLevels(I)V")
    )
    private void noexperience$skipEnchantingLevelCost(Player player, int levels) {
        if (!NoExperienceConfig.enchantingTableWithoutExperience()) {
            player.giveExperienceLevels(levels);
        }
    }
}
