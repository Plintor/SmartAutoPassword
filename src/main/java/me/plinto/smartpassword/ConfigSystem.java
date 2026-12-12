package me.plinto.smartpassword;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class ConfigSystem {
    public static final String CONFIG_FILE = "config.ap";

    private final Path storageDir;
    private boolean enabled = false;
    private Lang lang = Lang.defaultLang();

    public ConfigSystem(Path storageDir) {
        this.storageDir = storageDir;
    }

    public void create() {
        Path config = storageDir.resolve(CONFIG_FILE);
        if (Files.exists(config)) {
            return;
        }

        Properties properties = new Properties();
        properties.setProperty("enabled", "false");
        properties.setProperty("lang", Lang.defaultLang().code());
        storeProperties(properties);
    }

    public void load() {
        Properties properties = loadProperties();
        enabled = Boolean.parseBoolean(properties.getProperty("enabled", "false"));

        Lang loaded = Lang.byCode(properties.getProperty("lang", ""));
        lang = loaded != null ? loaded : Lang.defaultLang();
    }

    public boolean toggleEnabled() {
        enabled = !enabled;
        setProperty("enabled", String.valueOf(enabled));
        return enabled;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public Lang lang() {
        return lang;
    }

    public void setLang(Lang lang) {
        this.lang = lang;
        setProperty("lang", lang.code());
    }

    private void setProperty(String key, String value) {
        Properties properties = loadProperties();
        properties.setProperty(key, value);
        storeProperties(properties);
    }

    private Properties loadProperties() {
        Properties properties = new Properties();
        Path config = storageDir.resolve(CONFIG_FILE);
        if (!Files.exists(config)) {
            return properties;
        }

        try (Reader reader = Files.newBufferedReader(config, StandardCharsets.UTF_8)) {
            properties.load(reader);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return properties;
    }

    private void storeProperties(Properties properties) {
        try {
            Files.createDirectories(storageDir);
            try (Writer writer = Files.newBufferedWriter(storageDir.resolve(CONFIG_FILE), StandardCharsets.UTF_8)) {
                properties.store(writer, null);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
