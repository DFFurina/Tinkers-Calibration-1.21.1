package com.james.tinkerscalibration.modifiers.projectile;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.build.ConditionalStatModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.stat.FloatToolStat;
import slimeknights.tconstruct.library.tools.stat.ToolStats;

/** 流通：主世界加弹射物伤害，其它维度加速度 */
public class CirculationProjectileModifier extends Modifier implements ConditionalStatModifierHook {
    private static final ResourceLocation OVERWORLD = ResourceLocation.withDefaultNamespace("overworld");

    @Override
    public float modifyStat(IToolStackView tool, ModifierEntry modifier, LivingEntity living, FloatToolStat stat, float baseValue, float multiplier) {
        if (living == null) {
            return baseValue;
        }
        boolean overworld = living.level().dimension().location().equals(OVERWORLD);
        float level = modifier.getEffectiveLevel();
        if (stat == ToolStats.PROJECTILE_DAMAGE && overworld) {
            return baseValue + level * multiplier;
        }
        if (stat == ToolStats.VELOCITY && !overworld) {
            return baseValue + 0.5F * level * multiplier;
        }
        return baseValue;
    }

    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.CONDITIONAL_STAT);
    }
}
