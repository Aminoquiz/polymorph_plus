/*
 * Copyright (C) 2020-2026 Illusive Soulworks
 *
 * Polymorph is free software: you can redistribute it and/or modify it
 * under the terms of the GNU Lesser General Public License v3.0-or-later.
 */

package com.illusivesoulworks.polymorph.mixin.core;

import com.illusivesoulworks.polymorph.api.PolymorphApi;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.inventory.ItemCombinerMenuSlotDefinition;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeMap;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SmithingMenu.class)
public abstract class MixinSmithingMenu extends ItemCombinerMenu {

  public MixinSmithingMenu(@Nullable MenuType<?> type, int id, Inventory inventory,
                           ContainerLevelAccess access, ItemCombinerMenuSlotDefinition slots) {
    super(type, id, inventory, access, slots);
  }

  @WrapOperation(
      method = "createResult",
      at = @At(
          value = "INVOKE",
          target = "Lnet/minecraft/world/item/crafting/RecipeManager;getRecipeFor(Lnet/minecraft/world/item/crafting/RecipeType;Lnet/minecraft/world/item/crafting/RecipeInput;Lnet/minecraft/world/level/Level;)Ljava/util/Optional;"
      )
  )
  private Optional<RecipeHolder<SmithingRecipe>> polymorph$getRecipe(
      RecipeManager recipeManager, RecipeType<SmithingRecipe> type, RecipeInput recipeInput,
      Level level, Operation<Optional<RecipeHolder<SmithingRecipe>>> original) {
    SmithingRecipeInput input = (SmithingRecipeInput) recipeInput;
    RecipeMap map = ((AccessorRecipeManager) recipeManager).polymorph$getRecipeMap();
    List<RecipeHolder<SmithingRecipe>> candidates = map.getRecipesFor(type, input, level).toList();

    if (candidates.isEmpty()) {
      if (this.player instanceof ServerPlayer serverPlayer) {
        PolymorphApi.getInstance().getNetwork().sendRecipesListS2C(serverPlayer);
      }
      return original.call(recipeManager, type, recipeInput, level);
    }
    return PolymorphApi.getInstance().getRecipeManager()
        .getPlayerRecipe((SmithingMenu) (Object) this, type, input, level, this.player, candidates)
        .or(() -> original.call(recipeManager, type, recipeInput, level));
  }
}
