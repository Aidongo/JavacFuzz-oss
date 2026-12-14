package enums;

import java.util.concurrent.ConcurrentHashMap;

public enum RuntimePropEnum {

    TMP_DIR("rumtime.tmpDir"),
    COVERAGE_DIR("runtime.coverageDir"),
    SEEDS_DIR("runtime.seedsDir");
    // ITERATION("runtime.iteration");
    
    private final String key;
    private static final ConcurrentHashMap<String, String> properties = new ConcurrentHashMap<>();

    private RuntimePropEnum(String key) {
        this.key = key;
    }

    public String getKey() {
        return key;
    }

    public void setValue(String value) {
        properties.put(key, value);
    }
    
    public String getValue() {
        return properties.get(key);
    }
}
