package com.deepdive.threads.executor;

import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Small adapter that lets you submit tasks and get CompletableFuture results.
 * It delegates execution to a provided ExecutorService.
 */
public class CompletableExecutor {

    private final ExecutorService delegate;

    public CompletableExecutor(ExecutorService delegate) {
        this.delegate = delegate;
    }

    // Convenience factory
    public static CompletableExecutor newFixedThreadPool(int nThreads) {
        return new CompletableExecutor(Executors.newFixedThreadPool(nThreads));
    }

    public <T> CompletableFuture<T> submit(Callable<T> task) {
        CompletableFuture<T> cf = new CompletableFuture<>();
        delegate.submit(() -> {
            try {
                T result = task.call();
                cf.complete(result);
            } catch (Throwable ex) {
                cf.completeExceptionally(ex);
            }
        });
        return cf;
    }

    public CompletableFuture<Void> submit(Runnable task) {
        return submit(() -> {
            task.run();
            return null;
        });
    }

    public <T> CompletableFuture<T> submit(Runnable task, T result) {
        return submit(() -> {
            task.run();
            return result;
        });
    }

    // Delegate lifecycle methods (useful for graceful shutdown)
    public void shutdown() {
        delegate.shutdown();
    }

    public List<Runnable> shutdownNow() {
        return delegate.shutdownNow();
    }

    public boolean isShutdown() {
        return delegate.isShutdown();
    }

    public boolean isTerminated() {
        return delegate.isTerminated();
    }

    public boolean awaitTermination(long timeout, TimeUnit unit) throws InterruptedException {
        return delegate.awaitTermination(timeout, unit);
    }

    // If you need the original ExecutorService for advanced operations
    public ExecutorService unwrap() {
        return delegate;
    }

    @Override
    public String toString() {
        return "CompletableExecutor{" + delegate + '}';
    }
}
