package com.deepdive.threads.locks;

import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class LockDeepDiveDemo {

    private final Object intrinsicLock = new Object();
    private final Lock extrinsicLock = new ReentrantLock();
    private final CustomLock customLock = new CustomLock();
    private int counter = 0;

    public void useIntrinsicLock() {
        synchronized (intrinsicLock) {
            counter++;
        }
    }

    public void useExtrinsicLock() {
        extrinsicLock.lock();
        try {
            counter++;
        } finally {
            extrinsicLock.unlock();
        }
    }

    public void useCustomLock() throws InterruptedException {
        customLock.lock();
        try {
            counter++;
        } finally {
            customLock.unlock();
        }
    }

    public static void runDemo() throws InterruptedException {
        System.out.println("\n=== STARTING INTRINSIC vs EXTRINSIC vs CUSTOM LOCK DEMO ===");
        LockDeepDiveDemo demo = new LockDeepDiveDemo();

        Thread t1 = new Thread(() -> {
            try {
                for(int i=0; i<500; i++) {
                    demo.useIntrinsicLock();
                    demo.useExtrinsicLock();
                    demo.useCustomLock();
                }
            } catch (InterruptedException ignored) {}
        });

        Thread t2 = new Thread(() -> {
            try {
                for(int i=0; i<500; i++) {
                    demo.useIntrinsicLock();
                    demo.useExtrinsicLock();
                    demo.useCustomLock();
                }
            } catch (InterruptedException ignored) {}
        });

        t1.start(); t2.start();
        t1.join(); t2.join();

        System.out.println("Combined Execution Total Counter (Target 3000): " + demo.counter);
    }
}
