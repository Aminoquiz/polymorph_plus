/*
 * Copyright (C) 2020-2026 Illusive Soulworks
 *
 * Polymorph is free software: you can redistribute it and/or modify it
 * under the terms of the GNU Lesser General Public License v3.0-or-later.
 */

package com.illusivesoulworks.polymorph.common.integration.util;

import com.illusivesoulworks.polymorph.api.PolymorphApi;
import com.illusivesoulworks.polymorph.api.common.capability.IPlayerRecipeData;
import com.illusivesoulworks.polymorph.api.client.PolymorphWidgets;
import com.illusivesoulworks.polymorph.api.client.base.IRecipesWidget;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.crafting.RecipeHolder;

/**
 * selectRecipe works without a widget, so JEI and REI auto-fill works from their own screens
 * before a crafting container is open.
 */
public class RecipeTransfer {

  private static Identifier transfer = null;

  public static void enqueueTransfer(Identifier id) {
    transfer = id;
  }

  public static Identifier getTransfer() {
    return transfer;
  }

  public static void selectRecipe(RecipeHolder<?> recipe) {
    selectRecipe(recipe.id().identifier());
  }

  public static void selectRecipe(Identifier id) {
    if (id == null) {
      return;
    }
    IRecipesWidget widget = PolymorphWidgets.getInstance().getCurrentWidget();

    if (widget != null) {
      widget.selectRecipe(id);
      return;
    }
    PolymorphApi api = PolymorphApi.getInstance();
    Player player = Minecraft.getInstance().player;

    IPlayerRecipeData data = player != null ? api.getPlayerRecipeData(player) : null;

    if (data != null) {
      data.chooseRecipe(id);
      api.getNetwork().sendPlayerRecipeSelectionC2S(id);
    }
  }
}
