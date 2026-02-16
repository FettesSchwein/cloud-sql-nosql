package edu.cmu.cs.cloud;

import redis.clients.jedis.Jedis;

/** A server class that manages resource reservation and checkout using Redis. */
public class Server {
  private Jedis jedis;
  private RedisLock lock;

  /**
   * Constructs a Server with the specified Jedis client.
   *
   * @param jedis The Jedis client to use for Redis operations.
   */
  public Server(Jedis jedis) {
    this.jedis = jedis;
    this.lock = new RedisLock(jedis);
  }

  /**
   * Attempts to reserve a resource for a user. This function should return true if and only if the
   * resource was available for reservation. If the function is unable to complete a reservation, it
   * should return immediatly.
   *
   * <p>Note: When interacting with Redis for resource operations, please set the key exactly as
   * "resource:<resourceID>" and the value exactly as the `clientID`.
   *
   * <p>For example: resourceID="resource1", cliendID = 1 SET resource:resource1 1 - valid GET
   * resource:resource1 - valid SET resource1 1 - invalid
   *
   * <p>You'll need to use your implementation in {@link RedisLock} class to handle concurrency
   * issues and avoid double-reservation. You may choose appropriate parameters based on your
   * understanding.
   *
   * @param resourceID The ID of the resource to reserve.
   * @param clientID The ID of the user attempting to reserve the resource.
   * @return true if the reservation was successful, false otherwise.
   */
  public boolean reserve(String resourceID, Long clientID) {
    // TODO: complete this function
    throw new RuntimeException("To be implemented");
  }

  /**
   * Attempts to checkout (release) a resource for a user.
   *
   * <p>Note: When interacting with Redis for resource operations, please set the key exactly as
   * "resource:<resourceID>" and the value exactly as the `clientID`.
   *
   * <p>For example: resourceID="resource1", cliendID = 1 SET resource:resource1 1 - valid GET
   * resource:resource1 - valid SET resource1 1 - invalid
   *
   * <p>You'll need to use your implementation in {@link RedisLock} class to handle concurrency
   * issues and avoid double-reservation. You may choose appropriate parameters based on your
   * understanding.
   *
   * @param resourceID The ID of the resource to checkout.
   * @param clientID The ID of the user attempting to checkout the resource.
   * @return true if the checkout was successful, false otherwise.
   */
  public boolean checkout(String resourceID, Long clientID) {
    // TODO: complete this function
    throw new RuntimeException("To be implemented");
  }
}
