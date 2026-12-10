/*
 * Copyright (C) 2020-2026 Illusive Soulworks
 *
 * MC 26.1 fork. Children are extracted via extractRenderState, not render. AbstractWidget
 * mouseClicked now takes (MouseButtonEvent, boolean) — we wrap the mod's (mouseX, mouseY,
 * button) call into a synthetic MouseButtonEvent.
 */
package com.illusivesoulworks.polymorph.api.client.base;

import com.illusivesoulworks.polymorph.api.PolymorphApi;
import com.illusivesoulworks.polymorph.api.client.widgets.children.OpenSelectionButton;
import com.illusivesoulworks.polymorph.api.client.widgets.children.OutputWidget;
import com.illusivesoulworks.polymorph.api.client.widgets.children.SelectionWidget;
import com.illusivesoulworks.polymorph.api.common.base.IRecipePair;
import com.illusivesoulworks.polymorph.client.MouseButtons;
import com.illusivesoulworks.polymorph.client.PolymorphClientConfig;
import com.illusivesoulworks.polymorph.client.TutorialOverlay;
import com.illusivesoulworks.polymorph.client.look.PolymorphLook;
import com.illusivesoulworks.polymorph.platform.Services;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import com.mojang.datafixers.util.Pair;
import java.util.List;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeSet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.Slot;

public abstract class AbstractRecipesWidget implements IRecipesWidget {

  public static final WidgetSprites OUTPUT =
      new WidgetSprites(Identifier.fromNamespaceAndPath(PolymorphApi.MOD_ID, "output_button"),
          Identifier.fromNamespaceAndPath(PolymorphApi.MOD_ID, "output_button_highlighted"));
  public static final WidgetSprites CURRENT_OUTPUT = new WidgetSprites(
      Identifier.fromNamespaceAndPath(PolymorphApi.MOD_ID, "current_output"),
      Identifier.fromNamespaceAndPath(PolymorphApi.MOD_ID, "current_output_highlighted"));
  public static final WidgetSprites SELECTOR = new WidgetSprites(
      Identifier.fromNamespaceAndPath(PolymorphApi.MOD_ID, "selector_button"),
      Identifier.fromNamespaceAndPath(PolymorphApi.MOD_ID, "selector_button_highlighted"));
  public static final int BUTTON_X_OFFSET = 0;
  public static final int BUTTON_Y_OFFSET = -22;
  public static final int WIDGET_X_OFFSET = -4;
  public static final int WIDGET_Y_OFFSET = -26;

  protected final AbstractContainerScreen<?> containerScreen;
  protected final int xOffset;
  protected final int yOffset;
  private int anchorX;
  private int anchorY;

  protected SelectionWidget selectionWidget;
  protected OpenSelectionButton openButton;

  public AbstractRecipesWidget(AbstractContainerScreen<?> containerScreen, int xOffset,
                               int yOffset) {
    this.containerScreen = containerScreen;
    this.xOffset = xOffset;
    this.yOffset = yOffset;
  }

  public AbstractRecipesWidget(AbstractContainerScreen<?> containerScreen) {
    this(containerScreen, WIDGET_X_OFFSET, WIDGET_Y_OFFSET);
  }

  @Override
  public void initChildWidgets() {
    this.anchorX = this.getXPos();
    this.anchorY = this.getYPos();
    int bx = this.getXPos() + PolymorphClientConfig.getButtonOffsetX();
    int by = this.getYPos() + PolymorphClientConfig.getButtonOffsetY();
    int x = Services.CLIENT_PLATFORM.getScreenLeft(this.containerScreen) + bx;
    int y = Services.CLIENT_PLATFORM.getScreenTop(this.containerScreen) + by;
    this.selectionWidget =
        new SelectionWidget(x + this.xOffset, y + this.yOffset, bx + this.xOffset,
            by + this.yOffset, this.getOutputSprites(), this::selectRecipe,
            this.containerScreen);
    this.openButton = new OpenSelectionButton(this.containerScreen, bx, by,
        this.getSelectorSprites(),
        clickWidget -> this.selectionWidget.setActive(!this.selectionWidget.isActive()));
    this.openButton.visible = this.selectionWidget.getOutputWidgets().size() > 1;
    this.applyPinState();
  }

  private void applyPinState() {
    if (this.selectionWidget != null
        && PolymorphClientConfig.isPinSelector()
        && this.selectionWidget.getOutputWidgets().size() > 1) {
      this.selectionWidget.setActive(true);
    }
  }

