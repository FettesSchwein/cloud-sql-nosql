package edu.cmu.cs.cloud;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.apache.commons.pool2.impl.GenericObjectPoolConfig;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import redis.clients.jedis.DefaultJedisClientConfig;
import redis.clients.jedis.HostAndPort;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;

/**
 * Usage: mvn test
 *
 * <p>You should pass all the provided test cases before you make any submission.
 *
 * <p>Feel free to add more test cases.
 */
class RedisLockTest {

  private static JedisPool jedisPool;

  /**
   * Sets up the test environment before running any tests. Initializes the JedisPool with
   * configuration from a YAML file.
   *
   * @throws IOException if there's an error reading the configuration file
   */
  @BeforeAll
  static void setUp() throws IOException {
    GenericObjectPoolConfig<Jedis> poolConfig = new GenericObjectPoolConfig<>();
    poolConfig.setMaxTotal(50);

    Config config = new Config();

    jedisPool =
        new JedisPool(
            poolConfig,
            new HostAndPort(config.getHostName(), 6380),
            DefaultJedisClientConfig.builder().password(config.getKey()).ssl(true).build());
  }

  @Test
  void acquireLockSuccess() {
    // Test: Acquires a lock with a valid key, client ID, and expiration time.

    Jedis jedis = jedisPool.getResource();
    RedisLock redisLock = new RedisLock(jedis);
    jedis.flushAll();
    boolean b = redisLock.acquireLock("lockKey", 1L, 1000L);
    assertTrue(b);
  }

  @Test
  void acquireLockMultipleSuccess() {
    // Test: Acquires multiple locks with different keys.

    Jedis jedis = jedisPool.getResource();
    RedisLock redisLock = new RedisLock(jedis);
    jedis.flushAll();

    assertTrue(redisLock.acquireLock("lockKey", 1L, 1000L));

    assertTrue(redisLock.acquireLock("lockKey2", 1L, 1000L));

    assertTrue(redisLock.acquireLock("lockKey3", 1L, 1000L));
  }

  @Test
  void acquireSameLockRejected() {
    // Test: Rejects repeated attempts to acquire the same lock.

    throw new RuntimeException("add test cases on your own");
  }

  @Test
  void acquireSameLockMultipleRejected() {
    // Test: Rejects multiple attempts to acquire already-held locks.

    throw new RuntimeException("add test cases on your own");
  }

  @Test
  void acquireOthersLockRejected() {
    // Test: Rejects attempts to acquire a lock owned by another client.

    throw new RuntimeException("add test cases on your own");
  }

  @Test
  void releaseLockSuccess() {
    // Test: Releases a lock that was acquired by the same client.

    throw new RuntimeException("add test cases on your own");
  }

  @Test
  void releaseUnaquiredLockRejected() {
    // Test: Rejects release of a lock that was never acquired.

    throw new RuntimeException("add test cases on your own");
  }

  @Test
  void releaseOthersLockRejected() {
    // Test: Rejects release of a lock owned by another client.

    throw new RuntimeException("add test cases on your own");
  }

  @Test
  void acquireReleaseAcquireSameLockSuccess() {
    // Test: A client acquires, releases, and reacquires the same lock.

    throw new RuntimeException("add test cases on your own");
  }

  @Test
  void acquireReleaseAcquireOthersLockSuccess() {
    // Test: A client acquires and releases a lock, and another client acquires the
    // same lock.

    throw new RuntimeException("add test cases on your own");
  }

  @Test
  void acquireSameLockAfterExpirationSuccess() {
    // Test: Re-acquires a lock after its expiration.

    throw new RuntimeException("add test cases on your own");
  }

  @Test
  void releaseSameLockAfterExpirationRejected() {
    // Test: Rejects release of a lock after its expiration.

    throw new RuntimeException("add test cases on your own");
  }

  @Test
  void testConcurrentLockAcquisition() throws InterruptedException {
    // Test: Concurrent threads attempting to acquire the same lock simultaneously.
    // Only one thread should successfully acquire the lock.

    for (int iter = 0; iter < 20; ++iter) { // Repeat test to expose concurrency issues
      ExecutorService executor = Executors.newFixedThreadPool(20);
      AtomicInteger lockCounter = new AtomicInteger(0);

      try (Jedis jedis = jedisPool.getResource()) {
        jedis.flushAll();
      }

      List<Callable<Boolean>> callableTasks = new ArrayList<>();
      Callable<Boolean> callableTask =
          () -> {
            try (Jedis jedis = jedisPool.getResource()) {
              RedisLock redisLock = new RedisLock(jedis);
              if (redisLock.acquireLock("lockKey", 1L, 1000L)) {
                // Simulate work while holding the lock
                Thread.sleep(100);
                lockCounter.incrementAndGet();
                return true;
              }
              return false;
            }
          };
      for (int i = 0; i < 20; i++) {
        callableTasks.add(callableTask);
      }

      List<Future<Boolean>> futures = executor.invokeAll(callableTasks);
      executor.shutdown();
      boolean finished = executor.awaitTermination(10, TimeUnit.SECONDS);
      if (!finished) {
        fail();
      }

      int count = 0;
      for (Object b :
          futures.stream()
              .map(
                  f -> {
                    try {
                      Boolean b = f.get(1, TimeUnit.SECONDS);
                      return b;
                    } catch (Exception e) {
                      return true;
                    }
                  })
              .toArray()) {
        if ((Boolean) b) {
          count++;
        }
      }

      assertEquals(1, count);
      assertEquals(1, lockCounter.get());
    }
  }

