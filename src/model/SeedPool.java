package model;

import java.util.PriorityQueue;

public class SeedPool {
    private static SeedPool instance;
    private PriorityQueue<SeedInfo> seedQueue; // Store all the seeds

    private SeedPool(){
        seedQueue = new PriorityQueue<>((s1, s2) -> Double.compare(s2.computeFitness(), s1.computeFitness()));
    }

    public static SeedPool getInstance(){
        if(instance == null) {
            instance = new SeedPool();
        }
        return instance;
    }

    public SeedInfo getOptimalSeed(){
        return seedQueue.peek();
    }

    public SeedInfo getPoll(){
        return seedQueue.poll();
    }

    public void addSeed(SeedInfo seed){
        seedQueue.add(seed);
    }

    public void removeSeed(SeedInfo seed){
        seedQueue.remove(seed);
    }

    public int getSize(){
        return seedQueue.size();
    }

}
