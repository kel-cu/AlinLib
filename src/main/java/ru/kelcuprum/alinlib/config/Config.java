package ru.kelcuprum.alinlib.config;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.util.GsonHelper;
import org.apache.logging.log4j.Level;
import ru.kelcuprum.alinlib.AlinLib;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class Config {
    private String _filePath;
    private JsonObject _jsonConfiguration = new JsonObject();
    private final boolean _isFile;

    public Config(String filePath) {
        this._filePath = filePath;
        this._isFile = true;
        load();
    }

    public Config(JsonObject jsonConfiguration) {
        this._jsonConfiguration = jsonConfiguration;
        this._isFile = false;
    }
    // -=-=-=-=-=-=-=-=-=-=-=-
    // EXPERIMENT
    // -=-=-=-=-=-=-=-=-=-=-=-
    private final Map<String, Boolean> booleanDefaults = new HashMap<>();
    private final Map<String, String> stringDefaults = new HashMap<>();
    private final Map<String, Number> numberDefaults = new HashMap<>();
    private final Map<String, JsonObject> jsonObjectDefaults = new HashMap<>();
    private final Map<String, JsonArray> jsonArrayDefaults = new HashMap<>();
    private boolean defaultBooleanValue = false;
    private String defaultStringValue = "";
    private Number defaultNumberValue = 0;
    private JsonObject defaultJsonObjectValue = new JsonObject();
    private JsonArray defaultJsonArrayValue = new JsonArray();
    private JsonElement defaultJsonElementValue = new JsonObject();
    //
    public Config setDefaultValue(Boolean value){
        this.defaultBooleanValue = value;
        return this;
    }
    public Config setDefaultValue(String value){
        this.defaultStringValue = value;
        return this;
    }
    public Config setDefaultValue(Number value){
        this.defaultNumberValue = value;
        return this;
    }
    public Config setDefaultValue(JsonObject value){
        this.defaultJsonObjectValue = value;
        return this;
    }
    public Config setDefaultValue(JsonArray value){
        this.defaultJsonArrayValue = value;
        return this;
    }
    public Config setDefaultValue(JsonElement value){
        this.defaultJsonElementValue = value;
        return this;
    }
    //
    public Config registerValue(String key, Boolean value){
        booleanDefaults.put(key, value);
        return this;
    }
    public Boolean getBoolean(String key){
        if(booleanDefaults.get(key) == null) return getBoolean(key, defaultBooleanValue);
        else return getBoolean(key, booleanDefaults.get(key));
    }
    public Config registerValue(String key, String value){
        stringDefaults.put(key, value);
        return this;
    }
    public String getString(String key){
        if(stringDefaults.get(key) == null) return getString(key, defaultStringValue);
        else return getString(key, stringDefaults.get(key));
    }
    public Config registerValue(String key, Number value){
        numberDefaults.put(key, value);
        return this;
    }
    public Number getNumber(String key){
        if(numberDefaults.get(key) == null) return getNumber(key, defaultNumberValue);
        else return getNumber(key, numberDefaults.get(key));
    }
    public Config registerValue(String key, JsonObject value){
        jsonObjectDefaults.put(key, value);
        return this;
    }
    public JsonObject getJsonObject(String key){
        if(jsonObjectDefaults.get(key) == null) return getJsonObject(key, defaultJsonObjectValue);
        else return getJsonObject(key, jsonObjectDefaults.get(key));
    }
    public Config registerValue(String key, JsonArray value){
        jsonArrayDefaults.put(key, value);
        return this;
    }
    public JsonArray getJsonArray(String key){
        if(jsonArrayDefaults.get(key) == null) return getJsonArray(key, defaultJsonArrayValue);
        else return getJsonArray(key, jsonArrayDefaults.get(key));
    }
    public JsonElement getJsonElement(String key){
        if(jsonArrayDefaults.get(key) == null) return getJsonElement(key, defaultJsonArrayValue);
        else return getJsonElement(key, jsonArrayDefaults.get(key));
    }
    // -=-=-=-=-=-=-=-=-=-=-=-
    private final HashMap<String, JsonElement> currentValues = new HashMap<>();
    /**
     * Сохранение конфигурации
     */
    public void save() {
        if (!_isFile) return;
        final Path configFile = Path.of(_filePath);

        try {
            Files.createDirectories(configFile.getParent());
            Files.writeString(configFile, _jsonConfiguration.toString());
        } catch (IOException e) {
            AlinLib.LOG.log(e.getLocalizedMessage(), Level.ERROR);
        }
    }

    /**
     * Загрузка файла конфигов
     */
    public void load() {
        if (!_isFile) return;
        final Path configFile = Path.of(_filePath);
        try {
            _jsonConfiguration = configFile.toFile().exists() ? GsonHelper.parse(Files.readString(configFile)) : new JsonObject();
        } catch (Exception e) {
            AlinLib.LOG.log(e.getLocalizedMessage(), Level.ERROR);
            save();
        }
    }

    /**
     * Сброс конфигурации
     */
    public Config reset() {
        this._jsonConfiguration = new JsonObject();
        save();
        return this;
    }

    /**
     * Преобразование в JSON
     */
    public JsonObject toJSON() {
        return this._jsonConfiguration;
    }

    /**
     * Преобразование в JSON
     */
    public String toString() {
        return toJSON().toString();
    }

    /**
     * Проверка мембера на нул
     */
    public boolean isJsonNull(String type) {
        if (this._jsonConfiguration == null) this._jsonConfiguration = new JsonObject();

        if (!this._jsonConfiguration.has(type))
            return true;

        return this._jsonConfiguration.get(type).isJsonNull();
    }
    public boolean isJsonNull(JsonElement element) {
        if (element == null) return true;
        return element.isJsonNull();
    }

    /**
     * Получение Boolean значения
     */
    public boolean getBoolean(String type, boolean defaultValue) {
        if(currentValues.containsKey(type) && currentValues.get(type).getAsJsonPrimitive().isBoolean()) return currentValues.get(type).getAsBoolean();
        if (this._jsonConfiguration == null) this._jsonConfiguration = new JsonObject();
        if (!isJsonNull(type) && !(this._jsonConfiguration.get(type).getAsJsonPrimitive().isBoolean()))
            setBoolean(type, defaultValue);
        JsonElement el = this._jsonConfiguration.get(type);
        if(!isJsonNull(el)) currentValues.put(type, el);
        return isJsonNull(type) ? defaultValue : this._jsonConfiguration.get(type).getAsBoolean();
    }

    /**
     * Задать значения Boolean
     */
    public Config setBoolean(String type, boolean newValue) {
        this._jsonConfiguration.addProperty(type, newValue);
        currentValues.put(type, _jsonConfiguration.get(type));
        save();
        return this;
    }

    /**
     * Получение String значения
     */

    public String getString(String type, String defaultValue) {
        if(currentValues.containsKey(type) && currentValues.get(type).getAsJsonPrimitive().isString()) return currentValues.get(type).getAsString();
        if (this._jsonConfiguration == null) this._jsonConfiguration = new JsonObject();
        if (!isJsonNull(type) && !(this._jsonConfiguration.get(type).getAsJsonPrimitive().isString()))
            setString(type, defaultValue);
        JsonElement el = this._jsonConfiguration.get(type);
        if(!isJsonNull(el)) currentValues.put(type, el);
        return isJsonNull(type) ? defaultValue : this._jsonConfiguration.get(type).getAsString();
    }

    /**
     * Задать значения String
     */
    public Config setString(String type, String newValue) {
        this._jsonConfiguration.addProperty(type, newValue);
        currentValues.put(type, _jsonConfiguration.get(type));
        save();
        return this;
    }

    /**
     * Получение Number значения
     */

    public Number getNumber(String type, Number defaultValue) {
        if(currentValues.containsKey(type) && currentValues.get(type).getAsJsonPrimitive().isNumber()) return currentValues.get(type).getAsNumber();
        if (this._jsonConfiguration == null) this._jsonConfiguration = new JsonObject();
        if (!isJsonNull(type) && !(this._jsonConfiguration.get(type).getAsJsonPrimitive().isNumber()))
            setNumber(type, defaultValue);
        JsonElement el = this._jsonConfiguration.get(type);
        if(!isJsonNull(el)) currentValues.put(type, el);
        return isJsonNull(type) ? defaultValue : this._jsonConfiguration.get(type).getAsNumber();
    }

    /**
     * Задать значения Number
     */
    public Config setNumber(String type, Number newValue) {
        this._jsonConfiguration.addProperty(type, newValue);
        currentValues.put(type, _jsonConfiguration.get(type));
        save();
        return this;
    }

    /**
     * Получение JsonObject значения
     */

    public JsonObject getJsonObject(String type, JsonObject defaultValue) {
        if(currentValues.containsKey(type) && currentValues.get(type).isJsonObject()) return currentValues.get(type).getAsJsonObject();
        if (this._jsonConfiguration == null) this._jsonConfiguration = new JsonObject();
        if (!isJsonNull(type) && !(this._jsonConfiguration.get(type).isJsonObject()))
            setJsonObject(type, defaultValue);
        JsonElement el = this._jsonConfiguration.get(type);
        if(!isJsonNull(el)) currentValues.put(type, el);
        return isJsonNull(type) ? defaultValue : this._jsonConfiguration.get(type).getAsJsonObject();
    }


    /**
     * Задать значения Config
     */
    public Config getConfig(String type, Config defaultValue){
        return new Config(getJsonObject(type, defaultValue == null ? new JsonObject() : defaultValue.toJSON()));
    }
    public Config setConfig(String type, Config newValue){
        setJsonObject(type, newValue.toJSON());
        currentValues.put(type, _jsonConfiguration.get(type));
        save();
        return this;
    }

    /**
     * Задать значения JsonObject
     */
    public Config setJsonElement(String type, JsonElement newValue) {
        this._jsonConfiguration.add(type, newValue);
        currentValues.put(type, _jsonConfiguration.get(type));
        save();
        return this;
    }

    /**
     * Получение JsonElement значения
     */

    public JsonElement getJsonElement(String type, JsonElement defaultValue) {
        if(currentValues.containsKey(type)) return currentValues.get(type);
        if (this._jsonConfiguration == null) this._jsonConfiguration = new JsonObject();
        if (!isJsonNull(type) && !(this._jsonConfiguration.get(type).isJsonPrimitive()))
            setJsonElement(type, defaultValue);
        JsonElement el = this._jsonConfiguration.get(type);
        if(!isJsonNull(el)) currentValues.put(type, el);
        return isJsonNull(type) ? defaultValue : this._jsonConfiguration.get(type).getAsJsonObject();
    }

    /**
     * Задать значения JsonElement
     */
    public Config setJsonObject(String type, JsonObject newValue) {
        this._jsonConfiguration.add(type, newValue);
        currentValues.put(type, _jsonConfiguration.get(type));
        save();
        return this;
    }

    /**
     * Получение JsonArray значения
     */

    public JsonArray getJsonArray(String type, JsonArray defaultValue) {
        if(currentValues.containsKey(type) && currentValues.get(type).isJsonArray()) return currentValues.get(type).getAsJsonArray();
        if (this._jsonConfiguration == null) this._jsonConfiguration = new JsonObject();
        if (!isJsonNull(type) && !(this._jsonConfiguration.get(type).isJsonArray()))
            setJsonArray(type, defaultValue);
        JsonElement el = this._jsonConfiguration.get(type);
        if(!isJsonNull(el)) currentValues.put(type, el);
        return isJsonNull(type) ? defaultValue : this._jsonConfiguration.get(type).getAsJsonArray();
    }

    /**
     * Задать значения JsonArray
     */
    public Config setJsonArray(String type, JsonArray newValue) {
        this._jsonConfiguration.add(type, newValue);
        currentValues.put(type, _jsonConfiguration.get(type));
        save();
        return this;
    }

    public Config resetValue(String type){
        if(!isJsonNull(type)) this._jsonConfiguration.remove(type);
        currentValues.remove(type);
        save();
        return this;
    }

}