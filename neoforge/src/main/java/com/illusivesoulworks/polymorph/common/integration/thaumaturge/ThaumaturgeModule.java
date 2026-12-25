package com.illusivesoulworks.polymorph.common.integration.thaumaturge;

import com.illusivesoulworks.polymorph.common.integration.AbstractCompatibilityModule;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.crafting.RecipeHolder;

public class ThaumaturgeModule extends AbstractCompatibilityModule {

  private static final String MENU =
      "com.leclowndu93150.thaumaturge.content.workbench.MenuArcaneWorkbench";

  @Override
  protected void clientSetup() {
    ThaumaturgeClient.setup();
  }

  @Override
  protected boolean openContainer(AbstractContainerMenu containerMenu,
                                  ServerPlayer serverPlayerEntity) {
    return refresh(containerMenu);
  }

  @Override
  protected boolean selectRecipe(AbstractContainerMenu containerMenu, RecipeHolder<?> recipe) {
    return refresh(containerMenu);
  }

  static boolean isWorkbench(AbstractContainerMenu containerMenu) {
    return containerMenu != null && containerMenu.getClass().getName().equals(MENU);
  }

  // slotsChanged ignores any container other than the workbench's own.
  private static boolean refresh(AbstractContainerMenu containerMenu) {

    if (!isWorkbench(containerMenu)) {
      return false;
    }

    for (Slot slot : containerMenu.slots) {

      if (slot.container instanceof CraftingContainer grid) {
        containerMenu.slotsChanged(grid);
        return true;
      }
    }
    return false;
  }
}
