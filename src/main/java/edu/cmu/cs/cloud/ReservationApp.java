package edu.cmu.cs.cloud;

import java.io.IOException;
import redis.clients.jedis.DefaultJedisClientConfig;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.Transaction;
import redis.clients.jedis.params.SetParams;

/**
 * Demo code of how to use Jedis
 *
 * <p>to run the code: mvn exec:java -Dexec.mainClass=edu.cmu.cs.cloud.ReservationApp remember to
 * set up Azure Cache Parameters as environment variable
 */
public class ReservationApp {

  public static void main(String[] args) throws IOException {
    Config config = new Config();

    // Connect to Redis server running on Azure and secure port 6380
    Jedis jedis =
        new Jedis(
            config.getHostName(),
            6380,
            DefaultJedisClientConfig.builder().password(config.getKey()).ssl(true).build());

    simpleReservation(jedis);

    watchedReservation(jedis);
  }

  private static void simpleReservation(Jedis jedis) {
    // Ping Redis server
    String response = jedis.ping();
    System.out.println("Server Response: " + response);

    // Set a key-value pair
    jedis.set("name", "John");
    System.out.println("Key 'name' set to 'John'");

    // Get the value of a key
    String value = jedis.get("name");
    System.out.println("Value of 'name': " + value);

    // Check if a key exists
    boolean exists = jedis.exists("name");
    System.out.println("Does 'name' exist? " + exists);

    // Delete a key
    jedis.del("name");
    System.out.println("Key 'name' deleted");

    // Set a key with expiry time (in seconds)
    jedis.setex("tempKey", 10, "temporary value");
    System.out.println("Key 'tempKey' set with an expiry of 10 seconds");

    // Set a key only if it does not exist
    long setnxResult = jedis.setnx("uniqueKey", "unique value");
    System.out.println("Was the key 'uniqueKey' set? " + (setnxResult == 1 ? "Yes" : "No"));

    // Set a key with NX flag and expiry time
    SetParams params =
        new SetParams().nx().ex(20); // NX: Only set if not exists, EX: Expiry in seconds
    String result = jedis.set("tempUniqueKey", "temp value", params);
    if (result != null) {
      System.out.println("Key 'tempUniqueKey' set with NX flag and expiry of 20 seconds");
    } else {
      System.out.println("Key 'tempUniqueKey' was not set because it already exists");
    }
  }

  private static void watchedReservation(Jedis jedis) {
    /*
     * STUDENT: Run the code as-is first to observe the default behavior. Then,
     * uncomment the two indicated lines one by one to observe how the behavior
     * changes.
     * By default, the output will be: "Table 1 is reserved for John"
     */
    jedis.flushAll();
    System.out.println("--- Starting watched reservation ---");

    String reservationKey = "reservation:table:1";

    // Watch the key to detect changes. If the key is modified by another client
    // before the transaction is executed (transaction.exec()), meaning that someone
    // else has already reserved the table, the transaction will be aborted.
    jedis.watch(reservationKey);

    /*
     * Simulate a scenario where Mike reserves Table 1 before John attempts to
     * reserve it.
     * STUDENT: Uncomment the following line to test this scenario
     * If uncommented, the output will be: "Table 1 is already reserved by Mike"
     */
    // jedis.set(reservationKey, "Mike");

    String currentValue = jedis.get(reservationKey);
    if (currentValue != null) {
      System.out.println("Table 1 is already reserved by " + currentValue);

      // Unwatch the key to stop monitoring changes.
      jedis.unwatch();
      return;
    }

    /*
     * Simulate another scenario where Mike reserves Table 1 just before John does.
     * STUDENT: Uncomment the following line to test this scenario
     * If uncommented, the output will be: "Table 1 is reserved for Mike"
     *
     * compare the output to the implementation without Transaction and WATCH
     * command, which will be:
     * SET reservation:table:1 Mike
     * SET reservation:table:1 John
     * GET reservation:table:1 => John
     */
    // jedis.set(reservationKey, "Mike");

    // Begin transaction
    Transaction transaction = jedis.multi();

    // Set the reservation to John for 10 minutes
    transaction.set(reservationKey, "John");
    transaction.expire(reservationKey, 600);

    // Commit the transaction
    transaction.exec();

    String value = jedis.get("reservation:table:1");
    System.out.println("Table 1 is reserved for " + value);
  }
}
