package com.deepdive.threads.simulation;

public class RoundRobinSchedulerSimulation {
    private final int totalThreads;
    private volatile int currentTurn = 0;

    public RoundRobinSchedulerSimulation(int totalThreads) {
        this.totalThreads = totalThreads;
    }

    public void executeTask(int threadId) {
        for (int i = 1; i <= 3; i++) {
            synchronized (this) {
                while (currentTurn != threadId) {
                    try {
                        wait();
                    } catch (InterruptedException ignored) {}
                }

                System.out.printf("[Scheduler] Thread-%d running slice step %d\n", threadId, i);
                currentTurn = (currentTurn + 1) % totalThreads;
                notifyAll();
            }
            try { Thread.sleep(50); } catch (InterruptedException ignored) {}
        }
    }

    public static void runDemo() throws InterruptedException {
        System.out.println("\n=== STARTING ROUND-ROBIN SCHEDULER SIMULATION ===");
        int totalWorkers = 3;
        RoundRobinSchedulerSimulation scheduler = new RoundRobinSchedulerSimulation(totalWorkers);

        Thread[] workers = new Thread[totalWorkers];
        for (int i = 0; i < totalWorkers; i++) {
            final int id = i;
            workers[i] = new Thread(() -> scheduler.executeTask(id));
        }

        for (Thread worker : workers) {
            worker.start();
        }

        for (Thread worker : workers) {
            worker.join();
        }
    }
}
