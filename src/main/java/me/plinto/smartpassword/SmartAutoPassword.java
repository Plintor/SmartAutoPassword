package me.plinto.smartpassword;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.loader.api.FabricLoader;

public class SmartAutoPassword implements ClientModInitializer {
    private final FileSystem fileSystem;
    private final ConfigSystem configSystem;
    private final ChatSystem chatSystem;
    private final LangSystem langSystem;
    private final PasswordLogic passwordLogic;
    private final CommandSystem commandSystem;

    public SmartAutoPassword() {
        fileSystem = new FileSystem(FabricLoader.getInstance().getConfigDir().resolve(FileSystem.STORAGE_FOLDER));
        configSystem = new ConfigSystem(fileSystem.storageDir());
        chatSystem = new ChatSystem();
        langSystem = new LangSystem(configSystem, chatSystem, fileSystem);
        passwordLogic = new PasswordLogic(fileSystem, chatSystem, langSystem);
        commandSystem = new CommandSystem(this, chatSystem);
    }

    @Override
    public void onInitializeClient() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> commandSystem.register(dispatcher));
        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            if (configSystem.isEnabled()) {
                passwordLogic.autoLoginFromChat(message.getString());
            }
        });

        fileSystem.ensureDirectories();
        Lang.reload(fileSystem.langDir());
        fileSystem.migrateLegacyFiles();
        configSystem.create();
        configSystem.load();
    }

    void toggleEnabled() {
        boolean enabled = configSystem.toggleEnabled();
        chatSystem.chat(langSystem.current().get(enabled ? Lang.Key.TOGGLE_ON : Lang.Key.TOGGLE_OFF));
    }

    void showHelp() {
        langSystem.showHelp();
    }

    void rememberPassword(String args) {
        passwordLogic.remember(args);
    }

    void autoLogin() {
        passwordLogic.autoLogin();
    }

    void registerRandom(String lengthArg) {
        passwordLogic.registerRandom(lengthArg);
    }

    void confirmSave() {
        passwordLogic.confirmSave();
    }

    void cancelSave() {
        passwordLogic.cancelSave();
    }

    void showLanguage() {
        langSystem.show();
    }

    void setLanguage(String value) {
        langSystem.set(value);
    }

    void createCustomLanguage(String rawName, String baseValue) {
        langSystem.createCustom(rawName, baseValue);
    }
}
