/*
 * SPDX-FileCopyrightText: Octavia Togami <octy@octyl.net>
 * SPDX-License-Identifier: MPL-2.0
 */

package dev.dracony.minecraft.fix;

import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Primary mod class.
 */
@Mod(DraconyFix.MOD_ID)
public class DraconyFix {
    /**
     * The mod's ID.
     */
    public static final String MOD_ID = "dracony_fix";
    /**
     * The mod's logger.
     */
    public static final Logger LOGGER = LoggerFactory.getLogger(DraconyFix.class);

    /**
     * Create a new instance of the mod.
     */
    public DraconyFix() {
    }

}
