package me.plinto.smartpassword;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;

public final class FileSystem {
    private static final String PASSWORD_FILE = "AutoPassword.on.top";
    public static final String STORAGE_FOLDER = "SmartAutoPassword";

    private final Path storageDir;

    public FileSystem(Path storageDir) {
        this.storageDir = storageDir;
    }

    public Path storageDir() {
        return storageDir;
    }

    public Path langDir() {
        return storageDir.resolve("lang");
    }

    public void ensureDirectories() {
        try {
            Files.createDirectories(storageDir);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public boolean isSaved(String nick, String server) {
        return getSavedPassword(nick, server) != null;
    }

    public String getSavedPassword(String nick, String server) {
        Path file = storageDir.resolve(PASSWORD_FILE);
        if (!Files.exists(file)) {
            return null;
        }

        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(":", 3);
                if (parts.length == 3 && parts[0].equals(nick) && parts[1].equals(server)) {
                    return parts[2];
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    public void savePassword(String nick, String server, String encryptedPassword) {
        try {
            Files.createDirectories(storageDir);
            Path file = storageDir.resolve(PASSWORD_FILE);
            try (BufferedWriter writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
                writer.write(nick + ":" + server + ":" + encryptedPassword);
                writer.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void migrateLegacyFiles() {
        Path[] legacyDirs = {
                Paths.get("C:", "PlintoUtilsCfg", "AutoPassword"),
                Paths.get("/", "PlintoUtilsCfg", "AutoPassword")
        };

        for (Path legacyDir : legacyDirs) {
            copyIfMissing(legacyDir.resolve(PASSWORD_FILE), storageDir.resolve(PASSWORD_FILE));
            copyIfMissing(legacyDir.resolve(ConfigSystem.CONFIG_FILE), storageDir.resolve(ConfigSystem.CONFIG_FILE));
        }
    }

    private void copyIfMissing(Path source, Path target) {
        try {
            if (Files.isRegularFile(source) && !Files.exists(target)) {
                Files.copy(source, target);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
