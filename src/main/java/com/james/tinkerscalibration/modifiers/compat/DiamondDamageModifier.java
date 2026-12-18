package com.james.tinkerscalibration.modifiers.compat;

import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.impl.DurabilityShieldModifier;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.stat.ToolStats;

/** 钻石耐久：为护甲提供额外 50% 耐久的护盾 */
public class DiamondDamageModifier extends DurabilityShieldModifier {
    @Override
    public int getShieldCapacity(IToolStackView tool, ModifierEntry modifier) {
        return tool.getStats().getInt(ToolStats.DURABILITY) / 2;
    }

    @Nullable
    @Override
    public Boolean showDurabilityBar(IToolStackView tool, ModifierEntry modifier) {
        return getDamage(tool, modifier) > 0;
    }

    @Override
    public int getDurabilityWidth(IToolStackView tool, ModifierEntry modifier) {
        if (getShield(tool) <= 0) {
            return 0;
        }
        float max = tool.getStats().getInt(ToolStats.DURABILITY) * 1.5F;
        return Math.round(13.0F - (tool.getDamage() + getDamage(tool, modifier)) * 13.0F / max);
    }

    @Override
    public int getDurabilityRGB(IToolStackView tool, ModifierEntry modifier) {
        float max = tool.getStats().getInt(ToolStats.DURABILITY) * 1.5F;
        float f = Math.max(0.0F, (max - (tool.getDamage() + getDamage(tool, modifier))) / max);
        return Mth.hsvToRgb(f / 3.0F, 1.0F, 1.0F);
    }

    private int getDamage(IToolStackView tool, ModifierEntry modifier) {
        return getShieldCapacity(tool, modifier) - getShield(tool);
    }
}
