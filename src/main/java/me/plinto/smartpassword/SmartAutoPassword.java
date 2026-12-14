package me.plinto.smartpassword;

import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.client.event.SystemMessageReceivedEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLPaths;

@Mod("smartpassword")
public class SmartAutoPassword {
    private final FileSystem fileSystem;
    private final ConfigSystem configSystem;
    private final ChatSystem chatSystem;
    private final LangSystem langSystem;
    private final PasswordLogic passwordLogic;
    private final CommandSystem commandSystem;

    public SmartAutoPassword(FMLJavaModLoadingContext context) {
        fileSystem = new FileSystem(FMLPaths.CONFIGDIR.get().resolve(FileSystem.STORAGE_FOLDER));
        configSystem = new ConfigSystem(fileSystem.storageDir());
        chatSystem = new ChatSystem();
        langSystem = new LangSystem(configSystem, chatSystem, fileSystem);
        passwordLogic = new PasswordLogic(fileSystem, chatSystem, langSystem);
        commandSystem = new CommandSystem(this, chatSystem);
        context.getModEventBus().addListener(this::setup);
    }

    private void setup(FMLClientSetupEvent event) {
        MinecraftForge.EVENT_BUS.register(this);

        fileSystem.ensureDirectories();
        Lang.reload(fileSystem.langDir());
        fileSystem.migrateLegacyFiles();
        configSystem.create();
        configSystem.load();
    }

    @SubscribeEvent
    public void onRegisterClientCommands(RegisterClientCommandsEvent event) {
        commandSystem.register(event.getDispatcher());
    }

    @SubscribeEvent
    public void onSystemMessageReceived(SystemMessageReceivedEvent event) {
        if (configSystem.isEnabled()) {
            passwordLogic.autoLoginFromChat(event.getMessage().getString());
        }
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
