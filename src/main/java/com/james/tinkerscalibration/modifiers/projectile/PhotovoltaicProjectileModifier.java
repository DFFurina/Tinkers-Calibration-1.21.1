package com.james.tinkerscalibration.modifiers.projectile;

import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import org.jetbrains.annotations.Nullable;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.ranged.ScheduledProjectileTaskModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ModDataNBT;
import slimeknights.tconstruct.library.utils.Schedule;

/** 光伏弹射物：白天飞行时逐渐加速 */
public class PhotovoltaicProjectileModifier extends Modifier implements ScheduledProjectileTaskModifierHook {
    private static final int TASK = 100;

    @Override
    public void scheduleProjectileTask(IToolStackView tool, ModifierEntry modifier, ItemStack ammo, Projectile projectile,
                                       @Nullable AbstractArrow arrow, ModDataNBT persistentData, Schedule.Scheduler scheduler) {
        scheduler.add(0, TASK);
    }

    @Override
    public void onScheduledProjectileTask(IToolStackView tool, ModifierEntry modifier, ItemStack ammo, Projectile projectile,
                                          @Nullable AbstractArrow arrow, ModDataNBT persistentData, int task) {
        if (task != TASK) {
            return;
        }
        Level level = projectile.level();
        int skylight = level.getBrightness(LightLayer.SKY, projectile.blockPosition()) - level.getSkyDarken();
        if (skylight > 10 && RANDOM.nextFloat() <= 0.4F * modifier.getLevel()) {
            projectile.setDeltaMovement(projectile.getDeltaMovement().scale(1.0F + 0.05F * modifier.getLevel()));
        }
    }

    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.SCHEDULE_PROJECTILE_TASK);
    }
}
