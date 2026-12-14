package utils;

import java.io.*;
import java.util.Properties;

public class ConfigManager {
        
    private static ConfigManager instance;
    private static String configFilePath;
    private Properties property;

    private ConfigManager() {
        property = new Properties();
        loadConfig(configFilePath);
    }

    public static ConfigManager getInstance(String configFilePath){
        if(instance == null) {
            ConfigManager.configFilePath = configFilePath;
            instance = new ConfigManager();
        }
        return instance;
    }

    public static ConfigManager getInstance() {
        if (instance == null) {
            throw new IllegalStateException("ConfigManager has not been initialized with a config file path.");
        }
        return instance;
    }

    // load config setting from config file
    private void loadConfig(String configFilePath){
        property = new Properties();
        try{
            FileInputStream input = new FileInputStream(configFilePath);
            property.load(input);
        }catch (IOException e){
            e.printStackTrace();
        }
    }

    public String getConfig(String key){
        return property.getProperty(key);
    }

    public Properties getProperties(){
        return property;
    }
}
