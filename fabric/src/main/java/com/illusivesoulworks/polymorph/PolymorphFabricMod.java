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

package com.illusivesoulworks.polymorph;

import com.illusivesoulworks.polymorph.common.CommonEventsListener;
import com.illusivesoulworks.polymorph.common.attachment.PolymorphFabricAttachments;
import com.illusivesoulworks.polymorph.common.network.client.CPacketBlockEntityListener;
import com.illusivesoulworks.polymorph.common.network.client.CPacketInWorldCycle;
import com.illusivesoulworks.polymorph.common.network.client.CPacketPersistentRecipeSelection;
import com.illusivesoulworks.polymorph.common.network.client.CPacketPlayerPriority;
import com.illusivesoulworks.polymorph.common.network.client.CPacketPlayerRecipeSelection;
import com.illusivesoulworks.polymorph.common.network.server.SPacketHighlightRecipe;
import com.illusivesoulworks.polymorph.common.network.server.SPacketInWorldState;
import com.illusivesoulworks.polymorph.common.network.server.SPacketPackPriority;
import com.illusivesoulworks.polymorph.common.network.server.SPacketPlayerRecipeSync;
import com.illusivesoulworks.polymorph.common.network.server.SPacketRecipesList;
import com.illusivesoulworks.polymorph.common.network.server.SPacketUpdatePreview;
import com.illusivesoulworks.polymorph.server.PolymorphCommands;
import java.util.function.BiConsumer;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

public class PolymorphFabricMod implements ModInitializer {

  @Override
  public void onInitialize() {
    PolymorphCommonMod.init();
    PolymorphCommonMod.setup();
    registerPayloads();
    PolymorphFabricAttachments.setup();
    CommandRegistrationCallback.EVENT.register(
        (dispatcher, registryAccess, environment) -> PolymorphCommands.register(dispatcher));
    CommonEventsListener.setup();
  }

  public static void registerPayloads() {
    PayloadTypeRegistry.serverboundPlay()
        .register(CPacketPlayerRecipeSelection.TYPE, CPacketPlayerRecipeSelection.STREAM_CODEC);
    PayloadTypeRegistry.serverboundPlay().register(CPacketPersistentRecipeSelection.TYPE,
        CPacketPersistentRecipeSelection.STREAM_CODEC);
    PayloadTypeRegistry.serverboundPlay()
        .register(CPacketBlockEntityListener.TYPE, CPacketBlockEntityListener.STREAM_CODEC);
    PayloadTypeRegistry.serverboundPlay()
        .register(CPacketPlayerPriority.TYPE, CPacketPlayerPriority.STREAM_CODEC);
    PayloadTypeRegistry.clientboundPlay()
        .register(SPacketPackPriority.TYPE, SPacketPackPriority.STREAM_CODEC);
    PayloadTypeRegistry.clientboundPlay()
        .register(SPacketHighlightRecipe.TYPE, SPacketHighlightRecipe.STREAM_CODEC);
    PayloadTypeRegistry.clientboundPlay()
        .register(SPacketPlayerRecipeSync.TYPE, SPacketPlayerRecipeSync.STREAM_CODEC);
    PayloadTypeRegistry.clientboundPlay()
        .register(SPacketRecipesList.TYPE, SPacketRecipesList.STREAM_CODEC);
    PayloadTypeRegistry.clientboundPlay()
        .register(SPacketUpdatePreview.TYPE, SPacketUpdatePreview.STREAM_CODEC);
    PayloadTypeRegistry.clientboundPlay()
        .register(SPacketInWorldState.TYPE, SPacketInWorldState.STREAM_CODEC);
    PayloadTypeRegistry.serverboundPlay()
        .register(CPacketInWorldCycle.TYPE, CPacketInWorldCycle.STREAM_CODEC);

    registerServerReceiver(CPacketPlayerRecipeSelection.TYPE, CPacketPlayerRecipeSelection::handle);
    registerServerReceiver(CPacketPersistentRecipeSelection.TYPE,
        CPacketPersistentRecipeSelection::handle);
    registerServerReceiver(CPacketBlockEntityListener.TYPE, CPacketBlockEntityListener::handle);
    registerServerReceiver(CPacketPlayerPriority.TYPE, CPacketPlayerPriority::handle);
    registerServerReceiver(CPacketInWorldCycle.TYPE, CPacketInWorldCycle::handle);
  }

  private static <M extends CustomPacketPayload> void registerServerReceiver(
      CustomPacketPayload.Type<M> type,
      BiConsumer<M, ServerPlayer> handler) {
    ServerPlayNetworking.registerGlobalReceiver(type, (payload, context) -> {
      ServerPlayer serverPlayer = context.player();
      MinecraftServer server = context.server();

      if (server != null) {
        server.execute(() -> handler.accept(payload, serverPlayer));
      }
    });
  }
}
