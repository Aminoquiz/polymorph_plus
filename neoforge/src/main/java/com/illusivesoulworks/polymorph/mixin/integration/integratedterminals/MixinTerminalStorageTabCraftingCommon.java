package com.illusivesoulworks.polymorph.mixin.integration.integratedterminals;

import com.illusivesoulworks.polymorph.api.PolymorphApi;
import java.util.Optional;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import org.cyclops.cyclopscore.helper.ICraftingHelpers;
import org.cyclops.integratedterminals.api.terminalstorage.ITerminalStorageTabCommon;
import org.cyclops.integratedterminals.core.terminalstorage.TerminalStorageTabIngredientComponentItemStackCraftingCommon;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@SuppressWarnings({"unused", "unchecked", "rawtypes"})
@Mixin(value = TerminalStorageTabIngredientComponentItemStackCraftingCommon.class, remap = false)
public class MixinTerminalStorageTabCraftingCommon {

  @Redirect(
      at = @At(
          value = "INVOKE",
          target = "Lorg/cyclops/cyclopscore/helper/ICraftingHelpers;findRecipeCached(Lnet/minecraft/world/item/crafting/RecipeType;Lnet/minecraft/world/item/crafting/RecipeInput;Lnet/minecraft/world/level/Level;Z)Ljava/util/Optional;"),
      method = "updateCraftingResult",
      require = 1)
  private Optional polymorph$findRecipe(ICraftingHelpers helpers, RecipeType type,
                                        RecipeInput input, Level level, boolean cacheEmpty,
                                        Player player,
                                        AbstractContainerMenu container,
                                        ITerminalStorageTabCommon.IVariableInventory inventory) {

    // The grid is also updated while the menu is being built, before it is the open one.
    if (type != RecipeType.CRAFTING || player.containerMenu != container) {
      return helpers.findRecipeCached(type, input, level, cacheEmpty);
    }
    return PolymorphApi.getInstance().getRecipeManager()
        .getPlayerRecipe(container, RecipeType.CRAFTING, (CraftingInput) input, level, player);
  }
}
