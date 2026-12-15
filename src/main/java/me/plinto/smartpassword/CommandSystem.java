package me.plinto.smartpassword;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.commands.SharedSuggestionProvider;

public final class CommandSystem {
    private final SmartAutoPassword mod;
    private final ChatSystem chatSystem;

    public CommandSystem(SmartAutoPassword mod, ChatSystem chatSystem) {
        this.mod = mod;
        this.chatSystem = chatSystem;
    }

    public void register(CommandDispatcher<FabricClientCommandSource> dispatcher) {
        dispatcher.register(ClientCommandManager.literal("sap")
                .executes(ctx -> {
                    mod.showHelp();
                    return 1;
                })
                .then(ClientCommandManager.literal("ap").executes(ctx -> {
                    mod.toggleEnabled();
                    return 1;
                }))
                .then(ClientCommandManager.literal("pass").executes(ctx -> {
                    mod.autoLogin();
                    return 1;
                }))
                .then(ClientCommandManager.literal("reg")
                        .executes(ctx -> {
                            mod.registerRandom(null);
                            return 1;
                        })
                        .then(ClientCommandManager.argument("length", StringArgumentType.word()).executes(ctx -> {
                            mod.registerRandom(StringArgumentType.getString(ctx, "length"));
                            return 1;
                        })))
                .then(ClientCommandManager.literal("yes").executes(ctx -> {
                    mod.confirmSave();
                    return 1;
                }))
                .then(ClientCommandManager.literal("no").executes(ctx -> {
                    mod.cancelSave();
                    return 1;
                }))
                .then(ClientCommandManager.literal("lang")
                        .executes(ctx -> {
                            mod.showLanguage();
                            return 1;
                        })
                        .then(ClientCommandManager.argument("language", StringArgumentType.word())
                                .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(Lang.codes(), builder))
                                .executes(ctx -> {
                                    mod.setLanguage(StringArgumentType.getString(ctx, "language"));
                                    return 1;
                                })))
                .then(ClientCommandManager.literal("customlang")
                        .then(ClientCommandManager.argument("name", StringArgumentType.word())
                                .executes(ctx -> {
                                    mod.createCustomLanguage(StringArgumentType.getString(ctx, "name"), null);
                                    return 1;
                                })
                                .then(ClientCommandManager.argument("base", StringArgumentType.word())
                                        .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(Lang.codes(), builder))
                                        .executes(ctx -> {
                                            mod.createCustomLanguage(StringArgumentType.getString(ctx, "name"),
                                                    StringArgumentType.getString(ctx, "base"));
                                            return 1;
                                        })))));

        dispatcher.register(ClientCommandManager.literal("ap").executes(ctx -> {
            mod.toggleEnabled();
            return 1;
        }));

        dispatcher.register(ClientCommandManager.literal("spass").executes(ctx -> {
            mod.autoLogin();
            return 1;
        }));

        dispatcher.register(ClientCommandManager.literal("sreg")
                .executes(ctx -> {
                    mod.registerRandom(null);
                    return 1;
                })
                .then(ClientCommandManager.argument("length", StringArgumentType.word()).executes(ctx -> {
                    mod.registerRandom(StringArgumentType.getString(ctx, "length"));
                    return 1;
                })));

        registerPasswordPassthrough(dispatcher, "login");
        registerPasswordPassthrough(dispatcher, "l");
        registerPasswordPassthrough(dispatcher, "reg");
        registerPasswordPassthrough(dispatcher, "register");
    }

    private void registerPasswordPassthrough(CommandDispatcher<FabricClientCommandSource> dispatcher, String name) {
        dispatcher.register(ClientCommandManager.literal(name)
                .then(ClientCommandManager.argument("args", StringArgumentType.greedyString()).executes(ctx -> {
                    if (!chatSystem.isInternalCommand()) {
                        mod.rememberPassword(StringArgumentType.getString(ctx, "args"));
                    }
                    // Re-throw as "unknown command" so the client forwards it to the server.
                    throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.dispatcherUnknownCommand().create();
                })));
    }
}
