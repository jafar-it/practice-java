package com.deepdive.threads.synchronization;

public class VolatileDemo {
    private volatile boolean keepRunning = true;

    public void runDemoInstance() throws InterruptedException {
        System.out.println("\n=== STARTING VOLATILE VARIABLE DEMO ===");
        
        Thread worker = new Thread(() -> {
            long count = 0;
            while (keepRunning) {
                count++;
            }
            System.out.println("[Worker] Terminated safely. Loops computed: " + count);
        });

        worker.start();
        Thread.sleep(500);
        
        System.out.println("[Main] Setting keepRunning flag to false...");
        keepRunning = false;
        worker.join();
    }
}
