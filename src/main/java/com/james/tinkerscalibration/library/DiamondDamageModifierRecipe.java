package com.james.tinkerscalibration.library;

import com.james.tinkerscalibration.Utils;
import com.james.tinkerscalibration.modifiers.compat.DiamondDamageModifier;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.ApiStatus;
import slimeknights.mantle.data.loadable.common.IngredientLoadable;
import slimeknights.mantle.data.loadable.field.ContextKey;
import slimeknights.mantle.data.loadable.primitive.IntLoadable;
import slimeknights.mantle.data.loadable.record.RecordLoadable;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.recipe.RecipeResult;
import slimeknights.tconstruct.library.recipe.modifiers.ModifierRecipeLookup;
import slimeknights.tconstruct.library.recipe.modifiers.adding.IncrementalModifierRecipe;
import slimeknights.tconstruct.library.recipe.tinkerstation.IMutableTinkerStationContainer;
import slimeknights.tconstruct.library.recipe.tinkerstation.ITinkerStationContainer;
import slimeknights.tconstruct.library.recipe.tinkerstation.ITinkerStationRecipe;
import slimeknights.tconstruct.library.tools.SlotType;
import slimeknights.tconstruct.library.tools.nbt.LazyToolStack;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.tools.data.ModifierIds;

public class DiamondDamageModifierRecipe implements ITinkerStationRecipe {
    private static final String KEY_VALIDATE_SLOTS = TConstruct.makeTranslationKey("recipe", "modifier.validate_slots");
    private static final Component AT_CAPACITY = Component.translatable("recipe.tinkerscalibration.diamond_damage.at_capacity");

    public static final RecordLoadable<DiamondDamageModifierRecipe> LOADER = RecordLoadable.create(
            ContextKey.ID.requiredField(),
            IngredientLoadable.DISALLOW_EMPTY.requiredField("tools", r -> r.tools),
            IngredientLoadable.DISALLOW_EMPTY.requiredField("ingredient", r -> r.ingredient),
            IntLoadable.FROM_ONE.requiredField("restore_amount", r -> r.restoreAmount),
            DiamondDamageModifierRecipe::new);

    private final ResourceLocation id;
    private final Ingredient tools;
    private final Ingredient ingredient;
    private final int restoreAmount;

    @ApiStatus.Internal
    protected DiamondDamageModifierRecipe(ResourceLocation id, Ingredient tools, Ingredient ingredient, int restoreAmount) {
        this.id = id;
        this.tools = tools;
        this.ingredient = ingredient;
        this.restoreAmount = restoreAmount;
        ModifierRecipeLookup.addRecipeModifier(null, Utils.diamond_damage);
    }

    @Override
    public boolean matches(ITinkerStationContainer inv, Level world) {
        return tools.test(inv.getTinkerableStack())
                && IncrementalModifierRecipe.containsOnlyIngredient(inv, ingredient);
    }

    @Override
    public RecipeResult<LazyToolStack> getValidatedResult(ITinkerStationContainer inv, RegistryAccess access) {
        ToolStack tool = inv.getTinkerable();
        DiamondDamageModifier diamond = (DiamondDamageModifier) Utils.diamond_damage.get();
        ModifierId id = Utils.diamond_damage.getId();

        if (tool.getModifierLevel(id) <= 0) {
            ToolStack copy = tool.copy();
            if (copy.getModifierLevel(ModifierIds.diamond) <= 0) {
                if (copy.getFreeSlots(SlotType.UPGRADE) <= 0) {
                    return RecipeResult.failure(Component.translatable(KEY_VALIDATE_SLOTS, SlotType.UPGRADE.getDisplayName()));
                }
                copy.addModifier(ModifierIds.diamond, 1);
                copy.getPersistentData().addSlots(SlotType.UPGRADE, -1);
            }
            copy.addModifier(id, 1);
            ModifierEntry entry = copy.getModifier(id);
            diamond.setShield(copy, entry, diamond.getShieldCapacity(copy, entry));
            return ITinkerStationRecipe.success(copy, inv);
        }

        ModifierEntry entry = tool.getModifier(id);
        int capacity = diamond.getShieldCapacity(tool, entry);
        int current = diamond.getShield(tool);
        if (current >= capacity) {
            return RecipeResult.failure(AT_CAPACITY);
        }

        int available = IncrementalModifierRecipe.getAvailableAmount(inv, ingredient, restoreAmount);
        if (available <= 0) {
            return RecipeResult.pass();
        }
        ToolStack copy = tool.copy();
        diamond.setShield(copy, entry, Math.min(capacity, current + available));
        return ITinkerStationRecipe.success(copy, inv);
    }

    @Override
    public void updateInputs(LazyToolStack result, IMutableTinkerStationContainer inv, boolean isServer) {
        ToolStack before = inv.getTinkerable();
        DiamondDamageModifier diamond = (DiamondDamageModifier) Utils.diamond_damage.get();
        ModifierId id = Utils.diamond_damage.getId();

        if (before.getModifierLevel(id) <= 0) {
            IncrementalModifierRecipe.updateInputs(inv, ingredient, restoreAmount, restoreAmount, ItemStack.EMPTY);
            return;
        }
        int delta = diamond.getShield(result.getTool()) - diamond.getShield(before);
        if (delta > 0) {
            IncrementalModifierRecipe.updateInputs(inv, ingredient, delta, restoreAmount, ItemStack.EMPTY);
        }
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return Utils.diamondSerializer.get();
    }

    public ResourceLocation getId() {
        return id;
    }
}
