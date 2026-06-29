package com.deepdive.threads.executor;

import java.util.Random;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

/**
 * Example that shows a producer (reads from a supplier) that enqueues Callable tasks
 * into a BlockingQueue and a pool of worker threads (backed by an ExecutorService)
 * that continuously take Callables from the queue and execute them. A downstream
 * service with observable latency is simulated.
 */
public class QueueProcessorExample {

    // A simple blocking supplier: external data producers call supply(T) which blocks until
    // a consumer calls get() to take the value. This models "I will get data from a supplier
    // and then release it so the supplier can wait for next data" semantics.
    static class BlockingSupplier<T> implements Supplier<T> {
        private final SynchronousQueue<T> handoff = new SynchronousQueue<>();

        // Called by external data source to provide a value. This will block until get() takes it.
        public void supply(T t) throws InterruptedException {
            handoff.put(t);
        }

        // Called by the internal producer thread to retrieve the value. This unblocks the supplier.
        @Override
        public T get() {
            try {
                return handoff.take();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException("Interrupted while waiting for supplier data", e);
            }
        }
    }

    // Simulated downstream service with variable latency.
    static class DownstreamService {
        private final Random rnd = new Random();
        public String send(String data) {
            try {
                // simulate variable latency between 100ms and 800ms
                TimeUnit.MILLISECONDS.sleep(100 + rnd.nextInt(700));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return "interrupted-processing-" + data;
            }
            return "ack:" + data + "@" + Thread.currentThread().getName();
        }
    }

    // Worker runnable that continuously takes a Callable from the task queue and executes it.
    static class QueueWorker implements Runnable {
        private final BlockingQueue<Callable<?>> taskQueue;
        private final AtomicBoolean running;
        private final AtomicInteger processedCount;

        QueueWorker(BlockingQueue<Callable<?>> taskQueue, AtomicBoolean running, AtomicInteger processedCount) {
            this.taskQueue = taskQueue;
            this.running = running;
            this.processedCount = processedCount;
        }

        @Override
        public void run() {
            try {
                while (running.get() || !taskQueue.isEmpty()) {
                    Callable<?> task = taskQueue.poll(200, TimeUnit.MILLISECONDS);
                    if (task == null) continue;
                    try {
                        Object result = task.call();
                        int c = processedCount.incrementAndGet();
                        System.out.println("[worker] result=" + result + " (total processed=" + c + ")");
                    } catch (Exception e) {
                        System.err.println("[worker] task failed: " + e.getMessage());
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            System.out.println("[worker] exiting " + Thread.currentThread().getName());
        }
    }

    public static void main(String[] args) throws Exception {
        final BlockingSupplier<String> supplier = new BlockingSupplier<>(); 
        final DownstreamService downstream = new DownstreamService();
        final BlockingQueue<Callable<?>> taskQueue = new LinkedBlockingQueue<>();

        // Executor that runs the long lived worker runnables (they poll the taskQueue and execute tasks)
        final int workerThreads = 4;
        ExecutorService workers = Executors.newFixedThreadPool(workerThreads);
        AtomicBoolean running = new AtomicBoolean(true);
        AtomicInteger processedCount = new AtomicInteger(0);

        // start worker runnables
        for (int i = 0; i < workerThreads; i++) {
            workers.submit(new QueueWorker(taskQueue, running, processedCount));
        }

        // Producer: takes data from the supplier and enqueues a Callable that sends it to downstream
        Thread producer = new Thread(() -> {
            int produced = 0;
            try {
                while (!Thread.currentThread().isInterrupted()) {
                    String data = supplier.get(); // blocks until an external source supplies data
                    final String payload = data;
                    // create a callable task that will be executed by worker threads
                    Callable<String> task = () -> downstream.send(payload);

                    // enqueue the task (blocks if the queue is full)
                    boolean offered = taskQueue.offer(task, 500, TimeUnit.MILLISECONDS);
                    if (!offered) {
                        System.err.println("[producer] failed to enqueue task for " + payload);
                    } else {
                        produced++;
                        System.out.println("[producer] enqueued: " + payload + " (total produced=" + produced + ")");
                    }
                    // loop and wait for next supplier data (supplier was unblocked by get())
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            System.out.println("[producer] exiting");
        }, "producer-thread");

        producer.start();

        // External data source: continuously supplies data to the BlockingSupplier.
        Thread externalDataSource = new Thread(() -> {
            int counter = 0;
            Random r = new Random();
            try {
                while (!Thread.currentThread().isInterrupted()) {
                    String next = "item-" + (++counter);
                    System.out.println("[external] supplying: " + next);
                    // supply blocks until the producer has called get() and taken the value
                    supplier.supply(next);

                    // simulate variable interval between produced data items (50ms to 400ms)
                    TimeUnit.MILLISECONDS.sleep(50 + r.nextInt(350));
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            System.out.println("[external] exiting");
        }, "external-supplier");

        externalDataSource.start();

        // Let the example run for a while
        TimeUnit.SECONDS.sleep(10);

        // shutdown sequence
        System.out.println("[main] initiating shutdown...");
        externalDataSource.interrupt();
        externalDataSource.join(1000);

        // interrupt producer so it stops waiting for supplier data
        producer.interrupt();
        producer.join(1000);

        // allow workers to finish queued tasks
        running.set(false);
        workers.shutdown();
        if (!workers.awaitTermination(5, TimeUnit.SECONDS)) {
            workers.shutdownNow();
        }

        System.out.println("[main] shutdown complete. processed=" + processedCount.get());
    }
}
