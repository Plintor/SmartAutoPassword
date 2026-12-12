package me.plinto.smartpassword;

import java.io.IOException;
import java.nio.file.Path;

public final class LangSystem {
    private final ConfigSystem configSystem;
    private final ChatSystem chatSystem;
    private final FileSystem fileSystem;

    public LangSystem(ConfigSystem configSystem, ChatSystem chatSystem, FileSystem fileSystem) {
        this.configSystem = configSystem;
        this.chatSystem = chatSystem;
        this.fileSystem = fileSystem;
    }

    public Lang current() {
        return configSystem.lang();
    }

    public void showHelp() {
        chatSystem.showHelp(current().get(Lang.Key.HELP));
    }

    public void show() {
        chatSystem.chat(String.format(current().get(Lang.Key.LANG_CURRENT), current().displayName()));
        chatSystem.chat(String.format(current().get(Lang.Key.LANG_LIST), String.join(", ", Lang.codes())));
    }

    public void set(String value) {
        Lang selected = Lang.byCode(value);
        if (selected == null) {
            chatSystem.chat(String.format(current().get(Lang.Key.LANG_UNKNOWN), value));
            return;
        }

        configSystem.setLang(selected);
        chatSystem.chat(String.format(selected.get(Lang.Key.LANG_SET), selected.displayName()));
    }

    public void createCustom(String rawName, String baseValue) {
        String code = Lang.sanitizeCode(rawName);
        if (code == null) {
            chatSystem.chat(String.format(current().get(Lang.Key.CUSTOMLANG_BAD_NAME), rawName));
            return;
        }
        if (Lang.byCode(code) != null) {
            chatSystem.chat(String.format(current().get(Lang.Key.CUSTOMLANG_EXISTS), code));
            return;
        }

        Lang base = current();
        if (baseValue != null && !baseValue.isBlank()) {
            base = Lang.byCode(baseValue);
            if (base == null) {
                chatSystem.chat(String.format(current().get(Lang.Key.CUSTOMLANG_BAD_BASE), baseValue));
                return;
            }
        }

        try {
            Path file = Lang.createCustomFile(fileSystem.langDir(), code, base);
            chatSystem.chat(String.format(current().get(Lang.Key.CUSTOMLANG_CREATED), file.toString()));
            chatSystem.chat(String.format(current().get(Lang.Key.CUSTOMLANG_HINT), code));
        } catch (IOException e) {
            e.printStackTrace();
            chatSystem.chat(String.format(current().get(Lang.Key.CUSTOMLANG_ERROR), e.getMessage()));
        }
    }
}
