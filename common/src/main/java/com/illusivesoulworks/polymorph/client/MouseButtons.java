/*
 * Copyright (C) 2020-2026 Illusive Soulworks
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

package com.illusivesoulworks.polymorph.client;

import com.mojang.blaze3d.platform.InputConstants;

/**
 * Mouse button codes of the running game. {@code InputConstants.MOUSE_BUTTON_LEFT} and
 * {@code MOUSE_BUTTON_RIGHT} are compile-time constants that javac inlines, and 26.3 renumbered
 * the buttons from 0/1 to 1/3. Looking the keys up by name at runtime gives the right codes on
 * every version.
 */
public final class MouseButtons {

  public static final int LEFT = InputConstants.getKey("key.mouse.left").getValue();
  public static final int RIGHT = InputConstants.getKey("key.mouse.right").getValue();

  private MouseButtons() {
  }
}
