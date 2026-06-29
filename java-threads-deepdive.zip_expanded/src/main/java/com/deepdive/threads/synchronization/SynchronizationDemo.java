package com.deepdive.threads.synchronization;

public class SynchronizationDemo {

    private int instanceCounter = 0;
    private static int classCounter = 0;
    private final Object customLockObject = new Object();

    public synchronized void incrementInstanceSynchronizedMethod() {
        instanceCounter++;
    }

    public static synchronized void incrementClassSynchronizedMethod() {
        classCounter++;
    }

    public void incrementWithBlockLock() {
        synchronized (customLockObject) {
            instanceCounter++;
        }
    }

    public static void runDemo() throws InterruptedException {
        System.out.println("\n=== STARTING SYNCHRONIZATION DEMO ===");
        SynchronizationDemo demo = new SynchronizationDemo();

        Runnable task = () -> {
            for (int i = 0; i < 1000; i++) {
                demo.incrementInstanceSynchronizedMethod();
                demo.incrementWithBlockLock();
                incrementClassSynchronizedMethod();
            }
        };

        Thread t1 = new Thread(task);
        Thread t2 = new Thread(task);

        t1.start(); t2.start();
        t1.join(); t2.join();

        System.out.println("Final Instance Counter (Target 2000): " + demo.instanceCounter);
        System.out.println("Final Class Counter (Target 2000): " + classCounter);
    }
}
