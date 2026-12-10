package com.illusivesoulworks.polymorph.common.integration.integratedterminals;

import com.illusivesoulworks.polymorph.api.client.PolymorphWidgets;
import com.illusivesoulworks.polymorph.api.client.widgets.PlayerRecipesWidget;
import com.illusivesoulworks.polymorph.api.common.base.IRecipePair;
import java.util.Set;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.resources.Identifier;
import org.cyclops.integratedterminals.core.terminalstorage.TerminalStorageTabIngredientComponentItemStackCraftingCommon;
import org.cyclops.integratedterminals.inventory.container.ContainerTerminalStorageBase;

public class IntegratedTerminalsClient {

  public static void setup() {
    PolymorphWidgets.getInstance().registerWidget(containerScreen -> {
      TerminalStorageTabIngredientComponentItemStackCraftingCommon tab =
          IntegratedTerminalsModule.getCraftingTab(containerScreen.getMenu());
      return tab == null ? null : new CraftingTabWidget(containerScreen, tab);
    });
  }

  // The result slot stays in the menu on every tab; the terminal parks it at Integer.MIN_VALUE
  // while another tab is shown, so the children are laid out the first time the tab shows.
  private static class CraftingTabWidget extends PlayerRecipesWidget {

    private final ContainerTerminalStorageBase<?> terminal;
    private final String tabName;
    private boolean laidOut;
    private Set<IRecipePair> recipes;
    private Identifier selected;

    CraftingTabWidget(AbstractContainerScreen<?> containerScreen,
                      TerminalStorageTabIngredientComponentItemStackCraftingCommon tab) {
      super(containerScreen, tab.getSlotCrafting());
      this.terminal = (ContainerTerminalStorageBase<?>) containerScreen.getMenu();
      this.tabName = tab.getName().toString();
    }

    private boolean isShown() {
      return this.tabName.equals(this.terminal.getSelectedTab())
          && this.getOutputSlot().x != Integer.MIN_VALUE;
    }

    @Override
    public void initChildWidgets() {

      if (this.isShown()) {
        super.initChildWidgets();
        this.laidOut = true;

        if (this.recipes != null) {
          super.setRecipesList(this.recipes, this.selected);
        }
      }
    }

    @Override
    public void setRecipesList(Set<IRecipePair> recipesList, Identifier selected) {
      this.recipes = recipesList;
      this.selected = selected;
      super.setRecipesList(recipesList, selected);
    }

    @Override
    public void render(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTicks) {

      if (!this.isShown()) {
        return;
      }
      if (!this.laidOut) {
        this.initChildWidgets();
      }
      super.render(guiGraphics, mouseX, mouseY, partialTicks);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
      return this.isShown() && super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollY) {
      return this.isShown() && super.mouseScrolled(mouseX, mouseY, scrollY);
    }
  }
}
