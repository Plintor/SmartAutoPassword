package me.plinto.smartpassword;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Stream;

public final class Lang {
    private static final String ASSET_PATH = "/assets/smartpassword/lang/";
    private static final String CUSTOM_FILE_SUFFIX = "_lang.txt";
    private static final String[] BUILTIN_CODES = {"en", "fr", "de", "ru", "uk", "pl", "es"};

    private static final Map<String, Lang> REGISTRY = new LinkedHashMap<>();
    private static boolean loaded = false;
    private static Path customDir = null;

    private final String code;
    private final String displayName;
    private final Map<Key, String> messages;
    private final List<String> aliases;

    private Lang(String code, String displayName, Map<Key, String> messages, List<String> aliases) {
        this.code = code;
        this.displayName = displayName;
        this.messages = messages;
        this.aliases = aliases;
    }

    public String code() {
        return code;
    }

    public String displayName() {
        return displayName;
    }

    private boolean matches(String normalized) {
        return code.equals(normalized)
                || aliases.contains(normalized)
                || displayName.toLowerCase(Locale.ROOT).equals(normalized);
    }

    public String get(Key key) {
        String value = messages.get(key);
        return value != null ? value : key.name();
    }

    public static synchronized void reload(Path customDirectory) {
        if (customDirectory != null) {
            customDir = customDirectory;
        }
        REGISTRY.clear();
        loadBuiltins();
        loadCustom();
        loaded = true;
    }

    public static synchronized Path createCustomFile(Path directory, String code, Lang base) throws IOException {
        Files.createDirectories(directory);
        Path file = directory.resolve(code + CUSTOM_FILE_SUFFIX);
        if (Files.exists(file)) {
            throw new FileAlreadyExistsException(file.toString());
        }

        try (BufferedWriter writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            writer.write("# SmartAutoPassword custom language");
            writer.newLine();
            writer.write("# Edit the messages below, then switch with /sap lang " + code);
            writer.newLine();
            writer.write("# Lines starting with # are comments. Use \\n for a line break.");
            writer.newLine();
            writer.write("# Aliases can be separated by commas, for example: code=example,пример,екз");
            writer.newLine();
            writer.newLine();
            writer.write("code=" + code);
            writer.newLine();
            writer.write("name=" + code);
            writer.newLine();
            writer.write("base=" + base.code());
            writer.newLine();
            writer.newLine();
            for (Key key : Key.values()) {
                writer.write(key.name() + "=" + escape(base.get(key)));
                writer.newLine();
            }
        }

        reload(directory);
        return file;
    }

    public static synchronized void ensureLoaded() {
        if (!loaded) {
            reload(null);
        }
    }

    private static void loadBuiltins() {
        Map<String, String> english = loadAsset("en");
        for (String code : BUILTIN_CODES) {
            Map<String, String> raw = code.equals("en") ? english : loadAsset(code);
            Map<Key, String> merged = new LinkedHashMap<>();
            for (Key key : Key.values()) {
                String value = raw.get(key.name());
                if (value == null && english != null) {
                    value = english.get(key.name());
                }
                if (value != null) {
                    merged.put(key, value);
                }
            }
            String name = raw.getOrDefault("name", code);
            List<String> aliases = withCanonical(code, parseAliases(raw.get("code")));
            REGISTRY.put(code, new Lang(code, name, merged, aliases));
        }
    }

