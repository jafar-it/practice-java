package com.deepdive.threads.locks;

public class CustomLock {
    private boolean isLocked = false;
    private Thread lockingThread = null;

    public synchronized void lock() throws InterruptedException {
        while (isLocked) {
            wait();
        }
        isLocked = true;
        lockingThread = Thread.currentThread();
    }

    public synchronized void unlock() {
        if (Thread.currentThread() != this.lockingThread) {
            throw new IllegalMonitorStateException("Calling thread does not hold the lock");
        }
        isLocked = false;
        lockingThread = null;
        notify();
    }
}
