package net.mcauth.AuthServer.Util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import net.mcauth.AuthServer.Main;
import org.yaml.snakeyaml.DumperOptions;
import org.yaml.snakeyaml.Yaml;

import java.io.IOException;
import java.io.InputStream;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

public class Config {

    private static Main main = Main.getInstance();

    private String fileName;
    private Path path;
    private Map<String, Object> data;

    public Config(String dir, String fileName) {

        this.fileName = fileName;
        this.path = Path.of(dir, fileName);

        try {

            Files.createDirectories(path.getParent());

            if (Files.notExists(path)) {

                try (InputStream def = Config.class.getResourceAsStream("/" + fileName)) {

                    if (def == null) {

                        throw new IllegalStateException("No bundled " + fileName);

                    }

                    Files.copy(def, path);

                }

            }

            try (InputStream in = Files.newInputStream(path)) {

                this.data = new Yaml().load(in);

            }

        } catch (IOException e) {

            main.logger.error("Failed to parse {}: {}", this.fileName, e);

        }

    }

    public Object get(String path) {

        Object current = this.data;

        for (String key : path.split("\\.")) {

            if (!(current instanceof Map<?, ?> map)) return null;

            current = map.get(key);

        }

        return current;

    }

    public void set(String path, String value) {

        String[] keys = path.split("\\.");
        Map<String, Object> current = this.data;

        for (int i = 0; i < keys.length - 1; i++) {

            Object next = current.get(keys[i]);

            if (!(next instanceof Map<?, ?>)) {

                next = new LinkedHashMap<String, Object>();
                current.put(keys[i], next);

            }

            current = (Map<String, Object>) next;

        }

        current.put(keys[keys.length - 1], value);
        save();

    }

    public void save() {

        DumperOptions options = new DumperOptions();
        options.setDefaultFlowStyle(DumperOptions.FlowStyle.BLOCK);

        try (Writer writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {

            new Yaml(options).dump(data, writer);

        } catch (IOException e) {

            main.logger.error("Failed to save {}", fileName, e);

        }

    }

    public String getString(String key) {

        return Objects.toString(get(key), null);

    }

    public String getString(String key, String def) {

        return Objects.toString(get(key), def);

    }

    public List<String> getStringList(String key) {

        Object value = get(key);

        if (!(value instanceof List<?>)) return null;

        return ((List<?>) value).stream()
                .map(item -> Objects.toString(item, null))
                .collect(Collectors.toList());

    }

    public List<String> getStringList(String key, List<String> def) {

        Object value = get(key);

        if (!(value instanceof List<?>)) return def;

        return ((List<?>) value).stream()
                .map(item -> Objects.toString(item, null))
                .collect(Collectors.toList());

    }

    public List<Object> getList(String key) {

        Object value = get(key);

        if (!(value instanceof List<?>)) return null;

        return ((List<?>) value).stream()
                .map(item -> Objects.toString(item, null))
                .collect(Collectors.toList());

    }

    public List<Object> getList(String key, List<Object> def) {

        Object value = get(key);

        if (!(value instanceof List<?>)) return def;

        return ((List<?>) value).stream()
                .map(item -> Objects.toString(item, null))
                .collect(Collectors.toList());

    }

    public Integer getInt(String key) {

        return Integer.parseInt(getString(key));

    }

    public Integer getInt(String key, Integer def) {

        return Integer.parseInt(getString(key, String.valueOf(def)));

    }

    public Long getLong(String key) {

        return Long.parseLong(getString(key));

    }

    public Long getLong(String key, Long def) {

        return Long.parseLong(getString(key, String.valueOf(def)));

    }

    public Boolean getBoolean(String key) {

        return Boolean.parseBoolean(getString(key, null));

    }

    public Boolean getBoolean(String key, Boolean def) {

        return Boolean.parseBoolean(getString(key, String.valueOf(def)));

    }

    public Component getComponent(String key) {

        String raw = Objects.toString(get(key), null);

        return raw != null ? MiniMessage.miniMessage().deserialize(raw) : null;

    }

    public Component getComponent(String key, String def) {

        String raw = Objects.toString(get(key), null);

        return MiniMessage.miniMessage().deserialize(raw != null ? raw : def);

    }

    public Component getComponent(String key, TextColor color) {

        String raw = Objects.toString(get(key), null);

        return raw != null ? MiniMessage.miniMessage().deserialize(raw).color(color) : null;

    }

    public Component getComponent(String key, String def, TextColor color) {

        String raw = Objects.toString(get(key), null);

        return MiniMessage.miniMessage().deserialize(raw != null ? raw : def).color(color);

    }

    public Component getComponent(String key, TagResolver tagResolver) {

        String raw = Objects.toString(get(key), null);

        return raw != null ? MiniMessage.miniMessage().deserialize(raw, tagResolver) : null;

    }

    public Component getComponent(String key, String def, TagResolver tagResolver) {

        String raw = Objects.toString(get(key), null);

        return MiniMessage.miniMessage().deserialize(raw != null ? raw : def, tagResolver);

    }

    public Component getComponent(String key, TextColor color, TagResolver tagResolver) {

        String raw = Objects.toString(get(key), null);

        return raw != null ? MiniMessage.miniMessage().deserialize(raw, tagResolver).color(color) : null;

    }

    public Component getComponent(String key, String def, TextColor color, TagResolver tagResolver) {

        String raw = Objects.toString(get(key), null);

        return MiniMessage.miniMessage().deserialize(raw != null ? raw : def, tagResolver).color(color);

    }

}
