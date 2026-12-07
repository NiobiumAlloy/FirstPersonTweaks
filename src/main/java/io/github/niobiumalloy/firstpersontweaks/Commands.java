package io.github.niobiumalloy.firstpersontweaks;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import io.github.niobiumalloy.firstpersontweaks.config.Config;
import io.github.niobiumalloy.firstpersontweaks.config.ConfigManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public class Commands {

    public static void register(CommandDispatcher<FabricClientCommandSource> dispatcher, CommandBuildContext registryAccess) {
        Config config = Config.INSTANCE;

        // Short alias: /fpt opens the config screen
        dispatcher.register(ClientCommands.literal("fpt")
                .executes(context -> {
                    ClientTickHandler.scheduleOpenConfig();
                    return 1;
                })
        );

        dispatcher.register(ClientCommands.literal("firstpersontweaks")
                .executes(context -> {
                    ClientTickHandler.scheduleOpenConfig();
                    return 1;
                })
                .then(ClientCommands.literal("gui")
                        .executes(context -> {
                            ClientTickHandler.scheduleOpenConfig();
                            return 1;
                        })
                )
                .then(ClientCommands.literal("config")
                        .executes(context -> {
                            ClientTickHandler.scheduleOpenConfig();
                            return 1;
                        })
                )
                .then(ClientCommands.literal("help")
                        .executes(context -> {
                            FabricClientCommandSource src = context.getSource();
                            src.sendFeedback(Component.literal("§6--- FirstPersonTweaks command help ---"));
                            src.sendFeedback(Component.literal("§e/firstpersontweaks §7(or §e/fpt§7) - Open Config GUI"));
                            src.sendFeedback(Component.literal("§e/firstpersontweaks setFov <int>"));
                            src.sendFeedback(Component.literal("§e/firstpersontweaks getFov"));
                            src.sendFeedback(Component.literal("§e/firstpersontweaks toggleCustomFov"));
                            src.sendFeedback(Component.literal("§e/firstpersontweaks setSwingSpeed <float>"));
                            src.sendFeedback(Component.literal("§e/firstpersontweaks getSwingSpeed"));
                            src.sendFeedback(Component.literal("§e/firstpersontweaks toggleCustomSwingSpeed"));
                            src.sendFeedback(Component.literal("§e/firstpersontweaks setHandOffset <x> <y> <z>"));
                            src.sendFeedback(Component.literal("§e/firstpersontweaks getHandOffset"));
                            src.sendFeedback(Component.literal("§e/firstpersontweaks toggleCustomHandOffset"));
                            src.sendFeedback(Component.literal("§e/firstpersontweaks getHideEmptyHand"));
                            src.sendFeedback(Component.literal("§e/firstpersontweaks toggleHideEmptyHand"));
                            src.sendFeedback(Component.literal("§e/firstpersontweaks toggleFastUse"));
                            src.sendFeedback(Component.literal("§e/firstpersontweaks setFastUseDelay <0-4>"));
                            src.sendFeedback(Component.literal("§e/firstpersontweaks getFastUse"));
                            src.sendFeedback(Component.literal("§e/firstpersontweaks fastUseBlacklist <list|add|addHand|remove|clear>"));
                            return 1;
                        })
                )
                .then(ClientCommands.literal("setFov")
                        .then(ClientCommands.argument("fov", IntegerArgumentType.integer())
                                .executes(context -> {
                                    config.customFov = IntegerArgumentType.getInteger(context, "fov");
                                    ConfigManager.save();
                                    context.getSource().sendFeedback(Component.literal("§6CustomFov set to: " + config.customFov));
                                    return 1;
                                })
                        )
                )
                .then(ClientCommands.literal("getFov")
                        .executes(context -> {
                            context.getSource().sendFeedback(Component.literal("§6CustomFov: " + config.customFov));
                            return 1;
                        })
                )
                .then(ClientCommands.literal("toggleCustomFov")
                        .executes(context -> {
                            config.customFovEnabled = !config.customFovEnabled;
                            ConfigManager.save();
                            context.getSource().sendFeedback(Component.literal("§6CustomFovEnabled set to: " + config.customFovEnabled));
                            return 1;
                        })
                )
                .then(ClientCommands.literal("setSwingSpeed")
                        .then(ClientCommands.argument("speed", FloatArgumentType.floatArg(0.1f))
                                .executes(context -> {
                                    config.swingSpeedMultiplier = FloatArgumentType.getFloat(context, "speed");
                                    ConfigManager.save();
                                    context.getSource().sendFeedback(Component.literal("§6SwingSpeedMultiplier set to: " + config.swingSpeedMultiplier));
                                    return 1;
                                })
                        )
                )
                .then(ClientCommands.literal("getSwingSpeed")
                        .executes(context -> {
                            context.getSource().sendFeedback(Component.literal("§6SwingSpeedMultiplier: " + config.swingSpeedMultiplier));
                            return 1;
                        })
                )
                .then(ClientCommands.literal("toggleCustomSwingSpeed")
                        .executes(context -> {
                            config.customSwingSpeedEnabled = !config.customSwingSpeedEnabled;
                            ConfigManager.save();
                            context.getSource().sendFeedback(Component.literal("§6CustomSwingSpeedEnabled set to: " + config.customSwingSpeedEnabled));
                            return 1;
                        })
                )
                .then(ClientCommands.literal("setHandOffset")
                        .then(ClientCommands.argument("x", FloatArgumentType.floatArg())
                                .then(ClientCommands.argument("y", FloatArgumentType.floatArg())
                                        .then(ClientCommands.argument("z", FloatArgumentType.floatArg())
                                                .executes(context -> {
                                                    config.handOffsetX = FloatArgumentType.getFloat(context, "x");
                                                    config.handOffsetY = FloatArgumentType.getFloat(context, "y");
                                                    config.handOffsetZ = FloatArgumentType.getFloat(context, "z");
                                                    ConfigManager.save();
                                                    context.getSource().sendFeedback(Component.literal("§6HandOffset set to: " + config.handOffsetX + ", " + config.handOffsetY + ", " + config.handOffsetZ));
                                                    return 1;
                                                })
                                        )
                                )
                        )
                )
                .then(ClientCommands.literal("getHandOffset")
                        .executes(context -> {
                            context.getSource().sendFeedback(Component.literal("§6HandOffset: " + config.handOffsetX + ", " + config.handOffsetY + ", " + config.handOffsetZ));
                            return 1;
                        })
                )
                .then(ClientCommands.literal("toggleCustomHandOffset")
                        .executes(context -> {
                            config.customHandOffsetEnabled = !config.customHandOffsetEnabled;
                            ConfigManager.save();
                            context.getSource().sendFeedback(Component.literal("§6CustomHandOffsetEnabled set to: " + config.customHandOffsetEnabled));
                            return 1;
                        })
                )
                .then(ClientCommands.literal("getHideEmptyHand")
                        .executes(context -> {
                            context.getSource().sendFeedback(Component.literal("§6HideEmptyHandEnabled: " + config.hideEmptyHandEnabled));
                            return 1;
                        })
                )
                .then(ClientCommands.literal("toggleHideEmptyHand")
                        .executes(context -> {
                            config.hideEmptyHandEnabled = !config.hideEmptyHandEnabled;
                            ConfigManager.save();
                            context.getSource().sendFeedback(Component.literal("§6HideEmptyHandEnabled set to: " + config.hideEmptyHandEnabled));
                            return 1;
                        })
                )
                .then(ClientCommands.literal("toggleFastUse")
                        .executes(context -> {
                            config.fastUseEnabled = !config.fastUseEnabled;
                            ConfigManager.save();
                            context.getSource().sendFeedback(Component.literal("§6FastUseEnabled set to: " + config.fastUseEnabled));
                            return 1;
                        })
                )
                .then(ClientCommands.literal("setFastUseDelay")
                        .then(ClientCommands.argument("delay", IntegerArgumentType.integer(0, 4))
                                .executes(context -> {
                                    config.fastUseDelay = IntegerArgumentType.getInteger(context, "delay");
                                    ConfigManager.save();
                                    context.getSource().sendFeedback(Component.literal("§6FastUseDelay set to: " + config.fastUseDelay));
                                    return 1;
                                })
                        )
                )
                .then(ClientCommands.literal("getFastUse")
                        .executes(context -> {
                            context.getSource().sendFeedback(Component.literal("§6FastUseEnabled: " + config.fastUseEnabled + " (Delay: " + config.fastUseDelay + ")"));
                            return 1;
                        })
                )
                .then(ClientCommands.literal("fastUseBlacklist")
                        .then(ClientCommands.literal("list")
                                .executes(context -> {
                                    context.getSource().sendFeedback(Component.literal("§6FastUse Blacklist: " + config.fastUseBlacklist));
                                    return 1;
                                })
                        )
                        .then(ClientCommands.literal("add")
                                .then(ClientCommands.argument("item", StringArgumentType.greedyString())
                                        .executes(context -> {
                                            String item = StringArgumentType.getString(context, "item");
                                            if (config.fastUseBlacklist.stream().noneMatch(s -> s.equalsIgnoreCase(item))) {
                                                config.fastUseBlacklist.add(item);
                                                ConfigManager.save();
                                            }
                                            context.getSource().sendFeedback(Component.literal("§6Added to FastUse blacklist: " + item));
                                            return 1;
                                        })
                                )
                        )
                        .then(ClientCommands.literal("addHand")
                                .executes(context -> {
                                    FabricClientCommandSource src = context.getSource();
                                    ItemStack held = src.getPlayer().getMainHandItem();
                                    if (held.isEmpty()) {
                                        src.sendFeedback(Component.literal("§cYou are not holding an item!"));
                                        return 0;
                                    }
                                    String itemId = BuiltInRegistries.ITEM.getKey(held.getItem()).toString();
                                    if (config.fastUseBlacklist.stream().noneMatch(s -> s.equalsIgnoreCase(itemId))) {
                                        config.fastUseBlacklist.add(itemId);
                                        ConfigManager.save();
                                    }
                                    src.sendFeedback(Component.literal("§6Added held item to FastUse blacklist: " + itemId));
                                    return 1;
                                })
                        )
                        .then(ClientCommands.literal("remove")
                                .then(ClientCommands.argument("item", StringArgumentType.greedyString())
                                        .executes(context -> {
                                            String item = StringArgumentType.getString(context, "item");
                                            if (config.fastUseBlacklist.removeIf(s -> s.equalsIgnoreCase(item))) {
                                                ConfigManager.save();
                                                context.getSource().sendFeedback(Component.literal("§6Removed from FastUse blacklist: " + item));
                                            } else {
                                                context.getSource().sendFeedback(Component.literal("§cItem not found in blacklist: " + item));
                                            }
                                            return 1;
                                        })
                                )
                        )
                        .then(ClientCommands.literal("clear")
                                .executes(context -> {
                                    config.fastUseBlacklist.clear();
                                    ConfigManager.save();
                                    context.getSource().sendFeedback(Component.literal("§6Cleared FastUse blacklist."));
                                    return 1;
                                })
                        )
                )
        );
    }
}