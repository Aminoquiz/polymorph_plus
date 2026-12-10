/*
 * Copyright (C) 2020-2026 Illusive Soulworks
 *
 * Polymorph is free software: you can redistribute it and/or modify it
 * under the terms of the GNU Lesser General Public License v3.0-or-later.
 */

package com.illusivesoulworks.polymorph.common.network.server;

import com.illusivesoulworks.polymorph.common.PolymorphServerConfig;
import com.illusivesoulworks.polymorph.api.PolymorphApi;
import com.illusivesoulworks.polymorph.common.priority.RecipePriority;
import java.util.List;
import javax.annotation.Nonnull;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * The datapack source-priority list, sent on join and on every {@code /reload}. The client
 * needs it because some menus resolve on the client too (AE2's pattern encoding terminal). An
 * empty list is still sent, to clear the previous world's list. Also carries the server's
 * conflicts-only flag, which hides the client's selectors.
 */
public record SPacketPackPriority(List<String> namespaces, boolean conflictsOnly)
    implements CustomPacketPayload {

  public static final int MAX_ENTRIES = 256;
  public static final int MAX_LENGTH = 64;

  public static final Type<SPacketPackPriority> TYPE = new Type<>(
      ResourceLocation.fromNamespaceAndPath(PolymorphApi.MOD_ID, "pack_priority"));
  public static final StreamCodec<FriendlyByteBuf, SPacketPackPriority> STREAM_CODEC =
      StreamCodec.composite(
          ByteBufCodecs.stringUtf8(MAX_LENGTH).apply(ByteBufCodecs.list(MAX_ENTRIES)),
          SPacketPackPriority::namespaces,
          ByteBufCodecs.BOOL,
          SPacketPackPriority::conflictsOnly,
          SPacketPackPriority::new);

  public static void handle(SPacketPackPriority packet) {
    RecipePriority.setClientPackNamespaces(packet.namespaces());
    PolymorphServerConfig.setClientConflictsOnly(packet.conflictsOnly());
  }

  @Nonnull
  @Override
  public Type<? extends CustomPacketPayload> type() {
    return TYPE;
  }
}
