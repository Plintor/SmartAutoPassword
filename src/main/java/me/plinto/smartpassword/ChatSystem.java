package me.plinto.smartpassword;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.chat.Component;

public final class ChatSystem {
    private static final String PREFIX =
            ChatFormatting.BLUE + ChatFormatting.BOLD.toString() + "["
                    + ChatFormatting.GOLD + ChatFormatting.BOLD + "SP"
                    + ChatFormatting.BLUE + ChatFormatting.BOLD + "]"
                    + ChatFormatting.WHITE + ChatFormatting.BOLD + " "; // [SP] (SmartPassword)

    private boolean internalCommand = false;

    public void chat(String message) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.gui != null && minecraft.gui.getChat() != null) {
            minecraft.gui.getChat().addMessage(Component.literal(PREFIX + message));
        }
    }

    public void showHelp(String help) {
        for (String line : help.split("\\n")) {
            if (!line.isEmpty()) {
                chat(line);
            }
        }
    }

    public void sendServerCommand(String command) {
        Minecraft minecraft = Minecraft.getInstance();
        ClientPacketListener connection = minecraft.getConnection();
        if (connection == null) {
            return;
        }

        internalCommand = true;
        try {
            connection.sendCommand(command);
        } finally {
            internalCommand = false;
        }
    }

    public boolean isInternalCommand() {
        return internalCommand;
    }
}
