package com.illusivesoulworks.polymorph.mixin.integration.thaumaturge;

import com.illusivesoulworks.polymorph.api.PolymorphApi;
import java.util.Optional;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@SuppressWarnings("unused")
@Pseudo
@Mixin(
    targets = "com.leclowndu93150.thaumaturge.content.workbench.MenuArcaneWorkbench",
    remap = false)
public abstract class MixinMenuArcaneWorkbench {

  @Shadow
  @Final
  private Player player;

  @Unique
  private boolean polymorph$resolved;

  @Redirect(
      at = @At(
          value = "INVOKE",
          target = "Lnet/minecraft/world/item/crafting/RecipeManager;getRecipeFor(Lnet/minecraft/world/item/crafting/RecipeType;Lnet/minecraft/world/item/crafting/RecipeInput;Lnet/minecraft/world/level/Level;)Ljava/util/Optional;"),
      method = "findVanillaRecipe",
      require = 1)
  private <I extends RecipeInput, T extends Recipe<I>> Optional<RecipeHolder<T>> polymorph$getRecipe(
      RecipeManager recipeManager, RecipeType<T> type, I input, Level level) {
    this.polymorph$resolved = true;
    return PolymorphApi.getInstance().getRecipeManager()
        .getPlayerRecipe((AbstractContainerMenu) (Object) this, type, input, level, this.player);
  }

  // An arcane result or an empty grid skips the crafting lookup.
  @Inject(at = @At("RETURN"), method = "updateResult", require = 1)
  private void polymorph$clearRecipes(CallbackInfo ci) {

    if (!this.polymorph$resolved && this.player instanceof ServerPlayer serverPlayer &&
        serverPlayer.containerMenu == (Object) this) {
      PolymorphApi.getInstance().getNetwork().sendRecipesListS2C(serverPlayer);
    }
    this.polymorph$resolved = false;
  }
}
