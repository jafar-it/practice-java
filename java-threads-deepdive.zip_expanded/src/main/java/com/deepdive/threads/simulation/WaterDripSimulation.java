package com.deepdive.threads.simulation;

public class WaterDripSimulation {

    public static void runDemo() throws InterruptedException {
        System.out.println("\n=== STARTING WATER DRIP SIMULATION ===");
        
        Thread dripThread = new Thread(() -> {
            int drips = 0;
            while (drips < 4) {
                try {
                    System.out.println("... DRIP ...");
                    drips++;
                    Thread.sleep(400);
                } catch (InterruptedException e) {
                    System.out.println("Drip interrupted.");
                    break;
                }
            }
            System.out.println("The tap was tightly closed.");
        });

        dripThread.start();
        dripThread.join();
    }
}
