package me.plinto.smartpassword;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;

public final class CommandSystem {
    private final SmartAutoPassword mod;
    private final ChatSystem chatSystem;

    public CommandSystem(SmartAutoPassword mod, ChatSystem chatSystem) {
        this.mod = mod;
        this.chatSystem = chatSystem;
    }

    public void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("sap")
                .executes(ctx -> {
                    mod.showHelp();
                    return 1;
                })
                .then(Commands.literal("ap").executes(ctx -> {
                    mod.toggleEnabled();
                    return 1;
                }))
                .then(Commands.literal("pass").executes(ctx -> {
                    mod.autoLogin();
                    return 1;
                }))
                .then(Commands.literal("reg")
                        .executes(ctx -> {
                            mod.registerRandom(null);
                            return 1;
                        })
                        .then(Commands.argument("length", StringArgumentType.word()).executes(ctx -> {
                            mod.registerRandom(StringArgumentType.getString(ctx, "length"));
                            return 1;
                        })))
                .then(Commands.literal("yes").executes(ctx -> {
                    mod.confirmSave();
                    return 1;
                }))
                .then(Commands.literal("no").executes(ctx -> {
                    mod.cancelSave();
                    return 1;
                }))
                .then(Commands.literal("lang")
                        .executes(ctx -> {
                            mod.showLanguage();
                            return 1;
                        })
                        .then(Commands.argument("language", StringArgumentType.word())
                                .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(Lang.codes(), builder))
                                .executes(ctx -> {
                                    mod.setLanguage(StringArgumentType.getString(ctx, "language"));
                                    return 1;
                                })))
                .then(Commands.literal("customlang")
                        .then(Commands.argument("name", StringArgumentType.word())
                                .executes(ctx -> {
                                    mod.createCustomLanguage(StringArgumentType.getString(ctx, "name"), null);
                                    return 1;
                                })
                                .then(Commands.argument("base", StringArgumentType.word())
                                        .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(Lang.codes(), builder))
                                        .executes(ctx -> {
                                            mod.createCustomLanguage(StringArgumentType.getString(ctx, "name"),
                                                    StringArgumentType.getString(ctx, "base"));
                                            return 1;
                                        })))));

        dispatcher.register(Commands.literal("ap").executes(ctx -> {
            mod.toggleEnabled();
            return 1;
        }));

        dispatcher.register(Commands.literal("spass").executes(ctx -> {
            mod.autoLogin();
            return 1;
        }));

        dispatcher.register(Commands.literal("sreg")
                .executes(ctx -> {
                    mod.registerRandom(null);
                    return 1;
                })
                .then(Commands.argument("length", StringArgumentType.word()).executes(ctx -> {
                    mod.registerRandom(StringArgumentType.getString(ctx, "length"));
                    return 1;
                })));

        registerPasswordPassthrough(dispatcher, "login");
        registerPasswordPassthrough(dispatcher, "l");
        registerPasswordPassthrough(dispatcher, "reg");
        registerPasswordPassthrough(dispatcher, "register");
    }

    private void registerPasswordPassthrough(CommandDispatcher<CommandSourceStack> dispatcher, String name) {
        dispatcher.register(Commands.literal(name)
                .then(Commands.argument("args", StringArgumentType.greedyString()).executes(ctx -> {
                    if (!chatSystem.isInternalCommand()) {
                        mod.rememberPassword(StringArgumentType.getString(ctx, "args"));
                    }
                    // Let the original command reach the server. ClientCommandHandler treats
                    // this built-in exception as "unknown command" and passes it through.
                    throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.dispatcherUnknownCommand().create();
                })));
    }
}
