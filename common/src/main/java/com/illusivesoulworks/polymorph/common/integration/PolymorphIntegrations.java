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

package com.illusivesoulworks.polymorph.common.integration;

import com.google.common.collect.ImmutableSet;
import com.illusivesoulworks.polymorph.platform.Services;
import java.util.Arrays;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.BlockEntity;

public class PolymorphIntegrations {

  private static final Map<String, AbstractCompatibilityModule> ACTIVE_INTEGRATIONS =
      new ConcurrentHashMap<>();

  private static final Map<String, Supplier<Supplier<AbstractCompatibilityModule>>> INTEGRATIONS =
      Services.INTEGRATION_PLATFORM.createCompatibilityModules();

  public static void init() {
    INTEGRATIONS.forEach((modid, supplier) -> {

      if (Services.PLATFORM.isModLoaded(modid)) {
        ACTIVE_INTEGRATIONS.put(modid, supplier.get().get());
      }
    });
  }

  public static void setup() {

    for (AbstractCompatibilityModule integration : get()) {
      integration.setup();
    }
  }

  public static void clientSetup() {

    for (AbstractCompatibilityModule integration : get()) {
      integration.clientSetup();
    }
  }

  public static void selectRecipe(BlockEntity blockEntity, AbstractContainerMenu containerMenu,
                                  RecipeHolder<?> recipe) {

    for (AbstractCompatibilityModule integration : PolymorphIntegrations.get()) {

      if (integration.selectRecipe(blockEntity, recipe) ||
          integration.selectRecipe(containerMenu, recipe)) {
        return;
      }
    }
  }

  public static void selectRecipe(AbstractContainerMenu containerMenu,
                                  RecipeHolder<?> recipe) {

    for (AbstractCompatibilityModule integration : PolymorphIntegrations.get()) {

      if (integration.selectRecipe(containerMenu, recipe)) {
        return;
      }
    }
  }

  public static void openContainer(AbstractContainerMenu containerMenu, ServerPlayer serverPlayer) {

    for (AbstractCompatibilityModule integration : get()) {

      if (integration.openContainer(containerMenu, serverPlayer)) {
        return;
      }
    }
  }

  public static Set<AbstractCompatibilityModule> get() {
    return ImmutableSet.copyOf(ACTIVE_INTEGRATIONS.values());
  }

  public static void disable(String id) {
    INTEGRATIONS.remove(id);
    AbstractCompatibilityModule module = ACTIVE_INTEGRATIONS.remove(id);

    if (module != null) {
      module.disable();
    }
  }

  public enum Mod {
    REI("roughlyenoughitems", true, Loader.FABRIC, Loader.NEOFORGE),
    JEI("jei", true, Loader.FABRIC, Loader.FORGE, Loader.NEOFORGE),
    EMI("emi", true, Loader.FABRIC, Loader.NEOFORGE),
    QUICKBENCH("quickbench", true, Loader.FABRIC),
    FASTFURNACE("fastfurnace", true, Loader.NEOFORGE),
    FASTWORKBENCH("fastbench", true, Loader.NEOFORGE),
    FASTSUITE("fastsuite", true, Loader.NEOFORGE),
    STORAGENETWORK("storagenetwork", true, Loader.NEOFORGE),
    CYCLIC("cyclic", true, Loader.NEOFORGE),
    CRAFTINGSLOTS("craftingslots", true, Loader.FABRIC, Loader.NEOFORGE),
    INVCRAFTING("invcrafting", true, Loader.NEOFORGE),
    CRAFTINGSTATION("craftingstation", true, Loader.NEOFORGE),
    IRONFURNACES("ironfurnaces", true, Loader.NEOFORGE),
    BETTERFURNACES("betterfurnacesreforged", true, Loader.FABRIC, Loader.NEOFORGE),
    THAUMATURGE("thaumaturge", true, Loader.NEOFORGE),
    TOMS_STORAGE("toms_storage", true, Loader.FABRIC, Loader.NEOFORGE),
    SOPHISTICATEDCORE("sophisticatedcore", true, Loader.NEOFORGE),
    OVERGEARED("overgeared", true, Loader.NEOFORGE),
    HEPHAESTUS("hephaestus", true, Loader.NEOFORGE),
    BLOCKPACK("bf_blockpack", true, Loader.NEOFORGE),
    INTEGRATEDTERMINALS("integratedterminals", true, Loader.NEOFORGE);

    private final String id;
    private final boolean defaultValue;
    private final Loader[] loaders;

    Mod(String id, Loader defaultLoader, Loader... extraLoaders) {
      this(id, false, defaultLoader, extraLoaders);
    }

    Mod(String id, boolean defaultValue, Loader defaultLoader, Loader... extraLoaders) {
      this.id = id;
      this.defaultValue = defaultValue;
      this.loaders = new Loader[extraLoaders.length + 1];
      this.loaders[0] = defaultLoader;
      System.arraycopy(extraLoaders, 0, this.loaders, 1, this.loaders.length - 1);
    }

    public boolean getDefaultValue() {
      return this.defaultValue;
    }

    public String getId() {
      return this.id;
    }

    public static Mod[] values(Loader loader) {
      return Arrays.stream(Mod.values())
          .filter(mod -> Arrays.stream(mod.loaders).anyMatch(test -> test == loader))
          .toArray(Mod[]::new);
    }
  }

  public enum Loader {
    FABRIC,
    FORGE,
    NEOFORGE
  }
}
