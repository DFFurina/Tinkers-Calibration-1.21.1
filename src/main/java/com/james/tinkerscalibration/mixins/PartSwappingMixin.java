package com.james.tinkerscalibration.mixins;

import net.minecraft.core.RegistryAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.tconstruct.library.materials.definition.MaterialVariant;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.recipe.RecipeResult;
import slimeknights.tconstruct.library.recipe.tinkerstation.ITinkerStationContainer;
import slimeknights.tconstruct.library.recipe.tinkerstation.ITinkerStationRecipe;
import slimeknights.tconstruct.library.tools.nbt.LazyToolStack;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.tables.recipe.TinkerStationPartSwapping;

/** 部件替换后同步钻石/绿宝石/下界合金材料对应的强化 */
@Mixin(TinkerStationPartSwapping.class)
public class PartSwappingMixin {
    private static final ModifierId DIAMOND = new ModifierId("tconstruct", "diamond");
    private static final ModifierId EMERALD = new ModifierId("tconstruct", "emerald");
    private static final ModifierId NETHERITE = new ModifierId("tconstruct", "netherite");

    @Inject(method = "getValidatedResult", at = @At("RETURN"), cancellable = true)
    public void getNewResult(ITinkerStationContainer inv, RegistryAccess access, CallbackInfoReturnable<RecipeResult<LazyToolStack>> cir) {
        RecipeResult<LazyToolStack> ret = cir.getReturnValue();
        if (ret == null || !ret.isSuccess()) {
            return;
        }
        ToolStack original = inv.getTinkerable().copy();
        ToolStack result = ret.getResult().getTool().copy();

        if (has(original, "diamond") && !has(result, "diamond")) {
            result.removeModifier(DIAMOND, original.getModifierLevel(DIAMOND));
        }
        if (has(original, "emerald") && !has(result, "emerald")) {
            result.removeModifier(EMERALD, original.getModifierLevel(EMERALD));
        }
        if (has(original, "netherite") && !has(result, "netherite")) {
            result.removeModifier(NETHERITE, original.getModifierLevel(NETHERITE));
        }
        cir.setReturnValue(ITinkerStationRecipe.success(result, inv));
    }

    private static boolean has(ToolStack tool, String path) {
        for (MaterialVariant variant : tool.getMaterials().getList()) {
            String id = String.valueOf(variant.getId());
            if (id.startsWith("tinkerscalibration:") && id.contains(path)) {
                return true;
            }
        }
        return false;
    }
}
