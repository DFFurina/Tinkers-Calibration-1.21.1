package com.james.tinkerscalibration.modifiers.projectile;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.build.ConditionalStatModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.stat.FloatToolStat;
import slimeknights.tconstruct.library.tools.stat.ToolStats;

/** 炼狱：下界时提高弹射物速度 */
public class PurgatoryProjectileModifier extends Modifier implements ConditionalStatModifierHook {
    private static final ResourceLocation NETHER = ResourceLocation.withDefaultNamespace("the_nether");

    @Override
    public float modifyStat(IToolStackView tool, ModifierEntry modifier, LivingEntity living, FloatToolStat stat, float baseValue, float multiplier) {
        if (living == null || stat != ToolStats.VELOCITY || !living.level().dimension().location().equals(NETHER)) {
            return baseValue;
        }
        return baseValue * (1.0F + 0.25F * modifier.getEffectiveLevel());
    }

    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.CONDITIONAL_STAT);
    }
}