  @Test
  void testConcurrentLockRelease() throws InterruptedException {
    // Test: Concurrent threads attempting to release the same lock simultaneously.
    // Only one thread should successfully release the lock.

    for (int iter = 0; iter < 20; ++iter) { // Repeat test to expose concurrency issues
      ExecutorService executor = Executors.newFixedThreadPool(20);
      AtomicInteger lockCounter = new AtomicInteger(0);

      try (Jedis jedis = jedisPool.getResource()) {
        jedis.flushAll();
      }

      List<Callable<Boolean>> callableTasks = new ArrayList<>();
      Callable<Boolean> callableTask =
          () -> {
            try (Jedis jedis = jedisPool.getResource()) {
              RedisLock redisLock = new RedisLock(jedis);
              boolean resp = redisLock.releaseLock("lockKey", 1L);
              if (resp) {
                lockCounter.incrementAndGet();
                return true;
              }
              return false;
            }
          };
      for (int i = 0; i < 20; i++) {
        callableTasks.add(callableTask);
      }

      try (Jedis jedis = jedisPool.getResource()) {
        RedisLock redisLock0 = new RedisLock(jedis);
        assertTrue(redisLock0.acquireLock("lockKey", 1L, 1000L));
      }

      executor.invokeAll(callableTasks);
      executor.shutdown();
      boolean finished = executor.awaitTermination(10, TimeUnit.SECONDS);
      if (!finished) {
        fail();
      }

      assertEquals(1, lockCounter.get());
    }
  }

  @Test
  void testConcurrentLockAcquisitionAndReleaseAtomicity() throws InterruptedException {
    // Test: Concurrent threads from two clients attempting to acquire and release
    // the same lock simultaneously.
    //
    // At the beginning, Client 1 owns a lock.
    // Threads from Client 1: Attempts to release the lock.
    // Threads from Client 2: Attempts to acquire the lock.
    //
    // Only one thread from Client 1 should successfully release the lock owned by
    // Client 1 for 1 time. A lock held by Client 2 cannot be released by Client 1.
    //
    // Hint: to pass this test case, you may want to use Redis Transactions to
    // ensure atomicity of releaseLock(). Refer to writeup for more hints and
    // resources for you to look at.

    for (int iter = 0; iter < 100; ++iter) { // Repeat test to expose concurrency issues
      ExecutorService executor = Executors.newFixedThreadPool(40);
      AtomicInteger lockCounterAcquire = new AtomicInteger(0);
      AtomicInteger lockCounterRelease = new AtomicInteger(0);

      try (Jedis jedis = jedisPool.getResource()) {
        jedis.flushAll();
      }

      List<Callable<Boolean>> callableTasks = new ArrayList<>();
      Callable<Boolean> callableTaskAcquire =
          () -> {
            try (Jedis jedis = jedisPool.getResource()) {
              RedisLock redisLock = new RedisLock(jedis);
              if (redisLock.acquireLock("lockKey", 2L, 1000L)) {
                // Simulate work while holding the lock
                Thread.sleep(100);
                lockCounterAcquire.incrementAndGet();
                return true;
              }
              return false;
            }
          };
      Callable<Boolean> callableTaskRelease =
          () -> {
            try (Jedis jedis = jedisPool.getResource()) {
              RedisLock redisLock = new RedisLock(jedis);
              boolean resp = redisLock.releaseLock("lockKey", 1L);
              if (resp) {
                lockCounterRelease.incrementAndGet();
                return true;
              }
              return false;
            }
          };
      for (int i = 0; i < 20; i++) {
        callableTasks.add(callableTaskAcquire);
        callableTasks.add(callableTaskRelease);
      }
      Collections.shuffle(callableTasks);

      try (Jedis jedis = jedisPool.getResource()) {
        RedisLock redisLock0 = new RedisLock(jedis);
        assertTrue(redisLock0.acquireLock("lockKey", 1L, 1000L));
      }

      executor.invokeAll(callableTasks);
      executor.shutdown();
      boolean finished = executor.awaitTermination(10, TimeUnit.SECONDS);
      if (!finished) {
        fail();
      }

      assertEquals(1, lockCounterRelease.get());
    }
  }
}
