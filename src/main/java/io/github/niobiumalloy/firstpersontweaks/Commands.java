package io.github.niobiumalloy.firstpersontweaks;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import io.github.niobiumalloy.firstpersontweaks.config.Config;
import io.github.niobiumalloy.firstpersontweaks.config.ConfigManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.network.chat.Component;

public class Commands {

    public static void register(CommandDispatcher<FabricClientCommandSource> dispatcher, CommandBuildContext registryAccess) {
        Config config = Config.INSTANCE;

        dispatcher.register(ClientCommands.literal("firstpersontweaks")
                .then(ClientCommands.literal("help")
                        .executes(context -> {
                            FabricClientCommandSource src = context.getSource();
                            src.sendFeedback(Component.literal("§6--- FirstPersonTweaks command help ---"));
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
                            return 1;
                        })
                )
                .then(ClientCommands.literal("setFov")
                        .then(ClientCommands.argument("fov", IntegerArgumentType.integer())
                                .executes(context -> {
                                    config.customFov = IntegerArgumentType.getInteger(context, "fov");
                                    ConfigManager.save();
                                    FabricClientCommandSource src = context.getSource();
                                    src.sendFeedback(Component.literal("§6CustomFov set to: " + config.customFov));
                                    return 1;
                                })
                        )
                )
                .then(ClientCommands.literal("getFov")
                        .executes(context -> {
                            FabricClientCommandSource src = context.getSource();
                            src.sendFeedback(Component.literal("§6CustomFov: " + config.customFov));
                            return 1;
                        })
                )
                .then(ClientCommands.literal("toggleCustomFov")
                        .executes(context -> {
                            config.customFovEnabled = !config.customFovEnabled;
                            ConfigManager.save();
                            FabricClientCommandSource src = context.getSource();
                            src.sendFeedback(Component.literal("§6CustomFovEnabled set to: " + config.customFovEnabled));
                            return 1;
                        })
                )
                .then(ClientCommands.literal("setSwingSpeed")
                        .then(ClientCommands.argument("speed", FloatArgumentType.floatArg(0.1f))
                                .executes(context -> {
                                    config.swingSpeedMultiplier = FloatArgumentType.getFloat(context, "speed");
                                    ConfigManager.save();
                                    FabricClientCommandSource src = context.getSource();
                                    src.sendFeedback(Component.literal("§6SwingSpeedMultiplier set to: " + config.swingSpeedMultiplier));
                                    return 1;
                                })
                        )
                )
                .then(ClientCommands.literal("getSwingSpeed")
                        .executes(context -> {
                            FabricClientCommandSource src = context.getSource();
                            src.sendFeedback(Component.literal("§6SwingSpeedMultiplier: " + config.swingSpeedMultiplier));
                            return 1;
                        })
                )
                .then(ClientCommands.literal("toggleCustomSwingSpeed")
                        .executes(context -> {
                            config.customSwingSpeedEnabled = !config.customSwingSpeedEnabled;
                            ConfigManager.save();
                            FabricClientCommandSource src = context.getSource();
                            src.sendFeedback(Component.literal("§6CustomSwingSpeedEnabled set to: " + config.customSwingSpeedEnabled));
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
                                                    FabricClientCommandSource src = context.getSource();
                                                    src.sendFeedback(Component.literal("§6HandOffset set to: " + config.handOffsetX + ", " + config.handOffsetY + ", " + config.handOffsetZ));
                                                    return 1;
                                                })
                                        )
                                )
                        )
                )
                .then(ClientCommands.literal("getHandOffset")
                        .executes(context -> {
                            FabricClientCommandSource src = context.getSource();
                            src.sendFeedback(Component.literal("§6HandOffset: " + config.handOffsetX + ", " + config.handOffsetY + ", " + config.handOffsetZ));
                            return 1;
                        })
                )
                .then(ClientCommands.literal("toggleCustomHandOffset")
                        .executes(context -> {
                            config.customHandOffsetEnabled = !config.customHandOffsetEnabled;
                            ConfigManager.save();
                            FabricClientCommandSource src = context.getSource();
                            src.sendFeedback(Component.literal("§6CustomHandOffsetEnabled set to: " + config.customHandOffsetEnabled));
                            return 1;
                        })
                )
                .then(ClientCommands.literal("getHideEmptyHand")
                        .executes(context -> {
                            FabricClientCommandSource src = context.getSource();
                            src.sendFeedback(Component.literal("§6HideEmptyHandEnabled: " + config.hideEmptyHandEnabled));
                            return 1;
                        })
                )
                .then(ClientCommands.literal("toggleHideEmptyHand")
                        .executes(context -> {
                            config.hideEmptyHandEnabled = !config.hideEmptyHandEnabled;
                            ConfigManager.save();
                            FabricClientCommandSource src = context.getSource();
                            src.sendFeedback(Component.literal("§6HideEmptyHandEnabled set to: " + config.hideEmptyHandEnabled));
                            return 1;
                        })
                )
        );
    }
}