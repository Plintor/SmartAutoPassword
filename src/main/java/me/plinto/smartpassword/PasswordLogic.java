package me.plinto.smartpassword;

import net.minecraft.client.Minecraft;

import java.security.SecureRandom;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

public final class PasswordLogic {
    private static final long ChatCooldownMS = 10_000L; // 10 sec

    private final FileSystem fileSystem;
    private final ChatSystem chatSystem;
    private final LangSystem langSystem;
    private String pendingPassword = "";
    private long lastChatAutoLogin = 0L;

    public PasswordLogic(FileSystem fileSystem, ChatSystem chatSystem, LangSystem langSystem) {
        this.fileSystem = fileSystem;
        this.chatSystem = chatSystem;
        this.langSystem = langSystem;
    }

    private Lang lang() {
        return langSystem.current();
    }

    public void remember(String args) {
        String trimmed = args == null ? "" : args.trim();
        if (trimmed.isEmpty() || !checkIsOnServer()) {
            return;
        }

        String password = trimmed.split("\\s+")[0];
        String nick = mc().player.getGameProfile().getName();
        String server = getServerKey();

        if (!fileSystem.isSaved(nick, server)) {
            pendingPassword = password;
            chatSystem.chat(lang().get(Lang.Key.ASK_SAVE));
        } else {
            chatSystem.chat(lang().get(Lang.Key.ALREADY_SAVED_SERVER));
        }
    }

    public void autoLogin() {
        if (!checkIsOnServer()) {
            return;
        }

        String nick = mc().player.getGameProfile().getName();
        String encrypted = fileSystem.getSavedPassword(nick, getServerKey());
        if (encrypted == null) {
            chatSystem.chat(lang().get(Lang.Key.NOT_FOUND_SERVER));
            return;
        }

        String password = EncryptSystem.decrypt(encrypted);
        if (password.isEmpty()) {
            chatSystem.chat(lang().get(Lang.Key.NOT_FOUND_SERVER));
            return;
        }

        chatSystem.sendServerCommand("login " + password);
    }

    public void autoLoginFromChat(String message) {
        if (message == null || message.isEmpty() || !isOnServer()) {
            return;
        }

        String lower = message.toLowerCase(Locale.ROOT);
        boolean loginPrompt = lower.contains("/login")
                || lower.contains("/register")
                || lower.contains("/reg")
                || lower.contains("/l ");
        if (!loginPrompt) {
            return;
        }

        long now = System.currentTimeMillis();
        if (now - lastChatAutoLogin < ChatCooldownMS) {
            return;
        }

        String nick = mc().player.getGameProfile().getName();
        String encrypted = fileSystem.getSavedPassword(nick, getServerKey());
        if (encrypted == null) {
            return;
        }

        String password = EncryptSystem.decrypt(encrypted);
        if (password.isEmpty()) {
            return;
        }

        lastChatAutoLogin = now;
        CompletableFuture.delayedExecutor(200, TimeUnit.MILLISECONDS).execute(() ->
                Minecraft.getInstance().execute(() -> {
                    if (isOnServer()) {
                        chatSystem.sendServerCommand("login " + password);
                    }
                }));
    }

    public void registerRandom(String lengthArg) {
        if (!checkIsOnServer()) {
            return;
        }

        String nick = mc().player.getGameProfile().getName();
        String server = getServerKey();
        if (fileSystem.isSaved(nick, server)) {
            chatSystem.chat(lang().get(Lang.Key.ALREADY_SAVED));
            return;
        }

        int length = 14;
        if (lengthArg != null && !lengthArg.isEmpty()) {
            try {
                length = Integer.parseInt(lengthArg);
            } catch (NumberFormatException e) {
                chatSystem.chat(String.format(lang().get(Lang.Key.INVALID_LENGTH), lengthArg));
                return;
            }
            if (length < 1 || length > 128) {
                chatSystem.chat(String.format(lang().get(Lang.Key.INVALID_LENGTH), lengthArg));
                return;
            }
        }

        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz1234567890";
        StringBuilder passwordBuilder = new StringBuilder(nick);
        SecureRandom random = new SecureRandom();
        for (int i = 0; i < length; i++) {
            passwordBuilder.append(chars.charAt(random.nextInt(chars.length())));
        }

        String password = passwordBuilder.toString();
        pendingPassword = password;
        chatSystem.chat(password);
        chatSystem.sendServerCommand("register " + password + " " + password);
        fileSystem.savePassword(nick, server, EncryptSystem.encrypt(password));
        pendingPassword = "";
        chatSystem.chat(lang().get(Lang.Key.SAVED));
    }

    public void confirmSave() {
        if (!checkIsOnServer()) {
            return;
        }

        if (pendingPassword.isEmpty()) {
            chatSystem.chat(lang().get(Lang.Key.NEED_LOGIN));
            return;
        }

        String nick = mc().player.getGameProfile().getName();
        String server = getServerKey();
        if (fileSystem.isSaved(nick, server)) {
            pendingPassword = "";
            chatSystem.chat(lang().get(Lang.Key.ALREADY_SAVED));
            return;
        }

        fileSystem.savePassword(nick, server, EncryptSystem.encrypt(pendingPassword));
        pendingPassword = "";
        chatSystem.chat(lang().get(Lang.Key.SAVED));
    }

    public void cancelSave() {
        pendingPassword = "";
        chatSystem.chat(lang().get(Lang.Key.NOT_SAVED));
    }

    private boolean isOnServer() {
        return mc().getCurrentServer() != null && mc().player != null;
    }

    private boolean checkIsOnServer() {
        if (mc().getCurrentServer() == null) {
            chatSystem.chat(lang().get(Lang.Key.NO_SERVER));
            return false;
        }
        return true;
    }

    private String getServerKey() {
        if (mc().getCurrentServer() == null) {
            return "";
        }
        return checkserver(mc().getCurrentServer().ip.replace(":", "_"));
    }

    public static String checkserver(String server) {
        String s = server.toLowerCase();
        if (s.contains("2b2t.org.ru")
                || s.contains("mc.2b2t.org.ru")
                || s.contains("2b2t.org.ua")
                || s.contains("novosib.2b2t.org.ru")
                || s.contains("staging.2b2t.org.ru")) {
            return "2bru"; // Removed the non-working 2bru domains
        }// F 6g6s :( 
        return server;
    }

    private static Minecraft mc() {
        return Minecraft.getInstance();
    }
}
