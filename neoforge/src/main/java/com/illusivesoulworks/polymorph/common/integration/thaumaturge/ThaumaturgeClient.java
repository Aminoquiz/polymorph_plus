package com.illusivesoulworks.polymorph.common.integration.thaumaturge;

import com.illusivesoulworks.polymorph.api.client.PolymorphWidgets;
import com.illusivesoulworks.polymorph.api.client.widgets.PlayerRecipesWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;

public class ThaumaturgeClient {

  private static final int BUTTON_X_SHIFT = 28;

  public static void setup() {
    PolymorphWidgets widgets = PolymorphWidgets.getInstance();
    widgets.registerWidget(screen -> ThaumaturgeModule.isWorkbench(screen.getMenu())
        ? new ArcaneWorkbenchWidget(screen, widgets.findResultSlot(screen)) : null);
  }

  // The available vis is written above the result slot, where the button normally sits.
  private static class ArcaneWorkbenchWidget extends PlayerRecipesWidget {

    ArcaneWorkbenchWidget(AbstractContainerScreen<?> screen, Slot outputSlot) {
      super(screen, outputSlot);
    }

    @Override
    public int getXPos() {
      return this.getOutputSlot().x + BUTTON_X_SHIFT;
    }

    @Override
    public int getYPos() {
      return this.getOutputSlot().y;
    }
  }
}
