/*
 * This file is part of Armor Visibility.
 * A copy of this program can be found at https://github.com/Trikzon/armor-visibility.
 * Copyright (C) 2023 Dion Tryban
 *
 * Armor Visibility is free software: you can redistribute it and/or modify it
 * under the terms of the GNU Lesser General Public License as published by the
 * Free Software Foundation, either version 3 of the License, or (at your
 * option) any later version.
 *
 * Armor Visibility is distributed in the hope that it will be useful, but
 * WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY
 * or FITNESS FOR A PARTICULAR PURPOSE. See the GNU Lesser General Public
 * License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with Armor Visibility. If not, see <https://www.gnu.org/licenses/>.
 */

package com.diontryban.armor_visibility.client;

import com.diontryban.armor_visibility.ArmorVisibility;
import com.diontryban.armor_visibility.client.gui.screens.ArmorVisibilityOptionsScreen;
import com.diontryban.ash.api.client.event.ClientTickEvents;
import com.diontryban.ash.api.client.gui.screens.ModOptionsScreenRegistry;
import com.diontryban.ash.api.client.input.KeyMappingRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.File;

public class ArmorVisibilityClient {
    private static final KeyMapping KEY = KeyMappingRegistry.registerKeyMapping(
            new ResourceLocation(ArmorVisibility.MOD_ID, "armor_visibility_toggle"),
            GLFW.GLFW_KEY_V,
            ArmorVisibility.MOD_ID
    );

    private static boolean keyWasDown = false;

    public static HideState state = HideState.VISIBLE;

    public static void init() {
        ClientTickEvents.registerStart(ArmorVisibilityClient::onClientStartTick);
        ModOptionsScreenRegistry.registerModOptionsScreen(ArmorVisibility.OPTIONS, ArmorVisibilityOptionsScreen::new);
    }

    private static void onClientStartTick(Minecraft client) {
        final LocalPlayer player = client.player;
        if (player == null) { return; }

        if (KEY.isDown() && !keyWasDown) {
            player.playSound(SoundEvents.TRIPWIRE_CLICK_OFF, 0.5f, 1.0f);
            switch (state){
                case VISIBLE -> {
                    state = HideState.HIDDEN_USER;
                    player.displayClientMessage(Component.translatable(
                            "message." + ArmorVisibility.MOD_ID + ".hide_my_armor"
                    ), true);
                }
                case HIDDEN_USER -> {
                    state = HideState.HIDDEN_ALL;
                    player.displayClientMessage(Component.translatable(
                            "message." + ArmorVisibility.MOD_ID + ".hide_all_armor"
                    ), true);
                }
                case HIDDEN_ALL -> {
                    state = HideState.VISIBLE;
                    player.displayClientMessage(Component.translatable(
                            "message." + ArmorVisibility.MOD_ID + ".show_armor"
                    ), true);
                }
            }
            keyWasDown = true;
        } else if (!KEY.isDown() && keyWasDown) {
            keyWasDown = false;
        }
    }

    public static void maybeCancelRender(LivingEntity livingEntity, CallbackInfo ci) {
        if (ArmorVisibility.OPTIONS.get().playersOnly && !(livingEntity instanceof Player)) {
            return;
        }

        switch (state){
            case HIDDEN_USER -> {
                if (livingEntity.equals(Minecraft.getInstance().player)) {
                    ci.cancel();
                }
            }
            case HIDDEN_ALL -> {
                ci.cancel();
            }
        }
    }

    public enum HideState {
        VISIBLE,
        HIDDEN_USER,
        HIDDEN_ALL,
    }
}
