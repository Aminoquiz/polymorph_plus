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

package com.illusivesoulworks.polymorph.common;

import com.illusivesoulworks.polymorph.api.PolymorphApi;
import com.illusivesoulworks.polymorph.api.common.capability.IBlockEntityRecipeData;
import com.illusivesoulworks.polymorph.api.common.capability.IPlayerRecipeData;
import com.illusivesoulworks.polymorph.api.common.capability.IRecipeData;
import com.illusivesoulworks.polymorph.api.common.capability.IStackRecipeData;
import com.illusivesoulworks.polymorph.common.capability.PlayerRecipeData;
import com.illusivesoulworks.polymorph.server.PolymorphCommands;
import com.illusivesoulworks.polymorph.common.inworld.InWorldServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.level.ChunkEvent;
import net.minecraftforge.event.level.ChunkWatchEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerContainerEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerAboutToStartEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import com.illusivesoulworks.polymorph.common.priority.PriorityReloadListener;
import com.illusivesoulworks.polymorph.common.priority.RecipePriority;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

@SuppressWarnings("unused")
public class CommonEventsListener {

  @SubscribeEvent
  public void addReloadListeners(final AddReloadListenerEvent evt) {
    evt.addListener(
        new PriorityReloadListener(() -> PolymorphApi.common().getServer().orElse(null)));
  }

  // The client resolves conflicts too, so it needs the same pack ranking as the server.
  @SubscribeEvent
  public void playerLoggedIn(final PlayerEvent.PlayerLoggedInEvent evt) {

    if (evt.getEntity() instanceof ServerPlayer serverPlayer) {
      PolymorphApi.common().getPacketDistributor()
          .sendPackPriorityS2C(serverPlayer, RecipePriority.getPackNamespaces());
    }
  }

  @SubscribeEvent
  public void registerCommands(final RegisterCommandsEvent evt) {
    PolymorphCommands.register(evt.getDispatcher());
  }

  @SubscribeEvent
  public void registerCapabilities(final RegisterCapabilitiesEvent evt) {
    evt.register(IPlayerRecipeData.class);
    evt.register(IStackRecipeData.class);
    evt.register(IBlockEntityRecipeData.class);
  }

  @SubscribeEvent
  public void serverAboutToStart(final ServerAboutToStartEvent evt) {
    PolymorphApi.common().setServer(evt.getServer());
  }

  @SubscribeEvent
  public void playerClone(final PlayerEvent.Clone evt) {
    Player original = evt.getOriginal();
    original.reviveCaps();
    original.getCapability(PolymorphForgeCapabilities.PLAYER_RECIPE_DATA).ifPresent(
        oldData -> evt.getEntity().getCapability(PolymorphForgeCapabilities.PLAYER_RECIPE_DATA)
            .ifPresent(newData -> newData.readNBT(oldData.writeNBT())));
    original.invalidateCaps();
  }

  @SubscribeEvent
  public void playerLoggedOut(final PlayerEvent.PlayerLoggedOutEvent evt) {

    if (evt.getEntity() instanceof ServerPlayer serverPlayer) {
      PolymorphCommonEvents.playerDisconnected(serverPlayer);
    }
  }

  @SubscribeEvent
  public void serverStopped(final ServerStoppedEvent evt) {
    PolymorphApi.common().setServer(null);
  }

  @SubscribeEvent
  public void openContainer(final PlayerContainerEvent.Open evt) {
    PolymorphCommonEvents.openContainer(evt.getEntity(), evt.getContainer());
  }

  @SubscribeEvent
  public void chunkWatch(final ChunkWatchEvent.Watch evt) {
    InWorldServer.chunkWatched(evt.getPlayer(), evt.getLevel(), evt.getChunk());
  }

  @SubscribeEvent
  public void chunkUnload(final ChunkEvent.Unload evt) {

    if (evt.getLevel() instanceof ServerLevel serverLevel) {
      InWorldServer.chunkUnloaded(serverLevel, evt.getChunk().getPos());
    }
  }

  @SubscribeEvent(priority = EventPriority.LOWEST)
  public void blockBreak(final BlockEvent.BreakEvent evt) {

    if (!evt.isCanceled() && evt.getLevel() instanceof ServerLevel serverLevel &&
        InWorldServer.provider(evt.getState().getBlock()) != null) {
      InWorldServer.blockBroken(serverLevel, evt.getPos());
    }
  }

