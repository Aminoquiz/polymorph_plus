/*
 * Copyright (C) 2020-2026 Illusive Soulworks
 *
 * Polymorph is free software: you can redistribute it and/or modify it
 * under the terms of the GNU Lesser General Public License v3.0-or-later.
 */

package com.illusivesoulworks.polymorph.server.wrapper;

import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;

/**
 * On 26.x, {@link Ingredient#items()} returns the accepted items rather than example stacks,
 * so two ingredients overlap when they share at least one {@link Item}.
 */
public class IngredientWrapper {

  private final Ingredient ingredient;

  public IngredientWrapper(Ingredient pIngredient) {
    this.ingredient = pIngredient;
  }

  public Ingredient getIngredient() {
    return this.ingredient;
  }

  public boolean matches(IngredientWrapper pIngredient) {

    if (pIngredient == null) {
      return false;
    }
    Ingredient otherIngredient = pIngredient.getIngredient();

    if (otherIngredient == null) {
      return false;
    }
    Set<Item> mine = this.ingredient.items().map(Holder::value).collect(Collectors.toSet());

    if (mine.isEmpty()) {
      return otherIngredient.items().findAny().isEmpty();
    }
    return otherIngredient.items().map(Holder::value).anyMatch(mine::contains);
  }
}
