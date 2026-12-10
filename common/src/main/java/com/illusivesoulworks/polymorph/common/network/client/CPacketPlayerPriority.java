/*
 * Copyright (C) 2020-2026 Illusive Soulworks
 *
 * Polymorph is free software: you can redistribute it and/or modify it
 * under the terms of the GNU Lesser General Public License v3.0-or-later.
 */

package com.illusivesoulworks.polymorph.common.network.client;

import com.illusivesoulworks.polymorph.api.PolymorphApi;
import com.illusivesoulworks.polymorph.api.common.capability.IPlayerRecipeData;
import java.util.List;
import javax.annotation.Nonnull;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

/**
 * The player's preference lists, most preferred first, sent on join and on every change.
 * {@code recipes} holds the recipe ids written by shift-clicking an output and outranks
 * {@code namespaces}. Both lists are bounded on both ends, since the client supplies them.
 */
public record CPacketPlayerPriority(List<String> namespaces,
                                    List<String> recipes) implements CustomPacketPayload {

  public static final int MAX_ENTRIES = 64;
  public static final int MAX_LENGTH = 64;
  public static final int MAX_RECIPES = 256;
  public static final int MAX_RECIPE_LENGTH = 256;

  public static final Type<CPacketPlayerPriority> TYPE = new Type<>(
      ResourceLocation.fromNamespaceAndPath(PolymorphApi.MOD_ID, "player_priority"));
  public static final StreamCodec<FriendlyByteBuf, CPacketPlayerPriority> STREAM_CODEC =
      StreamCodec.composite(
          ByteBufCodecs.stringUtf8(MAX_LENGTH).apply(ByteBufCodecs.list(MAX_ENTRIES)),
          CPacketPlayerPriority::namespaces,
          ByteBufCodecs.stringUtf8(MAX_RECIPE_LENGTH).apply(ByteBufCodecs.list(MAX_RECIPES)),
          CPacketPlayerPriority::recipes,
          CPacketPlayerPriority::new);

  public static void handle(CPacketPlayerPriority packet, ServerPlayer player) {
    IPlayerRecipeData recipeData = PolymorphApi.getInstance().getPlayerRecipeData(player);

    if (recipeData != null) {
      recipeData.setPriorityNamespaces(packet.namespaces());
      recipeData.setPriorityRecipes(packet.recipes());
    }
  }

  @Nonnull
  @Override
  public Type<? extends CustomPacketPayload> type() {
    return TYPE;
  }
}
