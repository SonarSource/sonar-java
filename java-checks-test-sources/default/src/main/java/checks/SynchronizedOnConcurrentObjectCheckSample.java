package checks;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Future;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

class SynchronizedOnConcurrentObjectCheckSample {

  private final ReentrantLock reentrantLock = new ReentrantLock();
  private final ReentrantReadWriteLock rwLock = new ReentrantReadWriteLock();
  private final Lock lock = new ReentrantLock();
  private final Semaphore semaphore = new Semaphore(1);
  private final CountDownLatch latch = new CountDownLatch(1);
  private final CyclicBarrier barrier = new CyclicBarrier(2);
  private final BlockingQueue<String> blockingQueue = new ArrayBlockingQueue<>(10);
  private final ArrayBlockingQueue<String> arrayBlockingQueue = new ArrayBlockingQueue<>(10);
  private final LinkedBlockingQueue<String> linkedBlockingQueue = new LinkedBlockingQueue<>();
  private final AtomicBoolean atomicBoolean = new AtomicBoolean();
  private final AtomicInteger atomicInteger = new AtomicInteger();
  private final CustomLock customLock = new CustomLock();
  private final CustomLockImpl customLockImpl = new CustomLockImpl();

  private final Object objectLock = new Object();
  private final ConcurrentHashMap<String, String> concurrentMap = new ConcurrentHashMap<>();
  private Future<?> future;

  void noncompliant() {
    synchronized (reentrantLock) {

    }

    synchronized (lock) {

    }

    synchronized (rwLock) {

    }

    synchronized (semaphore) {

    }

    synchronized (latch) {

    }

    synchronized (barrier) {

    }

    synchronized (blockingQueue) {

    }

    synchronized (arrayBlockingQueue) {

    }

    synchronized (linkedBlockingQueue) {

    }

    synchronized (atomicBoolean) {

    }

    synchronized (atomicInteger) {

    }

    synchronized (customLock) {

    }

    synchronized (customLockImpl) {

    }
  }

  void compliant() {
    synchronized (objectLock) {
    }

    synchronized (concurrentMap) {
    }

    synchronized (future) {
    }

    reentrantLock.lock();
    try {
    } finally {
      reentrantLock.unlock();
    }

    rwLock.writeLock().lock();
    try {
    } finally {
      rwLock.writeLock().unlock();
    }
  }

  void example() {
    var lock2 = new ReentrantLock();
    synchronized (lock2) {
    }
  }

  static class CustomLock extends ReentrantLock {
  }

  // Custom Lock implementation outside java.util.concurrent.locks — caught via isSubtypeOf(Lock)
  static class CustomLockImpl implements Lock {
    @Override public void lock() {}
    @Override public void lockInterruptibly() throws InterruptedException {}
    @Override public boolean tryLock() { return false; }
    @Override public boolean tryLock(long time, TimeUnit unit) throws InterruptedException { return false; }
    @Override public void unlock() {}
    @Override public Condition newCondition() { return null; }
  }
}
