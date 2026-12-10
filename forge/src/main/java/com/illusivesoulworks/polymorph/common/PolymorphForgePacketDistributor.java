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

package com.illusivesoulworks.polymorph.common;

import com.illusivesoulworks.polymorph.api.common.base.IPolymorphPacketDistributor;
import com.illusivesoulworks.polymorph.api.common.base.IRecipePair;
import com.illusivesoulworks.polymorph.common.network.client.CPacketBlockEntityListener;
import com.illusivesoulworks.polymorph.common.network.client.CPacketPersistentRecipeSelection;
import com.illusivesoulworks.polymorph.common.network.client.CPacketPlayerRecipeSelection;
import com.illusivesoulworks.polymorph.common.network.client.CPacketStackRecipeSelection;
import com.illusivesoulworks.polymorph.common.network.server.SPacketBlockEntityRecipeSync;
import com.illusivesoulworks.polymorph.common.network.server.SPacketHighlightRecipe;
import com.illusivesoulworks.polymorph.common.network.server.SPacketPlayerRecipeSync;
import com.illusivesoulworks.polymorph.common.network.server.SPacketRecipesList;
import com.illusivesoulworks.polymorph.common.network.client.CPacketPlayerPriority;
import com.illusivesoulworks.polymorph.common.network.server.SPacketPackPriority;
import com.illusivesoulworks.polymorph.api.inworld.Option;
import com.illusivesoulworks.polymorph.common.network.client.CPacketInWorldCycle;
import com.illusivesoulworks.polymorph.common.network.server.SPacketInWorldState;
import java.util.List;
import java.util.SortedSet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.PacketDistributor;

public class PolymorphForgePacketDistributor implements IPolymorphPacketDistributor {

  @Override
  public void sendPlayerPriorityC2S(List<String> namespaces, List<String> recipes) {
    PolymorphForgeNetwork.get().send(PacketDistributor.SERVER.noArg(),
        new CPacketPlayerPriority(namespaces, recipes));
  }

  @Override
  public void sendPackPriorityS2C(ServerPlayer player, List<String> namespaces) {
    PolymorphForgeNetwork.get().send(PacketDistributor.PLAYER.with(() -> player),
        new SPacketPackPriority(namespaces, PolymorphServerConfig.isConflictsOnly()));
  }

  @Override
  public void sendPlayerRecipeSelectionC2S(ResourceLocation resourceLocation) {
    PolymorphForgeNetwork.get().send(PacketDistributor.SERVER.noArg(),
        new CPacketPlayerRecipeSelection(resourceLocation));
  }

  @Override
  public void sendPersistentRecipeSelectionC2S(ResourceLocation resourceLocation) {
    PolymorphForgeNetwork.get().send(PacketDistributor.SERVER.noArg(),
        new CPacketPersistentRecipeSelection(resourceLocation));
  }

  @Override
  public void sendStackRecipeSelectionC2S(ResourceLocation resourceLocation) {
    PolymorphForgeNetwork.get().send(PacketDistributor.SERVER.noArg(),
        new CPacketStackRecipeSelection(resourceLocation));
  }

  @Override
  public void sendRecipesListS2C(ServerPlayer player) {
    sendRecipesListS2C(player, null);
  }

  @Override
  public void sendRecipesListS2C(ServerPlayer player, SortedSet<IRecipePair> recipesList) {
    sendRecipesListS2C(player, recipesList, null);
  }

  @Override
  public void sendRecipesListS2C(ServerPlayer player, SortedSet<IRecipePair> recipesList,
                                 ResourceLocation selected) {
    PolymorphForgeNetwork.get().send(PacketDistributor.PLAYER.with(() -> player),
        new SPacketRecipesList(recipesList, selected));
  }

  @Override
  public void sendHighlightRecipeS2C(ServerPlayer player, ResourceLocation pResourceLocation) {
    PolymorphForgeNetwork.get().send(PacketDistributor.PLAYER.with(() -> player),
        new SPacketHighlightRecipe(pResourceLocation));
  }

  @Override
  public void sendPlayerSyncS2C(ServerPlayer player, SortedSet<IRecipePair> recipesList,
                                ResourceLocation selected) {
    PolymorphForgeNetwork.get().send(PacketDistributor.PLAYER.with(() -> player),
        new SPacketPlayerRecipeSync(recipesList, selected));
  }

  @Override
  public void sendBlockEntitySyncS2C(BlockPos blockPos, ResourceLocation selected) {
    PolymorphForgeNetwork.get().send(PacketDistributor.ALL.noArg(),
        new SPacketBlockEntityRecipeSync(blockPos, selected));
  }

  @Override
  public void sendBlockEntityListenerC2S(boolean add) {
    PolymorphForgeNetwork.get()
        .send(PacketDistributor.SERVER.noArg(), new CPacketBlockEntityListener(add));
  }

  @Override
  public void sendInWorldStateS2C(ServerPlayer player, BlockPos pos, int index,
                                  ResourceLocation key,
                                  List<Option> options, int shown) {

    if (PolymorphForgeNetwork.inWorld().isRemotePresent(player.connection.connection)) {
      PolymorphForgeNetwork.inWorld().send(PacketDistributor.PLAYER.with(() -> player),
          new SPacketInWorldState(pos, index, key, options, shown));
    }
  }

  @Override
  public void sendInWorldCycleC2S(BlockPos pos, int index) {
    ClientPacketListener connection = Minecraft.getInstance().getConnection();

    if (connection != null &&
        PolymorphForgeNetwork.inWorld().isRemotePresent(connection.getConnection())) {
      PolymorphForgeNetwork.inWorld()
          .send(PacketDistributor.SERVER.noArg(), new CPacketInWorldCycle(pos, index));
    }
  }
}
