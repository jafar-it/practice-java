package com.deepdive.threads.executor;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class ExecutorFrameworkExample {

    public static void main(String[] args) throws Exception {
        // Fixed thread pool example
        ExecutorService executor = Executors.newFixedThreadPool(3);
        try {
            // Submit a Runnable
            Future<?> runnableFuture = executor.submit(() -> {
                System.out.println("Runnable task running on " + Thread.currentThread().getName());
            });
            // wait for runnable to complete
            runnableFuture.get();

            // Submit a Callable
            Future<String> callableFuture = executor.submit(() -> {
                TimeUnit.MILLISECONDS.sleep(200);
                return "Callable result from " + Thread.currentThread().getName();
            });
            System.out.println(callableFuture.get());

            // invokeAll: execute a collection of Callables and wait for all to complete
            List<Callable<String>> callables = Arrays.asList(
                    () -> {
                        TimeUnit.MILLISECONDS.sleep(100);
                        return "callable-1 on " + Thread.currentThread().getName();
                    },
                    () -> "callable-2 on " + Thread.currentThread().getName(),
                    () -> "callable-3 on " + Thread.currentThread().getName()
            );

            List<Future<String>> results = executor.invokeAll(callables);
            for (Future<String> f : results) {
                System.out.println("invokeAll result: " + f.get());
            }

            // invokeAny: returns result of one completed Callable (the first to finish)
            String fastest = executor.invokeAny(callables);
            System.out.println("invokeAny result: " + fastest);

            // --- Exception handling scenarios ---

            // 1) Runnable that throws - submit returns a Future which will complete exceptionally
            Future<?> badRunnable = executor.submit(() -> {
                throw new RuntimeException("boom from runnable");
            });
            try {
                badRunnable.get(); // will throw ExecutionException wrapping the RuntimeException
            } catch (ExecutionException ee) {
                System.err.println("Caught ExecutionException from runnable: " + ee.getCause());
            }

            // 2) Callable that throws - demonstrate catching the underlying cause
            Future<String> badCallable = executor.submit(() -> {
                throw new IllegalStateException("callable failed");
            });
            try {
                System.out.println(badCallable.get());
            } catch (ExecutionException ee) {
                System.err.println("Caught ExecutionException from callable: " + ee.getCause());
            }

            // 3) Using execute() with a thread factory that sets an UncaughtExceptionHandler
            ThreadFactory tf = new ThreadFactory() {
                private final AtomicInteger idx = new AtomicInteger(1);

                @Override
                public Thread newThread(Runnable r) {
                    Thread t = new Thread(r, "custom-pool-" + idx.getAndIncrement());
                    t.setUncaughtExceptionHandler((thread, ex) ->
                            System.err.println("Uncaught in " + thread.getName() + ": " + ex));
                    return t;
                }
            };

            ExecutorService execWithHandler = Executors.newFixedThreadPool(1, tf);
            try {
                // execute does not return a Future; exception will be handled by UncaughtExceptionHandler
                execWithHandler.execute(() -> {
                    throw new RuntimeException("uncaught from execute");
                });
                // give the thread a moment to run the task
                TimeUnit.MILLISECONDS.sleep(100);
            } finally {
                shutdownAndAwaitTermination(execWithHandler);
            }

            // 4) Future.get with timeout - demonstrate TimeoutException
            Future<String> slow = executor.submit(() -> {
                TimeUnit.SECONDS.sleep(2);
                return "slow result";
            });
            try {
                // wait only 100ms - will timeout
                System.out.println(slow.get(100, TimeUnit.MILLISECONDS));
            } catch (TimeoutException te) {
                System.err.println("Task timed out: " + te);
                // option: cancel the task
                slow.cancel(true);
            }

            // 5) Safe wrapper for Callables that returns a default on exception
            Callable<String> risky = () -> {
                throw new RuntimeException("risky failure");
            };
            Callable<String> safe = safeCallable(risky, "default-on-error");
            Future<String> safeFuture = executor.submit(safe);
            System.out.println("safe callable result: " + safeFuture.get());

        } finally {
            shutdownAndAwaitTermination(executor);
        }

        // Scheduled executor example
        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
        try {
            ScheduledFuture<?> scheduled = scheduler.schedule(() ->
                    System.out.println("Scheduled task executed on " + Thread.currentThread().getName()),
                    500, TimeUnit.MILLISECONDS);
            // wait for scheduled task
            scheduled.get();
        } finally {
            shutdownAndAwaitTermination(scheduler);
        }
    }

    // Helper to shutdown an executor service cleanly
    private static void shutdownAndAwaitTermination(ExecutorService pool) {
        pool.shutdown(); // Disable new tasks from being submitted
        try {
            // Wait a while for existing tasks to terminate
            if (!pool.awaitTermination(1, TimeUnit.SECONDS)) {
                pool.shutdownNow(); // Cancel currently executing tasks
                // Wait a while for tasks to respond to being cancelled
                if (!pool.awaitTermination(1, TimeUnit.SECONDS)) {
                    System.err.println("Pool did not terminate");
                }
            }
        } catch (InterruptedException ie) {
            // (Re-)Cancel if current thread also interrupted
            pool.shutdownNow();
            // Preserve interrupt status
            Thread.currentThread().interrupt();
        }
    }

    // Returns a Callable that wraps the original and returns defaultValue if an exception occurs
    private static <T> Callable<T> safeCallable(Callable<T> original, T defaultValue) {
        return () -> {
            try {
                return original.call();
            } catch (Exception e) {
                System.err.println("Callable failed, returning default: " + e);
                return defaultValue;
            }
        };
    }
}