  /**
   * True when the pointer is inside the 16x16 result slot, where shift+scroll cycles the
   * conflicting outputs.
   */
  private boolean isOverOutputSlot(double mouseX, double mouseY) {
    Slot slot = this.getOutputSlot();

    if (slot == null) {
      return false;
    }
    int x = Services.CLIENT_PLATFORM.getScreenLeft(this.containerScreen) + slot.x;
    int y = Services.CLIENT_PLATFORM.getScreenTop(this.containerScreen) + slot.y;
    return mouseX >= x && mouseX < x + 16 && mouseY >= y && mouseY < y + 16;
  }

  private static boolean isShiftDown() {
    Minecraft minecraft = Minecraft.getInstance();
    Window window = minecraft.getWindow();

    if (window == null) {
      return false;
    }
    // Screen.hasShiftDown() is gone on 26.x.
    return InputConstants.isKeyDown(InputConstants.KEY_LSHIFT)
        || InputConstants.isKeyDown(InputConstants.KEY_RSHIFT);
  }

  private boolean cycleSelection(double scrollY) {

    if (this.selectionWidget == null) {
      return false;
    }
    List<OutputWidget> outputs = this.selectionWidget.getOutputWidgets();

    if (outputs.size() < 2) {
      return false;
    }
    // Scroll up walks towards the start of the list, matching the selector's own arrows.
    int step = scrollY > 0 ? -1 : (scrollY < 0 ? 1 : 0);

    if (step == 0) {
      return false;
    }
    int current = -1;

    for (int i = 0; i < outputs.size(); i++) {

      if (outputs.get(i).isHighlighted()) {
        current = i;
        break;
      }
    }
    int next = current < 0 ? (step > 0 ? 0 : outputs.size() - 1)
        : Math.floorMod(current + step, outputs.size());
    Identifier target = outputs.get(next).getResourceLocation();
    // The server echoes the same selection back through the recipes-list sync.
    this.highlightRecipe(target);
    this.selectionWidget.scrollIntoView(target);
    this.selectRecipe(target);
    TutorialOverlay.onRecipePicked();
    TutorialOverlay.onScrollCycled();
    return true;
  }

  private boolean isOverOpenButton(double mouseX, double mouseY) {
    return this.openButton != null && this.openButton.visible
        && mouseX >= this.openButton.getX() && mouseX < this.openButton.getX() + this.openButton.getWidth()
        && mouseY >= this.openButton.getY() && mouseY < this.openButton.getY() + this.openButton.getHeight();
  }

  public WidgetSprites getSelectorSprites() {
    return SELECTOR;
  }

  public Pair<WidgetSprites, WidgetSprites> getOutputSprites() {
    return Pair.of(OUTPUT, CURRENT_OUTPUT);
  }

  // Moves by the anchor shift only, so offsets a subclass set in initChildWidgets (Traveler's
  // Backpack's own widget) survive.
  protected void resetWidgetOffsets() {
    int dx = this.getXPos() - this.anchorX;
    int dy = this.getYPos() - this.anchorY;

    if (dx == 0 && dy == 0) {
      return;
    }
    this.anchorX += dx;
    this.anchorY += dy;
    this.selectionWidget.setOffsets(this.selectionWidget.getXOffset() + dx,
        this.selectionWidget.getYOffset() + dy);
    this.openButton.setOffsets(this.openButton.getXOffset() + dx,
        this.openButton.getYOffset() + dy);
  }

  @Override
  public abstract void selectRecipe(Identifier resourceLocation);

  @Override
  public SelectionWidget getSelectionWidget() {
    return selectionWidget;
  }

  @Override
  public void highlightRecipe(Identifier resourceLocation) {

    if (this.selectionWidget != null) {
      this.selectionWidget.highlightButton(resourceLocation);
    }
  }

  @Override
  public void setRecipesList(Set<IRecipePair> recipesList, Identifier selected) {

    if (this.selectionWidget == null || this.openButton == null) {
      return;
    }
    SortedSet<IRecipePair> sorted = new TreeSet<>(recipesList);
    this.selectionWidget.setRecipeList(sorted);
    this.openButton.visible = recipesList.size() > 1;

    if (selected != null) {
      this.highlightRecipe(selected);
    }
    this.applyPinState();
  }

