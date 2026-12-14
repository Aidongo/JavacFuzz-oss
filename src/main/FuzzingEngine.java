package main;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.*;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import enums.CompileTagEnum;
import enums.RuntimePropEnum;
import model.Outcome;
import model.SeedInfo;
import model.SeedPool;
import mutation.MutationController;
import utils.CmdManager;
import utils.ConfigManager;
import utils.Logger;
import utils.util;

// Singleton class to manage the fuzzing engine
public class FuzzingEngine {
    public static final int MAX_ITERATION = Integer.MAX_VALUE;
    public static final int NEW_EDGE_THRESHOLD = 200;

    private static final String coverageFile = "coverage.txt";
    private static final String runtimeDir = "./runtime";
    private static final String seedsDir = "seeds";

    private static String runCmd;
    private static FuzzingEngine instance;

    private ArrayList<SeedInfo> seeds;
    private SeedPool seedPool;
    private Set<String> coverage;
    public int iteration;
    private int iterationLimit;

    private CmdManager cmdManager;
    private ConfigManager configManager;

    // Private constructor to enforce singleton pattern
    private FuzzingEngine(){
        seeds = new ArrayList<>();
        coverage = new HashSet<>();
        iteration = 0;
        iterationLimit = MAX_ITERATION;
    }

    // Public method to get instance of FuzzingEngine
    public static FuzzingEngine getInstance(){
        if(instance == null){
            instance = new FuzzingEngine();
        }
        return instance;
    }

    public int getIteration() {
        return iteration;
    }

