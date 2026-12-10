package com.illusivesoulworks.polymorph.common.integration.integratedterminals;

import com.illusivesoulworks.polymorph.common.integration.AbstractCompatibilityModule;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.cyclops.integratedterminals.api.terminalstorage.ITerminalStorageTabCommon;
import org.cyclops.integratedterminals.core.terminalstorage.TerminalStorageTabIngredientComponentItemStackCraftingCommon;
import org.cyclops.integratedterminals.inventory.container.ContainerTerminalStorageBase;

public class IntegratedTerminalsModule extends AbstractCompatibilityModule {

  public static TerminalStorageTabIngredientComponentItemStackCraftingCommon getCraftingTab(
      AbstractContainerMenu containerMenu) {

    if (containerMenu instanceof ContainerTerminalStorageBase<?> terminal) {

      for (ITerminalStorageTabCommon tab : terminal.getTabsCommon().values()) {

        if (tab instanceof TerminalStorageTabIngredientComponentItemStackCraftingCommon crafting) {
          return crafting;
        }
      }
    }
    return null;
  }

  @Override
  protected void clientSetup() {
    IntegratedTerminalsClient.setup();
  }

  @Override
  protected boolean openContainer(AbstractContainerMenu containerMenu,
                                  ServerPlayer serverPlayerEntity) {
    return refresh(containerMenu, serverPlayerEntity);
  }

  @Override
  protected boolean selectRecipe(AbstractContainerMenu containerMenu, RecipeHolder<?> recipe) {

    if (!(recipe.value() instanceof CraftingRecipe)) {
      return false;
    }

    for (Slot slot : containerMenu.slots) {

      if (slot.container instanceof Inventory inventory) {
        return refresh(containerMenu, inventory.player);
      }
    }
    return false;
  }

  private static boolean refresh(AbstractContainerMenu containerMenu, Player player) {
    TerminalStorageTabIngredientComponentItemStackCraftingCommon tab =
        getCraftingTab(containerMenu);

    if (tab == null) {
      return false;
    }
    ((ContainerTerminalStorageBase<?>) containerMenu).getVariableInventory().ifPresent(
        variables -> tab.updateCraftingResult(player, containerMenu, variables));
    return true;
  }
}
