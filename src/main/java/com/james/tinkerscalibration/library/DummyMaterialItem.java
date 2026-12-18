package com.james.tinkerscalibration.library;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import slimeknights.tconstruct.library.materials.definition.IMaterial;
import slimeknights.tconstruct.library.materials.definition.MaterialId;
import slimeknights.tconstruct.library.materials.definition.MaterialVariantId;
import slimeknights.tconstruct.library.tools.part.MaterialItem;

import java.util.List;

/**
 * 竹钢浇筑用的占位件：本身是材料部件（默认竹材料），浇筑后转成对应材料的真实部件。
 */
public class DummyMaterialItem extends MaterialItem {
    private static final Component DUMMY_TOOL_PART = Component.translatable("item.tinkerscalibration.dummy_tool_part.tooltip").withStyle(ChatFormatting.GRAY);
    private final MaterialVariantId defaultMaterial;

    public DummyMaterialItem(Item.Properties properties, MaterialId defaultMaterial) {
        super(properties);
        this.defaultMaterial = MaterialVariantId.create(defaultMaterial, "");
    }

    @Override
    public MaterialVariantId getMaterial(ItemStack stack) {
        MaterialVariantId material = super.getMaterial(stack);
        return material.equals(IMaterial.UNKNOWN_ID) ? defaultMaterial : material;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(DUMMY_TOOL_PART);
    }
}
