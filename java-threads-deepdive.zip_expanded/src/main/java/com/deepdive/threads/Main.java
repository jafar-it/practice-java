package com.deepdive.threads;

import com.deepdive.threads.core.ThreadBasicsDemo;
import com.deepdive.threads.core.WaitNotifyDemo;
import com.deepdive.threads.synchronization.SynchronizationDemo;
import com.deepdive.threads.synchronization.VolatileDemo;
import com.deepdive.threads.locks.LockDeepDiveDemo;
import com.deepdive.threads.simulation.WaterDripSimulation;
import com.deepdive.threads.simulation.RoundRobinSchedulerSimulation;

public class Main {
    public static void main(String[] args) {
        System.out.println("==================================================");
        System.out.println("   STARTING JAVA THREADING IN-DEPTH STUDY SUITE   ");
        System.out.println("==================================================");

        try {
            ThreadBasicsDemo.runDemo();
            WaitNotifyDemo.runDemo();
            SynchronizationDemo.runDemo();
            new VolatileDemo().runDemoInstance();
            LockDeepDiveDemo.runDemo();
            WaterDripSimulation.runDemo();
            RoundRobinSchedulerSimulation.runDemo();

            System.out.println("\n==================================================");
            System.out.println("       ALL THREAD DEMONSTRATIONS COMPLETED        ");
            System.out.println("==================================================");

        } catch (InterruptedException e) {
            System.err.println("Execution suite violently interrupted: " + e.getMessage());
            Thread.currentThread().interrupt();
        }
    }
}
