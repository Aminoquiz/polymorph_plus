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

package com.illusivesoulworks.polymorph.common.attachment;

import com.illusivesoulworks.polymorph.api.common.capability.IRecipeData;
import com.mojang.serialization.Codec;
import java.util.function.Function;
import net.minecraft.nbt.CompoundTag;

/**
 * The recipe data of one holder, or the saved tag until a holder reads it. The data is rebuilt
 * when the holder changes, as for a player copied on respawn.
 */
public final class RecipeDataHolder {

  public static final Codec<RecipeDataHolder> CODEC =
      CompoundTag.CODEC.xmap(RecipeDataHolder::new, RecipeDataHolder::save);

  private CompoundTag saved;
  private IRecipeData<?> data;

  private RecipeDataHolder(CompoundTag saved) {
    this.saved = saved;
  }

  RecipeDataHolder(IRecipeData<?> data) {
    this.data = data;
  }

  private CompoundTag save() {
    return this.data != null ? this.data.writeNBT(null) : this.saved;
  }

  @SuppressWarnings("unchecked")
  <O, D extends IRecipeData<?>> D bind(O owner, Function<O, D> factory) {

    if (this.data == null || this.data.getOwner() != owner) {
      D created = factory.apply(owner);

      if (created == null) {
        return null;
      }
      CompoundTag tag = this.save();

      if (tag != null) {
        created.readNBT(null, tag);
      }
      this.data = created;
      this.saved = null;
    }
    return (D) this.data;
  }
}
