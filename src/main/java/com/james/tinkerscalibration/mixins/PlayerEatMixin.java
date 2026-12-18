package com.james.tinkerscalibration.mixins;

import com.james.tinkerscalibration.Utils;
import com.james.tinkerscalibration.modifiers.armor.ArmorAfterTasteModifier;
import com.james.tinkerscalibration.modifiers.armor.ArmorFoodTherapyModifier;
import com.james.tinkerscalibration.modifiers.armor.ArmorSatiationModifier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.tconstruct.library.tools.capability.TinkerDataCapability;

/** 进食时结算回味、饱足、食疗 */
@Mixin(Player.class)
public abstract class PlayerEatMixin {
    @Inject(method = "eat", at = @At("HEAD"))
    private void onEat(Level level, ItemStack food, FoodProperties properties, CallbackInfoReturnable<ItemStack> cir) {
        Player player = (Player) (Object) this;
        TinkerDataCapability.getOptional(player).ifPresent(holder -> {
            int sat = holder.get(ArmorSatiationModifier.SAT, 0);
            int therapy = holder.get(ArmorFoodTherapyModifier.FOOD, 0);
            int taste = holder.get(ArmorAfterTasteModifier.AFT, 0);
            FoodData data = player.getFoodData();

            if (sat > 0) {
                float mul = 0.5F * Math.min(2, sat);
                data.eat((int) (properties.nutrition() * mul), properties.saturation() * mul);
            }
            if (therapy > 0) {
                player.heal((properties.nutrition() + player.getMaxHealth()) * 0.25F * Math.min(therapy, 4));
            }
            if (taste > 0) {
                float mul = 0.5F * Math.min(2, taste);
                data.eat(-(int) (properties.nutrition() * mul), -properties.saturation() * mul);
                int duration = 20 * (int) Math.max(properties.saturation() * properties.nutrition() * 2.0F, properties.nutrition());
                if (duration > 0) {
                    player.addEffect(new MobEffectInstance(Utils.aftertasteEffect.getHolderAs(), duration));
                }
            }
            if (sat * therapy * taste != 0) {
                int scale = (int) Math.max(properties.saturation() * properties.nutrition() * 2.0F, properties.nutrition());
                if (scale > 0) {
                    player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 40 * scale));
                    player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 200, (int) (scale * 0.25F) - 1));
                }
            }
        });
    }
}