  @Override
  public void render(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY,
                     float renderPartialTicks) {

    // initChildWidgets stops partway when an unknown screen throws while being measured.
    if (this.selectionWidget == null || this.openButton == null) {
      return;
    }
    // Some screens move their slots after init (Tom's terminal in its tall layout).
    this.resetWidgetOffsets();
    this.selectionWidget.extractRenderState(guiGraphics, mouseX, mouseY, renderPartialTicks);
    this.openButton.extractRenderState(guiGraphics, mouseX, mouseY, renderPartialTicks);
    if (PolymorphClientConfig.isPinSelector() && this.openButton.visible) {
      int bx = this.openButton.getX() + this.openButton.getWidth() - 16;
      int by = this.openButton.getY();
      guiGraphics.fill(bx + 11, by, bx + 16, by + 5,
          PolymorphLook.ink(PolymorphLook.Ink.PIN_EDGE, 0xFF202020));
      guiGraphics.fill(bx + 12, by + 1, bx + 15, by + 4,
          PolymorphLook.ink(PolymorphLook.Ink.PIN_FACE, 0xFFFFD000));
    }
    TutorialOverlay.renderForOpenButton(guiGraphics, this.openButton.getX(),
        this.openButton.getY(), this.openButton.visible);
    TutorialOverlay.renderForSelector(guiGraphics,
        Services.CLIENT_PLATFORM.getScreenLeft(this.containerScreen) + 16,
        Services.CLIENT_PLATFORM.getScreenTop(this.containerScreen),
        this.selectionWidget.isActive(), this.selectionWidget.canScroll());
  }

  @Override
  public boolean mouseClicked(double mouseX, double mouseY, int button) {

    if (this.selectionWidget == null || this.openButton == null) {
      return false;
    }
    // 26.3 renumbered the mouse buttons (0/1 to 1/3).
    if (button == MouseButtons.RIGHT && this.isOverOpenButton(mouseX, mouseY)) {
      boolean next = !PolymorphClientConfig.isPinSelector();
      PolymorphClientConfig.setPinSelector(next);
      if (next) {
        this.applyPinState();
      }
      TutorialOverlay.onPinToggled();
      return true;
    }
    MouseButtonEvent event = new MouseButtonEvent(mouseX, mouseY, new MouseButtonInfo(button, 0));
    boolean pinned = PolymorphClientConfig.isPinSelector();

    if (button == MouseButtons.LEFT && pinned && this.isOverOpenButton(mouseX, mouseY)) {
      PolymorphClientConfig.setPinSelector(false);
      this.selectionWidget.setActive(false);
      return true;
    }
    if (this.openButton.mouseClicked(event, false)) {
      TutorialOverlay.onOpenButtonClicked();
      return true;
    } else if (this.selectionWidget.mouseClicked(event, false)) {
      boolean remembered = false;

      if (this.selectionWidget.wasLastClickArrow()) {
        TutorialOverlay.onScrolledOrArrowClicked();
      } else {
        TutorialOverlay.onRecipePicked();
        remembered = this.rememberSourceIfShiftHeld();
      }
      // A shift-click keeps the panel open so the player sees the star it set.
      if (!pinned && !remembered && !this.selectionWidget.wasLastClickArrow()) {
        this.selectionWidget.setActive(false);
      }
      return true;
    } else if (this.selectionWidget.isActive()) {

      if (pinned) {
        return false;
      }
      if (!this.openButton.mouseClicked(event, false)) {
        this.selectionWidget.setActive(false);
      }
      return true;
    }
    return false;
  }

  /**
   * On shift-click, moves the picked recipe's id to the front of the player's preference list
   * and uploads it, so every conflict offering that recipe resolves to it. The selector then
   * draws a star on that candidate.
   */
  private boolean rememberSourceIfShiftHeld() {

    if (!isShiftDown()) {
      return false;
    }
    Identifier picked = this.selectionWidget.getLastSelected();

    if (picked == null) {
      return false;
    }

    // The stars refresh even when the list did not move, so a repeat shift-click still shows them.
    if (PolymorphClientConfig.promoteRecipe(picked.toString())) {
      PolymorphApi.getInstance().getNetwork()
          .sendPlayerPriorityC2S(PolymorphClientConfig.getPriorityNamespaces(),
              PolymorphClientConfig.getPriorityRecipes());
    }
    this.selectionWidget.refreshPreferred();
    TutorialOverlay.onSourceRemembered();
    return true;
  }

  @Override
  public boolean mouseScrolled(double mouseX, double mouseY, double scrollY) {
    if (PolymorphClientConfig.isScrollCycle() && isShiftDown()
        && this.isOverOutputSlot(mouseX, mouseY) && this.cycleSelection(scrollY)) {
      return true;
    }
    if (this.selectionWidget != null && this.selectionWidget.isActive()) {
      boolean consumed = this.selectionWidget.mouseScrolled(mouseX, mouseY, scrollY);
      if (consumed) {
        TutorialOverlay.onScrolledOrArrowClicked();
      }
      return consumed;
    }
    return false;
  }

  @Override
  public int getXPos() {
    return this.getOutputSlot().x + BUTTON_X_OFFSET;
  }

  @Override
  public int getYPos() {
    return this.getOutputSlot().y + BUTTON_Y_OFFSET;
  }
}
