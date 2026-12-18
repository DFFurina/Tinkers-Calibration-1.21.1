package com.james.tinkerscalibration.modifiers.projectile;

import com.james.tinkerscalibration.TinkersCalibration;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.build.ConditionalStatModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.ranged.ProjectileShootModifierHook;
import slimeknights.tconstruct.library.modifiers.impl.NoLevelsModifier;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ModDataNBT;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.library.tools.stat.ToolStats;

/** 折跃：弹射物瞬间命中，初速度不再决定伤害 */
public class EndspeedModifier extends NoLevelsModifier implements ProjectileShootModifierHook {
    private static final ResourceLocation CHARGE = ResourceLocation.fromNamespaceAndPath(TinkersCalibration.MODID, "endspeed_charge");

    @Override
    public void onProjectileShoot(IToolStackView tool, ModifierEntry modifier, @Nullable LivingEntity shooter, ItemStack ammo,
                                  Projectile projectile, @Nullable AbstractArrow arrow, ModDataNBT persistentData, boolean primary) {
        double velocity = ConditionalStatModifierHook.getModifiedStat(tool, shooter, ToolStats.VELOCITY) * 3.0;
        if (shooter != null && shooter.getUseItem().getItem() instanceof IModifiable) {
            ToolStack bow = ToolStack.from(shooter.getUseItem());
            velocity += (ConditionalStatModifierHook.getModifiedStat(bow, shooter, ToolStats.VELOCITY) - 1.0F) * 3.0;
        }
        double speed = projectile.getDeltaMovement().length();
        if (speed <= 0) {
            return;
        }
        persistentData.putFloat(CHARGE, (float) Math.min(1.0, speed / velocity));
        projectile.setDeltaMovement(projectile.getDeltaMovement().scale(1000.0 / speed));
        projectile.setNoGravity(true);
    }

    @Override
    public int getPriority() {
        return 10000;
    }

    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.PROJECTILE_SHOT);
    }
}
