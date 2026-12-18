package com.james.tinkerscalibration.library;

import net.minecraft.resources.ResourceLocation;
import slimeknights.tconstruct.library.tools.helper.ToolDamageUtil;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

/** 自动修复工具，且不留下 More Resilient Tinkers 的修复磨损 */
public final class ToolRepairHelper {

    /** More Resilient Tinkers 记录修复损耗的键 */
    private static final ResourceLocation MAX_DURABILITY_LOST =
            ResourceLocation.fromNamespaceAndPath("more_resilient_tinkers", "max_durability_lost");

    private ToolRepairHelper() {
    }

    /** 修复 tool 的 amount 点耐久，并还原 More Resilient Tinkers 本次扣掉的最高耐久 */
    public static void repair(IToolStackView tool, int amount) {
        int wearBeforeRepair = tool.getPersistentData().getInt(MAX_DURABILITY_LOST);

        ToolDamageUtil.repair(tool, amount);

        if (tool instanceof ToolStack mutableTool) {
            var data = mutableTool.getPersistentData();
            if (data.getInt(MAX_DURABILITY_LOST) != wearBeforeRepair) {
                data.putInt(MAX_DURABILITY_LOST, wearBeforeRepair);
                mutableTool.rebuildStats();
            }
        }
    }
}
