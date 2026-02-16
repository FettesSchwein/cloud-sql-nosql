package edu.cmu.cs.cloud;

import java.io.IOException;

public class Config {
  private String hostName;
  private String key;

  public Config() throws IOException {
    this.hostName = System.getenv("REDIS_HOST_NAME");
    this.key = System.getenv("REDIS_KEY");

    if (this.hostName == null || this.key == null) {
      throw new IOException("Environment variables 'hostName' or 'key' are not set.");
    }
  }

  public String getHostName() {
    return hostName;
  }

  public String getKey() {
    return key;
  }
}
