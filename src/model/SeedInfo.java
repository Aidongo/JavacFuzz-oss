package model;

import java.util.HashMap;

import main.FuzzingEngine;

// Store the information of seeds (.java files)
public class SeedInfo {
    private SeedInfo father;
    private HashMap<String, Integer> mutateCount;
    private String mutataionStrategy;
    private Outcome oc;
    private String mutatedName;

    private String path;
    private int totalCoverage = 0;


    private double totalExecTime = 0.0;
    private int callCount = 0;
    private int newCoverage = 0; // new Edges

    // fitness function parameter
    private static final double alpha = 0.2;
    private static final double beta = 0.5;
    private static final double delta = 10;
    private static final double gamma = 5;

    public Outcome getOc() {
        return oc;
    }


    public void setOc(Outcome oc) {
        this.oc = oc;
    }

    private boolean deprecated = false;

    private long fileSize; // Unit: Byte

    public SeedInfo() {
        mutateCount = new HashMap<>();
        father = null;
        mutataionStrategy = "";
    }

    public SeedInfo(String path) {
        this();
        this.path = path;    
    }

    public SeedInfo(SeedInfo seedInfo){
        this();
        this.father = seedInfo;
    }

    public void updateNewCoverage(double execTime, int newCoverage){
        this.totalExecTime += execTime;
        this.newCoverage = newCoverage;
        this.callCount++;
    }

    public void resetaAndUpdateCoverage(){
        this.totalCoverage += this.newCoverage;
        this.newCoverage = 0;
    }

    // Cauclate fitness function
    public double computeFitness() {
        int iteration = FuzzingEngine.getInstance().getIteration();
        double fitness = (this.newCoverage * (1 + alpha * iteration) + beta * totalCoverage + delta) / (callCount + gamma);
        return fitness;
    }

    public String getFileName(){
        return path.substring(path.lastIndexOf("/") + 1);
    }

    public HashMap<String, Integer> getMutateCount() {
        return mutateCount;
    }

    public long getFileSize() {
        return fileSize;
    }

    public void setFileSize(long fileSize) {
        this.fileSize = fileSize;
    }

    public void setMutateCount(HashMap<String, Integer> mutateCount) {
        this.mutateCount = mutateCount;
    }

    public SeedInfo getFather() {
        return father;
    }

    public void setFather(SeedInfo father) {
        this.father = father;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public void setDeprecated(boolean deprecated) {
        this.deprecated = deprecated;
    }

    public boolean isDeprecated(){
        return this.deprecated;
    }

    public int getTotalCoverage() {
        return totalCoverage;
    }


    public int getNewCoverage() {
        return newCoverage;
    }

    public String getMutatedName() {
        return mutatedName;
    }


    public void setMutatedName(String mutatedName) {
        this.mutatedName = mutatedName;
    }

    public String getMutataionStrategy() {
        return mutataionStrategy;
    }


    public void setMutataionStrategy(String mutataionStrategy) {
        this.mutataionStrategy = mutataionStrategy;
    }
}
