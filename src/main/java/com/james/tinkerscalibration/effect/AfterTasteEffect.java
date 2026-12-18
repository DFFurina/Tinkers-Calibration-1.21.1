package com.james.tinkerscalibration.effect;

import net.minecraft.ChatFormatting;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import slimeknights.tconstruct.tools.modifiers.effect.NoMilkEffect;

/** 回味：进食后持续回饱食度 */
public class AfterTasteEffect extends NoMilkEffect {
    public AfterTasteEffect() {
        super(MobEffectCategory.BENEFICIAL, ChatFormatting.DARK_RED.getColor(), true);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int level) {
        return duration % 20 == 0;
    }

    @Override
    public boolean applyEffectTick(LivingEntity living, int level) {
        if (living instanceof Player player) {
            player.getFoodData().eat(1, 0.5F);
        }
        return true;
    }
}
