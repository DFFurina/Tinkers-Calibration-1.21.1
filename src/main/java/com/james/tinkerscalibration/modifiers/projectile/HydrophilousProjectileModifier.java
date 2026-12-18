package com.james.tinkerscalibration.modifiers.projectile;

import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.ranged.ScheduledProjectileTaskModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ModDataNBT;
import slimeknights.tconstruct.library.utils.Schedule;

/** 喜水：水下飞行的弹射物持续加速 */
public class HydrophilousProjectileModifier extends Modifier implements ScheduledProjectileTaskModifierHook {
    private static final int TASK = 100;

    @Override
    public void scheduleProjectileTask(IToolStackView tool, ModifierEntry modifier, ItemStack ammo, Projectile projectile,
                                       @Nullable AbstractArrow arrow, ModDataNBT persistentData, Schedule.Scheduler scheduler) {
        scheduler.add(0, TASK);
    }

    @Override
    public void onScheduledProjectileTask(IToolStackView tool, ModifierEntry modifier, ItemStack ammo, Projectile projectile,
                                          @Nullable AbstractArrow arrow, ModDataNBT persistentData, int task) {
        if (task % 10 != 0 || projectile.level().isClientSide || !projectile.isInWater()) {
            return;
        }
        projectile.setDeltaMovement(projectile.getDeltaMovement().scale(1.0F + 0.05F * modifier.getLevel()));
    }

    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.SCHEDULE_PROJECTILE_TASK);
    }
}
