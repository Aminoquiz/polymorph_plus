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

package com.illusivesoulworks.polymorph.common.network;

import com.illusivesoulworks.polymorph.common.PolymorphServerConfig;
import com.illusivesoulworks.polymorph.api.common.base.IPolymorphNetwork;
import com.illusivesoulworks.polymorph.api.common.base.IRecipePair;
import com.illusivesoulworks.polymorph.common.network.client.CPacketBlockEntityListener;
import com.illusivesoulworks.polymorph.common.network.client.CPacketPersistentRecipeSelection;
import com.illusivesoulworks.polymorph.common.network.client.CPacketPlayerPriority;
import com.illusivesoulworks.polymorph.common.network.client.CPacketPlayerRecipeSelection;
import com.illusivesoulworks.polymorph.common.network.server.SPacketPlayerRecipeSync;
import com.illusivesoulworks.polymorph.common.network.server.SPacketPackPriority;
import com.illusivesoulworks.polymorph.common.network.server.SPacketRecipesList;
import com.illusivesoulworks.polymorph.common.network.server.SPacketUpdatePreview;
import com.illusivesoulworks.polymorph.PolymorphConstants;
import com.illusivesoulworks.polymorph.api.inworld.Option;
import com.illusivesoulworks.polymorph.common.network.client.CPacketInWorldCycle;
import com.illusivesoulworks.polymorph.common.network.server.SPacketInWorldState;
import net.minecraft.core.BlockPos;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.SortedSet;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.network.PacketDistributor;

public class PolymorphNeoForgePacketDistributor implements IPolymorphNetwork {

  @Override
  public void sendPlayerRecipeSelectionC2S(Identifier resourceLocation) {
    ClientPacketDistributor.sendToServer(new CPacketPlayerRecipeSelection(resourceLocation));
  }

  @Override
  public void sendPersistentRecipeSelectionC2S(Identifier resourceLocation) {
    ClientPacketDistributor.sendToServer(new CPacketPersistentRecipeSelection(resourceLocation));
  }

  @Override
  public void sendPlayerPriorityC2S(List<String> namespaces, List<String> recipes) {
    try {
      ClientPacketDistributor.sendToServer(new CPacketPlayerPriority(namespaces, recipes));
    } catch (Exception e) {
      // Payloads are optional, so a server without Polymorph+ has no channel for this. Resolution
      // falls back to the pack list or first match.
      PolymorphConstants.LOG.debug("Could not send recipe source priority to the server", e);
    }
  }

  @Override
  public void sendPackPriorityS2C(ServerPlayer player, List<String> namespaces) {
    PacketDistributor.sendToPlayer(player, new SPacketPackPriority(namespaces, PolymorphServerConfig.isConflictsOnly()));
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
                                 Identifier selected) {
    HashSet<IRecipePair> set = null;

    if (recipesList != null) {
      set = new HashSet<>(recipesList);
    }
    PacketDistributor.sendToPlayer(player,
        new SPacketRecipesList(Optional.ofNullable(set), Optional.ofNullable(selected)));
  }

  @Override
  public void sendPlayerSyncS2C(ServerPlayer player, SortedSet<IRecipePair> recipesList,
                                Identifier selected) {
    HashSet<IRecipePair> set = null;

    if (recipesList != null) {
      set = new HashSet<>(recipesList);
    }
    PacketDistributor.sendToPlayer(player,
        new SPacketPlayerRecipeSync(Optional.ofNullable(set), Optional.ofNullable(selected)));
  }

  @Override
  public void sendBlockEntityListenerC2S(boolean add) {
    ClientPacketDistributor.sendToServer(new CPacketBlockEntityListener(add));
  }

  @Override
  public void sendUpdatePreviewS2C(ServerPlayer player) {
    PacketDistributor.sendToPlayer(player, SPacketUpdatePreview.INSTANCE);
  }

  @Override
  public void sendInWorldStateS2C(ServerPlayer player, BlockPos pos, int index,
                                  Identifier key, List<Option> options, int shown) {

    if (player.connection.hasChannel(SPacketInWorldState.TYPE)) {
      PacketDistributor.sendToPlayer(player, new SPacketInWorldState(pos, index, key, options, shown));
    }
  }

  @Override
  public void sendInWorldCycleC2S(BlockPos pos, int index) {
    net.minecraft.client.multiplayer.ClientPacketListener connection =
        net.minecraft.client.Minecraft.getInstance().getConnection();

    if (connection != null && connection.hasChannel(CPacketInWorldCycle.TYPE)) {
      ClientPacketDistributor.sendToServer(new CPacketInWorldCycle(pos, index));
    }
  }
}