  @SubscribeEvent
  public void leftClickBlock(final PlayerInteractEvent.LeftClickBlock evt) {

    if (evt.getEntity() instanceof ServerPlayer serverPlayer &&
        InWorldServer.isAttackOnIndicator(serverPlayer, evt.getPos())) {
      evt.setCanceled(true);
    }
  }

  @SubscribeEvent
  public void levelTick(final TickEvent.LevelTickEvent evt) {

    if (evt.phase == TickEvent.Phase.END) {
      PolymorphCommonEvents.levelTick(evt.level);
    }
  }

  @SubscribeEvent
  public void attachCapabilities(final AttachCapabilitiesEvent<BlockEntity> evt) {
    BlockEntity be = evt.getObject();
    PolymorphApi.common().tryCreateRecipeData(be).ifPresent(
        recipeData -> {
          LazyOptional<IBlockEntityRecipeData> cap = LazyOptional.of(() -> recipeData);
          evt.addCapability(PolymorphForgeCapabilities.BLOCK_ENTITY_RECIPE_DATA_ID,
              new BlockEntityRecipeDataProvider(cap));
        });
  }

  @SubscribeEvent
  public void attachCapabilitiesPlayer(final AttachCapabilitiesEvent<Entity> evt) {
    Entity entity = evt.getObject();

    if (entity instanceof Player) {
      PlayerRecipeData data = new PlayerRecipeData((Player) entity);
      LazyOptional<IPlayerRecipeData> cap = LazyOptional.of(() -> data);
      evt.addCapability(PolymorphForgeCapabilities.PLAYER_RECIPE_DATA_ID,
          new PlayerRecipeDataProvider(cap));
    }
  }

  @SubscribeEvent
  public void attachCapabilitiesStack(final AttachCapabilitiesEvent<ItemStack> evt) {
    ItemStack stack = evt.getObject();
    PolymorphApi.common().tryCreateRecipeData(stack).ifPresent(
        recipeData -> {
          LazyOptional<IStackRecipeData> cap = LazyOptional.of(() -> recipeData);
          evt.addCapability(PolymorphForgeCapabilities.STACK_RECIPE_DATA_ID,
              new StackRecipeDataProvider(cap));
        });
  }

  private static record StackRecipeDataProvider(LazyOptional<IStackRecipeData> capability)
      implements ICapabilitySerializable<Tag> {

    @Nonnull
    @Override
    public <T> LazyOptional<T> getCapability(@Nonnull Capability<T> capability,
                                             @Nullable Direction direction) {
      return PolymorphForgeCapabilities.STACK_RECIPE_DATA.orEmpty(capability, this.capability);
    }

    @Override
    public Tag serializeNBT() {
      return this.capability.map(IRecipeData::writeNBT).orElse(new CompoundTag());
    }

    @Override
    public void deserializeNBT(Tag tag) {

      if (tag instanceof CompoundTag) {
        this.capability.ifPresent(recipeData -> recipeData.readNBT((CompoundTag) tag));
      }
    }
  }

  private static record PlayerRecipeDataProvider(LazyOptional<IPlayerRecipeData> capability)
      implements ICapabilitySerializable<Tag> {

    @Nonnull
    @Override
    public <T> LazyOptional<T> getCapability(@Nonnull Capability<T> capability,
                                             @Nullable Direction direction) {
      return PolymorphForgeCapabilities.PLAYER_RECIPE_DATA.orEmpty(capability, this.capability);
    }

    @Override
    public Tag serializeNBT() {
      return this.capability.map(IRecipeData::writeNBT).orElse(new CompoundTag());
    }

    @Override
    public void deserializeNBT(Tag tag) {

      if (tag instanceof CompoundTag) {
        this.capability.ifPresent(recipeData -> recipeData.readNBT((CompoundTag) tag));
      }
    }
  }

  private static record BlockEntityRecipeDataProvider(
      LazyOptional<IBlockEntityRecipeData> capability) implements ICapabilitySerializable<Tag> {

    @Nonnull
    @Override
    public <T> LazyOptional<T> getCapability(@Nonnull Capability<T> capability,
                                             @Nullable Direction direction) {
      return PolymorphForgeCapabilities.BLOCK_ENTITY_RECIPE_DATA.orEmpty(capability,
          this.capability);
    }

    @Override
    public Tag serializeNBT() {
      return this.capability.map(IRecipeData::writeNBT).orElse(new CompoundTag());
    }

    @Override
    public void deserializeNBT(Tag tag) {

      if (tag instanceof CompoundTag) {
        this.capability.ifPresent(recipeData -> recipeData.readNBT((CompoundTag) tag));
      }
    }
  }
}
