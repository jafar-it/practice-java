package com.deepdive.threads.core;

public class ThreadBasicsDemo {

    public static void runDemo() throws InterruptedException {
        System.out.println("\n=== STARTING CORE THREAD BEHAVIORS DEMO ===");

        // 1. Demonstrating Thread.sleep()
        Thread sleeper = new Thread(() -> {
            try {
                System.out.println("[Sleeper] Going to sleep for 1 second...");
                Thread.sleep(1000);
                System.out.println("[Sleeper] Woke up!");
            } catch (InterruptedException e) {
                System.out.println("[Sleeper] Interrupted!");
            }
        });

        // 2. Demonstrating Thread.yield()
        Thread yielder1 = new Thread(() -> {
            for (int i = 0; i < 3; i++) {
                System.out.println("[Yielder 1] Executing batch " + i);
                Thread.yield(); // Hinting to OS scheduler to pass the turn
            }
        });

        Thread yielder2 = new Thread(() -> {
            for (int i = 0; i < 3; i++) {
                System.out.println("[Yielder 2] Executing batch " + i);
            }
        });

        sleeper.start();
        yielder1.start();
        yielder2.start();

        // 3. Demonstrating thread.join()
        System.out.println("[Main] Waiting for Sleeper thread to finish completely via join()...");
        sleeper.join(); 
        System.out.println("[Main] Sleeper has joined. Moving forward.");

        yielder1.join();
        yielder2.join();
    }
}
