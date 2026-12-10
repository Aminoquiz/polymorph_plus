/*
 * Copyright (C) 2020-2026 Illusive Soulworks
 *
 * Polymorph is free software: you can redistribute it and/or modify it
 * under the terms of the GNU Lesser General Public License v3.0-or-later.
 */

package com.illusivesoulworks.polymorph.common;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.illusivesoulworks.polymorph.PolymorphConstants;
import com.illusivesoulworks.polymorph.platform.Services;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Server settings in {@code config/polymorph_plus_server.json}, read when the server loads its
 * datapacks and again on every {@code /reload}.
 *
 * <p>{@code conflictsOnly} turns off recipe choice, the screen and in-world selectors, priority
 * lists and integrations, so recipe lookup returns what vanilla returns. Only
 * {@code /polymorph conflicts} stays. The client learns the server's value from the pack
 * priority packet.
 */
public final class PolymorphServerConfig {

  private static final String FILE_NAME = "polymorph_plus_server.json";
  private static final String KEY_CONFLICTS_ONLY = "conflictsOnly";

  private static volatile boolean conflictsOnly;
  private static volatile boolean clientConflictsOnly;

  private PolymorphServerConfig() {
  }

  /** True when Polymorph+ only reports conflicts on the given side. */
  public static boolean isConflictsOnly(boolean clientSide) {
    return clientSide ? clientConflictsOnly : conflictsOnly;
  }

  public static boolean isConflictsOnly() {
    return conflictsOnly;
  }

  public static void setClientConflictsOnly(boolean value) {
    clientConflictsOnly = value;
  }

  public static void load() {
    Path path = Services.PLATFORM.getConfigDir().resolve(FILE_NAME);
    boolean value = false;

    try {
      if (Files.exists(path)) {
        JsonObject obj = JsonParser.parseString(Files.readString(path)).getAsJsonObject();

        if (obj.has(KEY_CONFLICTS_ONLY)) {
          value = obj.get(KEY_CONFLICTS_ONLY).getAsBoolean();
        }
      } else {
        JsonObject obj = new JsonObject();
        obj.addProperty(KEY_CONFLICTS_ONLY, false);
        Files.createDirectories(path.getParent());
        Files.writeString(path, new GsonBuilder().setPrettyPrinting().create().toJson(obj));
      }
    } catch (Exception e) {
      PolymorphConstants.LOG.error("Failed to read {}", path, e);
    }

    if (value != conflictsOnly && value) {
      PolymorphConstants.LOG.info("Conflicts-only mode: recipe choice is off");
    }
    conflictsOnly = value;
  }
}
