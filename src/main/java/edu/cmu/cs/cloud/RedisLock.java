package edu.cmu.cs.cloud;

import redis.clients.jedis.Jedis;
import redis.clients.jedis.params.SetParams;

/** A class that implements a distributed lock using Redis. */
public class RedisLock {
  private Jedis jedis;

  /**
   * Constructs a RedisLock with the specified Jedis client.
   *
   * @param jedis The Jedis client to use for Redis operations.
   */
  public RedisLock(Jedis jedis) {
    this.jedis = jedis;
  }

  /**
   * Attempts to acquire a lock with the given key and time-to-live (TTL).
   *
   * <p>Note: When interacting with Redis for lock operations, please set the key exactly as the
   * `lockKey` and the value exactly as the `clientID`.
   *
   * <p>For example: lockKey="lockKey", cliendID = 1 SET lockKey 1 - valid GET lockKey - valid SET
   * lock:lockKey client:1 - invalid
   *
   * @param lockKey The key to use for the lock in Redis.
   * @param clientID A unique identifier for the client attemting to acquire the lock
   * @param ttl The time-to-live for the lock in seconds.
   * @return true if the lock was successfully acquired, false otherwise.
   */
  public boolean acquireLock(String lockKey, Long clientID, Long ttl) {
    // used to set any additional options for the redis command
    SetParams setParams = new SetParams();
    // do not change this line
    String result = jedis.set(lockKey, String.valueOf(clientID), setParams);
    // TODO: complete this function
    throw new RuntimeException("To be implemented");
  }

  /**
   * Attempts to release a previously acquired lock. This function should return true only if the
   * lock was acquired and was has been successfully released.
   *
   * <p>Note: When interacting with Redis for lock operations, please set the key exactly as the
   * `lockKey` and the value exactly as the `clientID`.
   *
   * <p>For example: lockKey="lockKey", cliendID = 1 SET lockKey 1 - valid GET lockKey - valid SET
   * lock:lockKey client:1 - invalid
   *
   * @param lockKey The key of the lock to release.
   * @param clientID A unique identifier for the client attemting to release the lock
   * @return true if the lock was successfully released, false otherwise.
   */
  public boolean releaseLock(String lockKey, Long clientID) {
    // TODO: complete this function
    throw new RuntimeException("To be implemented");
  }
}
