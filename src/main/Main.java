package main;

public class Main {
    public static void main(String[] args){
        String configFilePath="config/javac11.properties";
        FuzzingEngine fuzzingEngine = FuzzingEngine.getInstance();
        fuzzingEngine.startFuzzing(configFilePath);
    }
}