    private static Map<String, String> loadAsset(String code) {
        String path = ASSET_PATH + code + ".txt";
        Map<String, String> result = new LinkedHashMap<>();
        try (InputStream stream = Lang.class.getResourceAsStream(path)) {
            if (stream == null) {
                return result;
            }
            try (Reader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                result.putAll(parse(reader));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return result;
    }

    private static void loadCustom() {
        if (customDir == null || !Files.isDirectory(customDir)) {
            return;
        }

        List<Path> files = new ArrayList<>();
        try (Stream<Path> stream = Files.list(customDir)) {
            stream.filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".txt"))
                    .forEach(files::add);
        } catch (IOException e) {
            e.printStackTrace();
            return;
        }
        files.sort(Path::compareTo);

        for (Path file : files) {
            try {
                loadCustomFile(file);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private static void loadCustomFile(Path file) throws IOException {
        Map<String, String> raw;
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            raw = parse(reader);
        }

        String fileName = file.getFileName().toString();
        String fallbackCode = fileName.substring(0, fileName.length() - ".txt".length());
        if (fallbackCode.toLowerCase(Locale.ROOT).endsWith("_lang")) {
            fallbackCode = fallbackCode.substring(0, fallbackCode.length() - "_lang".length());
        }

        List<String> aliases = parseAliases(raw.get("code"));
        String firstAlias = aliases.isEmpty() ? null : sanitizeCode(aliases.get(0));
        String code = firstAlias != null ? firstAlias : sanitizeCode(fallbackCode);
        if (code == null || REGISTRY.containsKey(code)) {
            return;
        }
        aliases = withCanonical(code, aliases);

        Lang base = REGISTRY.get(raw.getOrDefault("base", "en"));
        if (base == null) {
            base = REGISTRY.get("en");
        }

        Map<Key, String> merged = base != null
                ? new LinkedHashMap<>(base.messages)
                : new LinkedHashMap<>();
        for (Key key : Key.values()) {
            String value = raw.get(key.name());
            if (value != null) {
                merged.put(key, value);
            }
        }

        String name = raw.getOrDefault("name", code);
        REGISTRY.put(code, new Lang(code, name, merged, aliases));
    }

    private static Map<String, String> parse(Reader reader) throws IOException {
        Map<String, String> result = new LinkedHashMap<>();
        BufferedReader bufferedReader = new BufferedReader(reader);
        String line;
        while ((line = bufferedReader.readLine()) != null) {
            String trimmed = line.trim();
            if (trimmed.isEmpty() || trimmed.startsWith("#") || trimmed.startsWith("//")) {
                continue;
            }
            int separator = trimmed.indexOf('=');
            if (separator <= 0) {
                continue;
            }
            String key = trimmed.substring(0, separator).trim();
            String value = unescape(trimmed.substring(separator + 1).trim());
            result.put(key, value);
        }
        return result;
    }

    private static List<String> parseAliases(String value) {
        List<String> result = new ArrayList<>();
        if (value == null || value.isBlank()) {
            return result;
        }
        for (String part : value.split("[,，]")) {
            String alias = normalizeAlias(part);
            if (!alias.isEmpty() && !result.contains(alias)) {
                result.add(alias);
            }
        }
        return result;
    }

    private static List<String> withCanonical(String code, List<String> aliases) {
        List<String> result = new ArrayList<>();
        result.add(normalizeAlias(code));
        for (String alias : aliases) {
            if (!result.contains(alias)) {
                result.add(alias);
            }
        }
        return result;
    }

    private static String normalizeAlias(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }

    private static String escape(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\\", "\\\\")
                .replace("\r\n", "\\n")
                .replace("\n", "\\n")
                .replace("\r", "\\n");
    }

    private static String unescape(String value) {
        StringBuilder builder = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char current = value.charAt(i);
            if (current == '\\' && i + 1 < value.length()) {
                char next = value.charAt(++i);
                switch (next) {
                    case 'n' -> builder.append('\n');
                    case 'r' -> builder.append('\r');
                    case 't' -> builder.append('\t');
                    case '\\' -> builder.append('\\');
                    default -> builder.append('\\').append(next);
                }
            } else {
                builder.append(current);
            }
        }
        return builder.toString();
    }

    public static String sanitizeCode(String value) {
        if (value == null) {
            return null;
        }
        StringBuilder builder = new StringBuilder();
        for (char character : value.toLowerCase(Locale.ROOT).toCharArray()) {
            if ((character >= 'a' && character <= 'z')
                    || (character >= '0' && character <= '9')
                    || character == '_' || character == '-') {
                builder.append(character);
            } else if (Character.isWhitespace(character)) {
                builder.append('_');
            }
        }
        String result = builder.toString().replaceAll("_+", "_").replaceAll("^_+|_+$", "");
        if (result.isEmpty() || result.length() > 32) {
            return null;
        }
        return result;
    }

    public static Lang byCode(String value) {
        ensureLoaded();
        if (value == null || value.isBlank()) {
            return null;
        }
        String normalized = value.trim().toLowerCase(Locale.ROOT);
        Lang direct = REGISTRY.get(normalized);
        if (direct != null) {
            return direct;
        }
        for (Lang lang : REGISTRY.values()) {
            if (lang.matches(normalized)) {
                return lang;
            }
        }
        return null;
    }

    public static Lang defaultLang() {
        ensureLoaded();
        Lang systemLang = byCode(Locale.getDefault().getLanguage());
        if (systemLang != null) {
            return systemLang;
        }
        Lang english = REGISTRY.get("en");
        if (english != null) {
            return english;
        }
        return REGISTRY.values().stream().findFirst()
                .orElseGet(() -> new Lang("en", "English", Collections.emptyMap(),
                        Collections.singletonList("en")));
    }

    public static String[] codes() {
        ensureLoaded();
        return REGISTRY.keySet().toArray(new String[0]);
    }

    public enum Key {
        TOGGLE_ON,
        TOGGLE_OFF,
        ALREADY_SAVED_SERVER,
        NOT_FOUND_SERVER,
        INVALID_LENGTH,
        SAVED,
        ALREADY_SAVED,
        REMINDER_SAVED,
        ERROR_NO_LOGIN,
        NOT_SAVED,
        ASK_SAVE,
        NEED_LOGIN,
        NO_PASSWORD_ACCOUNT,
        NO_SERVER,
        LANG_SET,
        LANG_UNKNOWN,
        LANG_CURRENT,
        LANG_LIST,
        CUSTOMLANG_CREATED,
        CUSTOMLANG_EXISTS,
        CUSTOMLANG_BAD_NAME,
        CUSTOMLANG_BAD_BASE,
        CUSTOMLANG_HINT,
        CUSTOMLANG_ERROR,
        HELP
    }
}
