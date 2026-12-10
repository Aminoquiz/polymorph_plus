/*
 * Copyright (C) 2020-2022 Illusive Soulworks
 *
 * Polymorph is free software: you can redistribute it and/or modify it
 * under the terms of the GNU Lesser General Public License as published
 * by the Free Software Foundation, either version 3 of the License, or
 * any later version.
 *
 * Polymorph is distributed in the hope that it will be useful, but
 * WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public
 * License along with Polymorph.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.illusivesoulworks.polymorph.common.capability;

import com.illusivesoulworks.polymorph.api.common.capability.IBlockEntityRecipeData;
import com.illusivesoulworks.polymorph.api.common.capability.IPlayerRecipeData;
import com.illusivesoulworks.polymorph.common.PolymorphServerConfig;
import com.illusivesoulworks.polymorph.platform.Services;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * Returns null in conflicts-only mode, which every caller already treats as "no Polymorph+ data"
 * and answers with the vanilla recipe.
 */
public class PolymorphCapabilities {

  public static IPlayerRecipeData getRecipeData(Player player) {

    if (PolymorphServerConfig.isConflictsOnly(player.level().isClientSide())) {
      return null;
    }
    return Services.PLATFORM.getRecipeData(player);
  }

  public static IBlockEntityRecipeData getRecipeData(BlockEntity blockEntity) {
    Level level = blockEntity.getLevel();

    if (PolymorphServerConfig.isConflictsOnly(level != null && level.isClientSide())) {
      return null;
    }
    return Services.PLATFORM.getRecipeData(blockEntity);
  }
}
