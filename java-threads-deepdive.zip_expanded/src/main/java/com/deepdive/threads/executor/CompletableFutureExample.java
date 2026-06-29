package com.deepdive.threads.executor;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class CompletableFutureExample {

    public static void main(String[] args) throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(3);
        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
        try {
            // 1) Traditional Future: blocking get
            Future<String> future = executor.submit(() -> {
                TimeUnit.MILLISECONDS.sleep(200);
                return "result-from-future on " + Thread.currentThread().getName();
            });

            try {
                System.out.println("Future get: " + future.get());
            } catch (ExecutionException ee) {
                System.err.println("Future failed: " + ee.getCause());
            }

            // 2) CompletableFuture: non-blocking chaining and transformation
			CompletableFuture<String> cf = CompletableFuture.supplyAsync(() -> {
				try {
					TimeUnit.MILLISECONDS.sleep(200);
				} catch (InterruptedException e) {
					throw new RuntimeException(e);
				}
				return "result-from-cf on " + Thread.currentThread().getName();
			}, executor)
            .thenApplyAsync(s -> s + " -> transformed", executor)
            .exceptionally(ex -> "default-on-error: " + ex.getMessage());

            // join is like get but wraps exceptions in CompletionException; it is convenient for simple examples
            System.out.println("CompletableFuture result (joined): " + cf.join());

            // 3) Combining two independent async tasks without blocking the calling thread
            CompletableFuture<String> a = CompletableFuture.supplyAsync(() -> "A", executor);
            CompletableFuture<String> b = CompletableFuture.supplyAsync(() -> "B", executor);
            CompletableFuture<String> combined = a.thenCombineAsync(b, (x, y) -> x + "+" + y, executor);
            System.out.println("Combined: " + combined.get());

            // 4) anyOf: get the fastest result among several tasks
            CompletableFuture<String> slow = CompletableFuture.supplyAsync(() -> {
                try { TimeUnit.SECONDS.sleep(2); } catch (InterruptedException e) { throw new RuntimeException(e); }
                return "slow";
            }, executor);
            CompletableFuture<String> fast = CompletableFuture.supplyAsync(() -> "fast", executor);
            Object fastest = CompletableFuture.anyOf(slow, fast).get();
            System.out.println("anyOf fastest: " + fastest);

            // 5) Demonstrate cooperative cancellation / timeout with a scheduler (Java 8 compatible)
            CompletableFuture<String> longCf = CompletableFuture.supplyAsync(() -> {
                try {
                    for (int i = 0; i < 10; i++) {
                        TimeUnit.MILLISECONDS.sleep(200);
                        if (Thread.currentThread().isInterrupted()) throw new RuntimeException("interrupted");
                    }
                    return "long-done";
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }, executor);

            // schedule cancellation after 500ms
            scheduler.schedule(() -> {
                boolean cancelled = longCf.cancel(true);
                System.out.println("longCf cancelled by scheduler: " + cancelled);
            }, 500, TimeUnit.MILLISECONDS);

            CompletableFuture<String> fallback = longCf.handle((res, ex) -> {
                if (ex != null) return "timed-out-or-error: " + ex.getClass().getSimpleName();
                return res;
            });
            System.out.println("longCf with scheduled cancel -> " + fallback.join());

            // 6) Non-blocking composition (thenCompose)
            CompletableFuture<String> composed = CompletableFuture.supplyAsync(() -> "user-id", executor)
                    .thenComposeAsync(id -> CompletableFuture.supplyAsync(() -> "profile-of-" + id, executor), executor);
            System.out.println("Composed: " + composed.get());

            // Note summary printed to show behavioral differences
            System.out.println("\nSummary: CompletableFuture allows easy chaining, composition, combining and non-blocking orchestration compared to plain Future.");

        } finally {
            shutdownAndAwaitTermination(scheduler);
            shutdownAndAwaitTermination(executor);
        }
    }

    // Helper to shutdown an executor service cleanly
    private static void shutdownAndAwaitTermination(ExecutorService pool) {
        pool.shutdown(); // Disable new tasks from being submitted
        try {
            if (!pool.awaitTermination(1, TimeUnit.SECONDS)) {
                pool.shutdownNow();
                if (!pool.awaitTermination(1, TimeUnit.SECONDS)) {
                    System.err.println("Pool did not terminate");
                }
            }
        } catch (InterruptedException ie) {
            pool.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