    // Prepares the fuzzing engine for execution: Initializes the config and command managers, sets the temporary path, and runs the command
    public void prepare(String configPath){
        // Set the runtime environment property 
        String tmpDir = runtimeDir + "/tmp-" + Instant.now().getEpochSecond();
        RuntimePropEnum.TMP_DIR.setValue(tmpDir);
        RuntimePropEnum.COVERAGE_DIR.setValue(RuntimePropEnum.TMP_DIR.getValue() + "/" + coverageFile);
        RuntimePropEnum.SEEDS_DIR.setValue(tmpDir + "/" + seedsDir);
        Logger.info("Runtime directory: " + RuntimePropEnum.TMP_DIR.getValue());

        // Check if the tmpDir exists, if no, create it
        try {
            if (!Files.exists(Paths.get(tmpDir))) {
                Files.createDirectories(Paths.get(tmpDir));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        // Initiliazed the managers
        this.configManager = ConfigManager.getInstance(configPath);
        this.cmdManager = CmdManager.getInstance(configManager.getProperties());
        this.seedPool = SeedPool.getInstance();
        
        // Copy the input corpus to seeds dir
        util.mkdir(RuntimePropEnum.SEEDS_DIR.getValue());
        seeds = util.prepareInputCorpus(configManager.getConfig("targetDirectory"), RuntimePropEnum.SEEDS_DIR.getValue() + "/iteration-0");
    }

    // Runs the fuzzing engine
    public void startFuzzing(String configPath){
       prepare(configPath);

        // Find the optimal seed
        SeedInfo optimalSeed = null;
        Logger.stageInfo("Initial Seed: " + seeds.size() + " , " + "Time: " + util.getCurrentTime());
        for(SeedInfo seed : seeds){
            Outcome oc = run(seed);
            int newEdges = analyseCoverage(seed, oc);
            seed.updateNewCoverage(oc.getExecTime(), newEdges);
            seed.resetaAndUpdateCoverage();
            seedPool.addSeed(seed);
        }
        optimalSeed = seedPool.getOptimalSeed();
        Logger.success("Optimal Seed: \"" + optimalSeed.getPath() + "\" [edges-" + optimalSeed.getTotalCoverage() + "]");
        
        iteration = 1;
        coverage.clear();
        while(iteration <= iterationLimit) {
            SeedInfo lastOptimalSeed = optimalSeed;
            // get the new optimal seed
            optimalSeed = seedPool.getOptimalSeed();
            optimalSeed.setFather(lastOptimalSeed);

            // 初始化seed
            String path = optimalSeed.getPath();
            optimalSeed = new SeedInfo(optimalSeed);
            optimalSeed.setPath(path);
        
            Logger.stageInfo("ITERATION: " + iteration + " , " + "Time: " + util.getCurrentTime());
            Logger.info("Live seeds: " + seedPool.getSize());
            util.mkdir(RuntimePropEnum.TMP_DIR.getValue() + "/" + seedsDir + "/iteration-" + iteration);
            
            fuzzSeed(optimalSeed);
            Logger.info("Fintess: " + optimalSeed.computeFitness());
            optimalSeed.resetaAndUpdateCoverage();
            iteration++;
        }  
        
    }

    public void fuzzSeed(SeedInfo seedInfo){
        // 将文件转移到 iteration-x 目录下后变异后进行测试
        String newPath = RuntimePropEnum.SEEDS_DIR.getValue() + "/iteration-" + iteration + "/" + seedInfo.getFileName();
        util.moveFile(seedInfo.getPath(), newPath);
        seedInfo.setPath(newPath);

        if (iteration !=0) {
            seedInfo = MutationController.runMutator(seedInfo);
        }

        if(seedInfo.isDeprecated()) {
            seedInfo.getFather().setDeprecated(true);
            seedPool.removeSeed(seedInfo.getFather());
            Logger.info("Deprecated seed: " + seedInfo.getFather().getPath() + " -> " + seedInfo.getPath());
            return;
        }

        // fuzz the single seed, return the execution outcome
        Outcome outcome = run(seedInfo);
        int newEdgesCount = analyseCoverage(seedInfo, outcome);
        if(newEdgesCount > NEW_EDGE_THRESHOLD ){
            seedPool.addSeed(seedInfo);
            MutationController.rewardStrategyScores(seedInfo.getMutataionStrategy());
            Logger.success("New edges found: " + newEdgesCount);
        } else {
            // abondon 
            seedInfo.setDeprecated(true);
            seedInfo.getFather().setDeprecated(true);
            seedPool.removeSeed(seedInfo.getFather());
            Logger.info("Deprecated seed: " + seedInfo.getFather().getPath() + " -> " + seedInfo.getPath());
        }
        Logger.success("Total edges: " + coverage.size());

        seedInfo.updateNewCoverage(outcome.getExecTime(), newEdgesCount);
    }

    public Outcome run(SeedInfo seedInfo) {
        String runCmd = cmdManager.generateCmd(seedInfo.getPath());
        Outcome oc = new Outcome();
        oc.setFileSize(new File(seedInfo.getPath()).length());
        // System.out.println(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS")));
        long startTime = System.nanoTime();
        ArrayList<String> res = util.exec(runCmd);
        long endTime = System.nanoTime();
        oc.setExecTime((endTime - startTime) / 1000000.0); // Unit.ms
        
        for(String line:res) {
            line = line.toLowerCase();
            // Compiler Exception
            if(line.contains(CompileTagEnum.COMPILER_EXCEPTION.getTag())){
                System.out.println("!!! New compiler exception found !!!");
                oc.setCompilerException(true);
                break;
            }else if(line.contains(CompileTagEnum.COMPILER_EXCEPTION.getTag())){
                oc.setCompilationError(true);
                break;
            }else if(line.contains(CompileTagEnum.NORMAL_EXCEPTION.getTag())){
                oc.setNormalException(true);
                break;
            }
        }
        if(oc.isCompilationError() || oc.isCompilerException() || oc.isNormalException()) {
            for(int i = 0; i < 50 && i < res.size(); i++) {
                System.out.println(res.get(i));
            }
        }else {
            oc.setPass(true);
        }

        seedInfo.setOc(oc);
        Logger.executionInfo(oc.toString());
        return oc;
    }   

    // Analyze the coverage, Determine if a new edge is generated; Return the amount of the new edges.
    public int analyseCoverage(SeedInfo seedInfo, Outcome oc){
        String coverageDir = RuntimePropEnum.COVERAGE_DIR.getValue();
        File coverageFile = new File(coverageDir);
        if(!coverageFile.exists()){
            Logger.error("Coverage file not exits: " + coverageDir);
            return -1;
        }
        try (Stream<String> lines = Files.lines(coverageFile.toPath())) {
            Set<String> curCoverage = lines
                    .map(line -> line.split(":")[0])
                    .collect(Collectors.toSet());
            int cur = curCoverage.size();
            Logger.success("Edges collected: " + cur);
            curCoverage.removeAll(coverage);
            coverage.addAll(curCoverage);

            if (iteration == 0) {
                return cur;
            }
            
            int newEdges = curCoverage.size();
            return newEdges;
        } catch (IOException e) {
            e.printStackTrace();
            Logger.error("Error reading coverage file: " + coverageDir);
            return -1;
        }
    }

}

