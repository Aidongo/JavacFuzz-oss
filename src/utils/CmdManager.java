package utils;

import java.util.Properties;

import enums.RuntimePropEnum;

public class CmdManager {
    private static CmdManager instance;
    private Properties prop;

    private String aflplusplus;
    private String javacPath;
    private String aflShowmap;
    private String timeoutSetting;   // -t
    private String outputSetting;    // -o
    private String options; // command-line options:  --release 12 --enable-preview
    private String coveragePath;

    private String cmd;

    // Private constructor to enforce singleton pattern
    private CmdManager(Properties properties) {
        init(properties);
    }

    // Public method to get instance of CmdManager
    public static  CmdManager getInstance(Properties properties) {
        if (instance == null) {
            instance = new CmdManager(properties);
        }
        return instance;
    }

    // Initialize the command from config file
    private void init(Properties properties){
        if(properties == null) {
            throw new IllegalStateException("Config setting has not been initialized");
        }
        this.prop = properties;
        aflplusplus = prop.getProperty("AFLplusplus");
        javacPath = prop.getProperty("javac");
        aflShowmap = aflplusplus + "/afl-showmap";
        timeoutSetting = "-t " + prop.getProperty("timeout");
        coveragePath = RuntimePropEnum.COVERAGE_DIR.getValue();
        outputSetting = "-o " + coveragePath;
        options = prop.getProperty("options");

        this.cmd = new StringBuilder().append(aflShowmap).append(" ")
                        .append(timeoutSetting).append(" ")
                        .append(outputSetting).append(" ")
                        .append(javacPath).toString();
    }

    // Generates the runtime command (String)
    public String generateCmd(String filePath){
        String runCmd = this.cmd;
        runCmd += " " + filePath;
        // System.out.println(runCmd);
        return runCmd;
    }

    public String generateCmd(String filePath, String newCoveragePath){
        String newOutputSetting = "-o " + newCoveragePath;
        // Create a new StringBuilder and append the new outputSetting
        StringBuilder runCmdBuilder = new StringBuilder().append(aflShowmap).append(" ")
                                            .append(timeoutSetting).append(" ")
                                            .append(newOutputSetting).append(" ")
                                            .append(javacPath).append(" ")
                                            .append(filePath);
                                            
        return runCmdBuilder.toString();
    }

}
