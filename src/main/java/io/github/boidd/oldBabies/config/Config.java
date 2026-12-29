package io.github.boidd.oldBabies.config;

import com.google.gson.*;
import io.github.boidd.oldBabies.LayerDefinitionOverrides;
import io.github.boidd.oldBabies.model.ModelSwappers;
import io.github.boidd.oldBabies.OldBabies;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class Config {

    private static final int CURRENT_CONFIG_VERSION = 2;

    private static final String CONFIG_VERSION = "config_version";
    private static final String DISABLED_ENTITIES_KEY = "disabled_entities";

    public enum Category {
        OLD,
        NEW
    }

    private final Set<EntityType<?>> disabledEntityTypes = new HashSet<>();
    private final Map<String, Boolean> options = new LinkedHashMap<>();

    public boolean isOptionEnabled(String key) {
        return options.get(key);
    }

    public void setOptionValue(String key, boolean value) {
        this.options.put(key, value);
    }

    private final Path configPath;

    private static final Map<Category, Set<EntityType<?>>> configurableEntities = new HashMap<>(){{
        put(Category.OLD, new HashSet<>());
        put(Category.NEW, new HashSet<>());
    }};

    public void enableEntity(EntityType<?> entityType) {
        disabledEntityTypes.remove(entityType);
    }

    public void disableEntity(EntityType<?> entityType) {
        disabledEntityTypes.add(entityType);
    }

    public static Set<EntityType<?>> getConfigurableEntities() {
        Set<EntityType<?>> completeSet = new HashSet<>();
        for (Category category : configurableEntities.keySet()) {
            Set<EntityType<?>> partialSet = getConfigurableEntities(category);
            completeSet.addAll(partialSet);
        }
        return completeSet;
    }

    public static Set<EntityType<?>> getConfigurableEntities(Category category) {
        Set<EntityType<?>> set = configurableEntities.get(category);
        if (set.isEmpty()) {
            set.addAll(ModelSwappers.getSwapperTypes(category));
            set.addAll(LayerDefinitionOverrides.getLayerDefinitionTypes(category));
        }
        return set;
    }

    public boolean isEntityEnabled(EntityType<?> entityType) {
        return OldBabies.isRevertibleType(entityType) && !disabledEntityTypes.contains(entityType);
    }

    public Config(Path path) {
        this.configPath = path;
        reload();
    }

    public void setFrom(Config config) {
        this.disabledEntityTypes.clear();
        this.disabledEntityTypes.addAll(config.disabledEntityTypes);
        for (String optionKey : config.options.keySet()) {
            this.options.put(optionKey, config.options.get(optionKey));
        }
    }

    public boolean matches(Config config) {
        return
            this.disabledEntityTypes.equals(config.disabledEntityTypes) &&
            this.options.equals(config.options)
        ;
    }

    public void resetConfig() {
        disabledEntityTypes.clear();
        disabledEntityTypes.addAll(getConfigurableEntities(Category.NEW));
        Options.loadDefaultOptions(this);
        options.put(Options.HIDE_BUTTON, OldBabies.isConfigAccessible());
    }

    public void reload() {
        Path path = this.configPath;
        this.resetConfig();
        try {
            File file = new File(path.toUri());
            if (file.exists()) {
                String data = Files.readString(path);
                JsonObject json = JsonParser.parseString(data).getAsJsonObject();
                JsonPrimitive versionElement = json.getAsJsonPrimitive(CONFIG_VERSION);
                int prevConfigVersion = versionElement == null ? 1 : versionElement.getAsInt();
                JsonArray disabledEntitiesArray = json.get(DISABLED_ENTITIES_KEY).getAsJsonArray();
                List<EntityType<?>> entitiesToDisable = new ArrayList<>();
                for (JsonElement element : disabledEntitiesArray.asList()) {
                    String entity = element.getAsString();
                    Optional<EntityType<?>> type = BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.tryParse(entity));
                    type.ifPresent(entitiesToDisable::add);
                }
                disabledEntityTypes.clear();
                disabledEntityTypes.addAll(entitiesToDisable);
                if (prevConfigVersion < 2) {
                    disabledEntityTypes.addAll(getConfigurableEntities(Category.NEW));
                }
                for (String optionKey : this.options.keySet()) {
                    JsonElement element = json.get(optionKey);
                    if (element != null) {
                        this.options.put(optionKey, element.getAsBoolean());
                    }
                }
            }
            this.saveToPath(path);
        } catch (IOException ioException) {
            OldBabies.LOGGER.error("Error loading config: {}", ioException.getMessage());
        }
    }

    public void saveToPath(Path path) {
        JsonObject jsonObject = new JsonObject();
        jsonObject.add(CONFIG_VERSION, new JsonPrimitive(CURRENT_CONFIG_VERSION));
        for (String option : this.options.keySet()) {
            JsonPrimitive primitive = new JsonPrimitive(this.options.get(option));
            jsonObject.add(option, primitive);
        }
        JsonArray list = new JsonArray();
        for (EntityType<?> disabled : disabledEntityTypes) {
            list.add(EntityType.getKey(disabled).toString());
        }
        jsonObject.add(DISABLED_ENTITIES_KEY, list);
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        String data = gson.toJson(jsonObject);
        try {
            Files.writeString(path, data, StandardCharsets.UTF_8);
        } catch (IOException ioException) {
            OldBabies.LOGGER.error("Failed to save config: {}", ioException.getMessage());
        }
    }

}
