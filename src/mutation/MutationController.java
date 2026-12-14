package mutation;


import java.util.HashMap;
import java.util.Map;
import java.util.Random;

import com.github.javaparser.ast.CompilationUnit;

import model.SeedInfo;
import mutation.mutators.Mutator;
import utils.Logger;
import utils.Parser;

public class MutationController {
    public static SeedInfo mutatSeedInfo;
    public static CompilationUnit compilationUnit;
    public static int liveMutatorIndex;
    public static String[] mutators = new String[]{
        "ArithmeticOperatorMutator",
        "BooleanSubexprReplacementMutator",
        "ControlFlowMutator",
        "MethodBodyRemovalMutator",
        "StmtDeletionMutator",
        "TypeMutator"
    };    

    // Map of strategy scores and number of strategy iterations
    private static Map<String, Integer> strategyScores = new HashMap<>();
    private static Map<String, Integer> strategyIterations = new HashMap<>();
    private static final int REWARD_SCORE = 2; // Bonus points
    private static final int MAX_ITERATIONS_PER_STRATEGY = 10; // Maximum number of iterations per strategy




    public static String getRandomMutator(){
        return mutators[new Random().nextInt(mutators.length)];
    }

    public static String selectStrategy() {
        // If all strategies have reached the maximum number of iterations, reset the iteration count table
        if (strategyIterations.values().stream().allMatch(val -> val >= MAX_ITERATIONS_PER_STRATEGY)) {
            strategyIterations.clear();
        }

        // Calculate choice probabilities based on strategy scores
        int totalScore = strategyScores.values().stream().mapToInt(Integer::intValue).sum();
        if (totalScore <= 0) {
            // If all strategies have 0 score, return a random strategy
            String randomStrategy = getRandomMutator();
            updateScoreAndIterations(randomStrategy);
            return randomStrategy;
        }
        int randomValue = new Random().nextInt(totalScore);
        int cumulativeScore = 0;
        for (String strategy : mutators) {
            cumulativeScore += strategyScores.getOrDefault(strategy, 1); // Default score is 1
            if (randomValue < cumulativeScore) {
                strategyIterations.put(strategy, strategyIterations.getOrDefault(strategy, 0) + 1);
                return strategy;
            }
        }

        // // Default random selection strategy
        String randomStrategy = getRandomMutator();
        updateScoreAndIterations(randomStrategy);
        return randomStrategy; 
    }

    private static void updateScoreAndIterations(String strategy) {
        // Update strategy scores and number of iterations
        strategyScores.put(strategy, strategyScores.getOrDefault(strategy, 1));
        strategyIterations.put(strategy, strategyIterations.getOrDefault(strategy, 0) + 1);
    }

    public static void rewardStrategyScores(String strategy) {
        // Update strategy scores based on assessment results
        strategyScores.put(strategy, strategyScores.getOrDefault(strategy, 0) + REWARD_SCORE);
    }

    public static SeedInfo runMutator(SeedInfo seedInfo){
        mutatSeedInfo = seedInfo;
        String mutatorName = selectStrategy();
        seedInfo.setMutataionStrategy(mutatorName);
        
        // If the MutateCount is null
        if (mutatSeedInfo.getMutateCount().isEmpty()) {
            mutatSeedInfo.setMutateCount(new HashMap<>());
            mutatSeedInfo.getMutateCount().put(mutatorName, 1);
        } else {
            mutatSeedInfo.getMutateCount().put(mutatorName, mutatSeedInfo.getMutateCount().get(mutatorName) + 1);
        }

        Logger.info("Mutator: " + mutatorName);
        seedInfo.setMutatedName(mutatorName);
        String path = seedInfo.getPath();
        try {
            compilationUnit = Parser.parseFile(path);
        } catch (Exception e) {
            e.printStackTrace();
            mutatSeedInfo.setDeprecated(true);
            Logger.error("Parse file error: " + e.getMessage());
        } 

        // Run the mutator
        try {
            Class<?> mutatorClass = Class.forName("mutation.mutators." + mutatorName);
            Mutator mutatorInstance = (Mutator) mutatorClass.getDeclaredConstructor().newInstance();
            mutatorInstance.mutate(compilationUnit);
            Parser.writeBack(path, compilationUnit);
        } catch (Exception e) {
            e.printStackTrace();
            mutatSeedInfo.setDeprecated(true);
            Logger.error("Mutator error: " + e.getMessage());
        }
        return mutatSeedInfo;
    }
}
