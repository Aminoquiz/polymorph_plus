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

package com.illusivesoulworks.polymorph.common.attachment;

import com.illusivesoulworks.polymorph.api.PolymorphApi;
import com.illusivesoulworks.polymorph.api.common.capability.IBlockEntityRecipeData;
import com.illusivesoulworks.polymorph.api.common.capability.IPlayerRecipeData;
import com.illusivesoulworks.polymorph.common.capability.PlayerRecipeData;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;

public class PolymorphFabricAttachments {

  public static final AttachmentType<RecipeDataHolder> PLAYER_RECIPE_DATA =
      AttachmentRegistry.create(id("player_recipe_data"),
          builder -> builder.persistent(RecipeDataHolder.CODEC).copyOnDeath());
  public static final AttachmentType<RecipeDataHolder> BLOCK_ENTITY_RECIPE_DATA =
      AttachmentRegistry.create(id("block_entity_recipe_data"),
          builder -> builder.persistent(RecipeDataHolder.CODEC));

  private static Identifier id(String path) {
    return Identifier.fromNamespaceAndPath(PolymorphApi.MOD_ID, path);
  }

  public static void setup() {
  }

  public static IPlayerRecipeData getRecipeData(Player player) {
    RecipeDataHolder holder = player.getAttached(PLAYER_RECIPE_DATA);

    if (holder == null) {
      PlayerRecipeData data = new PlayerRecipeData(player);
      player.setAttached(PLAYER_RECIPE_DATA, new RecipeDataHolder(data));
      return data;
    }
    return holder.bind(player, PlayerRecipeData::new);
  }

  public static IBlockEntityRecipeData getRecipeData(BlockEntity blockEntity) {
    PolymorphApi api = PolymorphApi.getInstance();
    RecipeDataHolder holder = blockEntity.getAttached(BLOCK_ENTITY_RECIPE_DATA);

    if (holder == null) {
      IBlockEntityRecipeData data = api.createBlockEntityRecipeData(blockEntity);

      if (data != null) {
        blockEntity.setAttached(BLOCK_ENTITY_RECIPE_DATA, new RecipeDataHolder(data));
      }
      return data;
    }
    return holder.bind(blockEntity, api::createBlockEntityRecipeData);
  }
}
