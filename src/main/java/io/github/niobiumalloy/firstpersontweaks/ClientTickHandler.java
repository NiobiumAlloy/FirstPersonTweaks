package io.github.niobiumalloy.firstpersontweaks;

import io.github.niobiumalloy.firstpersontweaks.config.Config;
import io.github.niobiumalloy.firstpersontweaks.gui.FirstPersonTweaksConfigScreen;
import io.github.niobiumalloy.firstpersontweaks.mixin.MinecraftAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;

import java.util.Locale;

public class ClientTickHandler {
    private static boolean openConfigNextTick = false;

    public static void scheduleOpenConfig() {
        openConfigNextTick = true;
    }

    public static void onTick(Minecraft client) {
        if (openConfigNextTick) {
            openConfigNextTick = false;
            client.gui.setScreen(new FirstPersonTweaksConfigScreen(null));
            return;
        }

        if (client.player == null) return;

        Config config = Config.INSTANCE;
        if (config.fastUseEnabled && client.options.keyUse.isDown() && !isHoldingBlacklistedItem(client.player)) {
            MinecraftAccessor accessor = (MinecraftAccessor) client;
            int targetDelay = Math.max(0, config.fastUseDelay);
            if (accessor.getRightClickDelay() > targetDelay) {
                accessor.setRightClickDelay(targetDelay);
            }
        }
    }

    private static boolean isHoldingBlacklistedItem(LocalPlayer player) {
        return isStackBlacklisted(player.getMainHandItem()) || isStackBlacklisted(player.getOffhandItem());
    }

    private static boolean isStackBlacklisted(ItemStack stack) {
        if (stack.isEmpty() || Config.INSTANCE.fastUseBlacklist.isEmpty()) {
            return false;
        }

        String itemId = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString().toLowerCase(Locale.ROOT);
        String shortId = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath().toLowerCase(Locale.ROOT);
        String displayName = stack.getHoverName().getString().toLowerCase(Locale.ROOT);

        for (String entry : Config.INSTANCE.fastUseBlacklist) {
            String target = entry.trim().toLowerCase(Locale.ROOT);
            if (target.isEmpty()) continue;

            if (itemId.equals(target) || shortId.equals(target) || displayName.contains(target)) {
                return true;
            }
        }
        return false;
    }
}