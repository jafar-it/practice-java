package com.deepdive.threads.core;

import java.util.LinkedList;
import java.util.Queue;

public class WaitNotifyDemo {
    private static final int CAPACITY = 2;
    private final Queue<Integer> buffer = new LinkedList<>();

    public void produce() throws InterruptedException {
        int value = 0;
        while (value < 5) {
            synchronized (this) {
                while (buffer.size() == CAPACITY) {
                    System.out.println("[Producer] Buffer full. Waiting...");
                    wait(); 
                }

                System.out.println("[Producer] Produced: " + value);
                buffer.add(value++);

                notify(); 
                Thread.sleep(200);
            }
        }
    }

    public void consume() throws InterruptedException {
        int consumedCount = 0;
        while (consumedCount < 5) {
            synchronized (this) {
                while (buffer.isEmpty()) {
                    System.out.println("[Consumer] Buffer empty. Waiting...");
                    wait();
                }

                int value = buffer.poll();
                System.out.println("[Consumer] Consumed: " + value);
                consumedCount++;

                notifyAll(); 
                Thread.sleep(300);
            }
        }
    }

    public static void runDemo() throws InterruptedException {
        System.out.println("\n=== STARTING WAIT / NOTIFY DEMO ===");
        WaitNotifyDemo demo = new WaitNotifyDemo();

        Thread producerThread = new Thread(() -> {
            try { demo.produce(); } catch (InterruptedException ignored) {}
        });

        Thread consumerThread = new Thread(() -> {
            try { demo.consume(); } catch (InterruptedException ignored) {}
        });

        producerThread.start();
        consumerThread.start();

        producerThread.join();
        consumerThread.join();
    }
}
