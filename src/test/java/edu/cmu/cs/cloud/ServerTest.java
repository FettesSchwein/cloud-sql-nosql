package edu.cmu.cs.cloud;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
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
class ServerTest {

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
  void reserveEmptyResourceSuccess() {
    // Test: Reserves an unoccupied resource.

    Jedis jedis = jedisPool.getResource();
    Server server = new Server(jedis);
    jedis.flushAll();
    assertTrue(server.reserve("resource1", 1L));
  }

  @Test
  void reserveOwnedResourceRejected() {
    // Test: Rejects a reservation for a resource already reserved by the same
    // client.

    throw new RuntimeException("add test cases on your own");
  }

  @Test
  void checkoutOwnedResourceSuccess() {
    // Test: Checks out a resource that the same client reserves.

    throw new RuntimeException("add test cases on your own");
  }

  @Test
  void checkoutEmptyResourceRejected() {
    // Test: Rejects a checkout attempt for a resource that has not been reserved.

    throw new RuntimeException("add test cases on your own");
  }

  @Test
  void checkoutUnownedResourceRejected() {
    // Test: Rejects a checkout attempt for a resource reserved by another client.

    throw new RuntimeException("add test cases on your own");
  }

  @Test
  void reserveCheckoutReserveSameResourceSuccess() {
    // Test: Reserves, checks out, and reserves the same resource by the same
    // client.

    throw new RuntimeException("add test cases on your own");
  }

  @Test
  void reserveAndCheckoutMultipleResourcesSuccess() {
    // Test: Reserves and checks out multiple resources with different clients.

    throw new RuntimeException("add test cases on your own");
  }
}
