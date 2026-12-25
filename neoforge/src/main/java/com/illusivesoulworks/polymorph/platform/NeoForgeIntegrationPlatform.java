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

package com.illusivesoulworks.polymorph.platform;

import com.illusivesoulworks.polymorph.common.integration.AbstractCompatibilityModule;
import com.illusivesoulworks.polymorph.common.integration.PolymorphIntegrations;
import com.illusivesoulworks.polymorph.common.integration.craftingslots.CraftingSlotsModule;
import com.illusivesoulworks.polymorph.common.integration.integratedterminals.IntegratedTerminalsModule;
import com.illusivesoulworks.polymorph.common.integration.craftingstation.CraftingStationModule;
import com.illusivesoulworks.polymorph.common.integration.fastfurnace.FastFurnaceModule;
import com.illusivesoulworks.polymorph.common.integration.sophisticatedcore.SophisticatedCoreModule;
import com.illusivesoulworks.polymorph.common.integration.thaumaturge.ThaumaturgeModule;
import com.illusivesoulworks.polymorph.common.integration.toms_storage.TomsStorageModule;
import com.illusivesoulworks.polymorph.common.integration.travelersbackpack.TravelersBackpackModule;
import com.illusivesoulworks.polymorph.common.integration.storagenetwork.StorageNetworkModule;
import com.illusivesoulworks.polymorph.common.integration.cyclic.CyclicModule;
import com.illusivesoulworks.polymorph.common.integration.invcrafting.InvCraftingModule;
import com.illusivesoulworks.polymorph.common.integration.ironfurnaces.IronFurnacesModule;
import com.illusivesoulworks.polymorph.platform.services.IIntegrationPlatform;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

public class NeoForgeIntegrationPlatform implements IIntegrationPlatform {

  @Override
  public Map<String, Supplier<Supplier<AbstractCompatibilityModule>>> createCompatibilityModules() {
    Map<String, Supplier<Supplier<AbstractCompatibilityModule>>> modules = new HashMap<>();
    modules.put(PolymorphIntegrations.Mod.CRAFTINGSLOTS.getId(), () -> CraftingSlotsModule::new);
    modules.put(PolymorphIntegrations.Mod.CRAFTINGSTATION.getId(), () -> CraftingStationModule::new);
    modules.put(PolymorphIntegrations.Mod.FASTFURNACE.getId(), () -> FastFurnaceModule::new);
    modules.put(PolymorphIntegrations.Mod.TOMS_STORAGE.getId(), () -> TomsStorageModule::new);
    modules.put(PolymorphIntegrations.Mod.TRAVELERSBACKPACK.getId(),
        () -> TravelersBackpackModule::new);
    modules.put(PolymorphIntegrations.Mod.STORAGENETWORK.getId(), () -> StorageNetworkModule::new);
    modules.put(PolymorphIntegrations.Mod.CYCLIC.getId(), () -> CyclicModule::new);
    modules.put(PolymorphIntegrations.Mod.INVCRAFTING.getId(), () -> InvCraftingModule::new);
    modules.put(PolymorphIntegrations.Mod.IRONFURNACES.getId(), () -> IronFurnacesModule::new);
    modules.put(PolymorphIntegrations.Mod.SOPHISTICATEDCORE.getId(),
        () -> SophisticatedCoreModule::new);
    modules.put(PolymorphIntegrations.Mod.INTEGRATEDTERMINALS.getId(),
        () -> IntegratedTerminalsModule::new);
    modules.put(PolymorphIntegrations.Mod.THAUMATURGE.getId(), () -> ThaumaturgeModule::new);
    return modules;
  }
}
