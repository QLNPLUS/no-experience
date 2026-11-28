package com.noexperience.mixin;

import com.noexperience.NoExperienceConfig;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Makes the anvil usable without experience.
 *
 * <p>Vanilla gates the anvil three times: {@code mayPickup} refuses to hand out the result while
 * the player's level is below the cost, {@code onTake} consumes the cost in levels, and
 * {@code createResult} throws away any result whose cost reached 40 ("Too Expensive"). All three
 * are skipped while {@code anvil_without_experience} is enabled; everything else (repair materials,
 * damage, the break chance) keeps running unchanged.
 */
@Mixin(value = AnvilMenu.class, remap = false)
public abstract class AnvilMenuMixin {
    /** Without levels the vanilla check can never pass; any existing result may be taken instead. */
    @Inject(method = "mayPickup", at = @At("HEAD"), cancellable = true)
    private void noexperience$allowPickupWithoutLevels(Player player, boolean hasResult, CallbackInfoReturnable<Boolean> callback) {
        if (hasResult && NoExperienceConfig.anvilWithoutExperience()) {
            callback.setReturnValue(true);
        }
    }

    /** The cost is no longer paid in levels. */
    @Redirect(
            method = "onTake",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;giveExperienceLevels(I)V")
    )
    private void noexperience$skipLevelCost(Player player, int levels) {
        if (!NoExperienceConfig.anvilWithoutExperience()) {
            player.giveExperienceLevels(levels);
        }
    }

    /**
     * "Too Expensive" is an experience gate, not an item gate. Every cost read in
     * {@code createResult} (the rename-to-39 rule and the 40-level cut-off) is answered with zero,
     * which also stops the client from drawing a cost or the "Too Expensive" title.
     */
    @Redirect(
            method = "createResult",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/DataSlot;get()I")
    )
    private int noexperience$dropTooExpensiveLimit(DataSlot cost) {
        if (!NoExperienceConfig.anvilWithoutExperience()) {
            return cost.get();
        }
        cost.set(0);
        return 0;
    }
}
