package com.gradlemedium201.configuration.loader;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.ConfigurationPropertiesBindingPostProcessor;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.io.*;
import java.util.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Configuration loader service that loads and processes configuration from various sources.
 * Supports file-based, classpath, and remote configuration loading capabilities with
 * automatic merging and override functionality.
 *
 * @author gradlemedium201-team
 */
@Service
public class ConfigurationLoader {
    private static final Logger LOGGER = LoggerFactory.getLogger(ConfigurationLoader.class);
    
    private List<String> configurationSources;
    private Properties loadedProperties;
    
    @Autowired
    private Environment environment;
    
    @Autowired
    private ConfigurationPropertiesBindingPostProcessor propertiesBindingPostProcessor;

    /**
     * Default constructor initializing required fields
     */
    public ConfigurationLoader() {
        this.configurationSources = new ArrayList<>();
        this.loadedProperties = new Properties();
    }
    
    /**
     * Initialize the configuration loader with default sources
     */
    @PostConstruct
    public void init() {
        // Add default configuration sources
        configurationSources.add("classpath:application.properties");
        configurationSources.add("classpath:application-${spring.profiles.active}.properties");
        configurationSources.add("file:./config/application.properties");
        
        try {
            // Load configurations from all sources
            reloadConfiguration();
        } catch (Exception e) {
            LOGGER.error("Failed to initialize configuration loader", e);
        }
    }
    
    /**
     * Loads configuration from a specified source.
     * Supports file, classpath, and URL sources.
     *
     * @param source the configuration source location
     * @return Properties object containing loaded configuration
     * @throws IOException if the configuration source cannot be read
     */
    public Properties loadConfiguration(String source) {
        LOGGER.debug("Loading configuration from source: {}", source);
        Properties properties = new Properties();
        
        try {
            // Handle different types of sources
            if (source.startsWith("classpath:")) {
                String path = source.substring("classpath:".length());
                try (InputStream is = getClass().getClassLoader().getResourceAsStream(path)) {
                    if (is != null) {
                        properties.load(is);
                        LOGGER.info("Loaded configuration from classpath: {}", path);
                    } else {
                        LOGGER.warn("Configuration resource not found: {}", path);
                    }
                }
            } else if (source.startsWith("file:")) {
                String path = source.substring("file:".length());
                Path filePath = Paths.get(path);
                if (Files.exists(filePath)) {
                    try (InputStream is = new FileInputStream(filePath.toFile())) {
                        properties.load(is);
                        LOGGER.info("Loaded configuration from file: {}", path);
                    }
                } else {
                    LOGGER.warn("Configuration file not found: {}", path);
                }
            } else if (source.startsWith("http:") || source.startsWith("https:")) {
                // TODO: Implement HTTP configuration loading
                LOGGER.warn("HTTP configuration loading is not yet implemented");
            } else {
                // Default to file loading
                File file = new File(source);
                if (file.exists() && file.canRead()) {
                    try (InputStream is = new FileInputStream(file)) {
                        properties.load(is);
                        LOGGER.info("Loaded configuration from default file path: {}", source);
                    }
                } else {
                    LOGGER.warn("Cannot read configuration file: {}", source);
                }
            }
            
            // Process property placeholders and substitutions
            processPropertyPlaceholders(properties);
            
        } catch (IOException e) {
            LOGGER.error("Error loading configuration from source: " + source, e);
            // FIXME: Should we throw the exception or return empty properties?
        }
        
        return properties;
    }
    
    /**
     * Process property placeholders using the ${property} syntax,
     * replacing them with actual values from the environment or other properties.
     *
     * @param properties The properties to process
     */
    private void processPropertyPlaceholders(Properties properties) {
        // Create a copy of the properties to avoid concurrent modification
        Properties originalProperties = new Properties();
        originalProperties.putAll(properties);
        
        for (String key : originalProperties.stringPropertyNames()) {
            String value = originalProperties.getProperty(key);
            
            if (value.contains("${")) {
                int startIndex = value.indexOf("${");
                int endIndex = value.indexOf("}", startIndex);
                
                if (endIndex > startIndex) {
                    String placeholder = value.substring(startIndex + 2, endIndex);
                    String replacement;
                    
                    // Check if there's a default value specified
                    if (placeholder.contains(":")) {
                        String[] parts = placeholder.split(":", 2);
                        replacement = environment.getProperty(parts[0]);
                        if (replacement == null) {
                            replacement = parts[1];
                        }
                    } else {
                        replacement = environment.getProperty(placeholder);
                        if (replacement == null) {
                            replacement = originalProperties.getProperty(placeholder);
                        }
                    }
                    
                    if (replacement != null) {
                        String newValue = value.substring(0, startIndex) + 
                                          replacement + 
                                          value.substring(endIndex + 1);
                        properties.setProperty(key, newValue);
                    }
                }
            }
        }
    }
    
    /**
     * Reloads configuration from all registered sources.
     */
    public void reloadConfiguration() {
        LOGGER.info("Reloading configuration from all sources...");
        
        // Clear current loaded properties
        loadedProperties.clear();
        
        // Load properties from all sources
        List<Properties> allProperties = new ArrayList<>();
        
        for (String source : configurationSources) {
            // Resolve any environment variables in the source path
            String resolvedSource = resolveEnvironmentVariables(source);
            Properties props = loadConfiguration(resolvedSource);
            if (!props.isEmpty()) {
                allProperties.add(props);
            }
        }
        
        // Merge all loaded properties
        loadedProperties = mergeConfigurations(allProperties);
        
        LOGGER.info("Configuration reload complete. Loaded {} properties from {} sources", 
                loadedProperties.size(), configurationSources.size());
    }
    
    /**
     * Resolves environment variables in a path string using ${ENV_VAR} syntax.
     *
     * @param source the source string that may contain environment variables
     * @return the source string with environment variables resolved
     */
    private String resolveEnvironmentVariables(String source) {
        if (!source.contains("${")) {
            return source;
        }
        
        StringBuilder result = new StringBuilder();
        int startIndex = 0;
        int varStartIndex;
        int varEndIndex;
        
        while ((varStartIndex = source.indexOf("${", startIndex)) >= 0) {
            result.append(source, startIndex, varStartIndex);
            varEndIndex = source.indexOf("}", varStartIndex);
            
            if (varEndIndex < 0) {
                // No closing brace, just append the rest and break
                result.append(source.substring(varStartIndex));
                break;
            }
            
            String varName = source.substring(varStartIndex + 2, varEndIndex);
            String envValue = environment.getProperty(varName);
            
            if (envValue != null) {
                result.append(envValue);
            } else {
                // If environment variable not found, leave the placeholder as is
                result.append("${").append(varName).append("}");
            }
            
            startIndex = varEndIndex + 1;
        }
        
        if (startIndex < source.length()) {
            result.append(source.substring(startIndex));
        }
        
        return result.toString();
    }
    
    /**
     * Merges multiple configuration Properties objects into a single Properties object.
     * Properties from later configs override properties from earlier configs.
     *
     * @param configs List of Properties objects to merge
     * @return merged Properties object
     */
    public Properties mergeConfigurations(List<Properties> configs) {
        LOGGER.debug("Merging {} configuration sources", configs.size());
        Properties merged = new Properties();
        
        for (Properties config : configs) {
            // Merge each configuration into the result
            for (String key : config.stringPropertyNames()) {
                merged.setProperty(key, config.getProperty(key));
            }
        }
        
        return merged;
    }
    
    /**
     * Adds a configuration source to the list of sources.
     *
     * @param source the configuration source location to add
     */
    public void addConfigurationSource(String source) {
        if (!configurationSources.contains(source)) {
            configurationSources.add(source);
            LOGGER.info("Added configuration source: {}", source);
        }
    }
    
    /**
     * Removes a configuration source from the list of sources.
     *
     * @param source the configuration source location to remove
     * @return true if the source was removed, false otherwise
     */
    public boolean removeConfigurationSource(String source) {
        boolean removed = configurationSources.remove(source);
        if (removed) {
            LOGGER.info("Removed configuration source: {}", source);
        }
        return removed;
    }
    
    /**
     * Returns a copy of the currently loaded properties.
     *
     * @return a copy of loaded properties
     */
    public Properties getLoadedProperties() {
        Properties copy = new Properties();
        copy.putAll(loadedProperties);
        return copy;
    }
    
    /**
     * Gets a specific property value from the loaded configuration.
     *
     * @param key the property key
     * @return the property value, or null if the key is not found
     */
    public String getProperty(String key) {
        return loadedProperties.getProperty(key);
    }
    
    /**
     * Gets a specific property value from the loaded configuration with a default value.
     *
     * @param key the property key
     * @param defaultValue the default value to return if the key is not found
     * @return the property value, or the default value if the key is not found
     */
    public String getProperty(String key, String defaultValue) {
        return loadedProperties.getProperty(key, defaultValue);
    }
    
    /**
     * Returns the list of configuration sources.
     *
     * @return List of configuration source locations
     */
    public List<String> getConfigurationSources() {
        return new ArrayList<>(configurationSources);
    }
}