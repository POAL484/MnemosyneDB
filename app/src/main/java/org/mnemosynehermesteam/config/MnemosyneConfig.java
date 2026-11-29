package org.mnemosynehermesteam.config;

import org.mnemosynehermesteam.caching.CacheAlgorithm;
import org.mnemosynehermesteam.diskstorage.CompressionAlgorithm;

import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.Properties;

@Slf4j 
public class MnemosyneConfig {

  private static final String FILE_NAME = "mnemosyne.properties";

  private final Map<String, String> env;
  private final Properties props;

  public MnemosyneConfig() {
    this(loadFromResources(), System.getenv());
  }

  public MnemosyneConfig(Properties props) {
    this(props, System.getenv());
  }

  public MnemosyneConfig(Properties props, Map<String, String> env) {
    this.props = props;
    this.env = Map.copyOf(env);
    log.info("Loaded props: {}", props);
  }

  private String getProperty(
          String envName,
          String propertyName,
          String defaultValue
  ) {
    String envValue = env.get(envName);

    if (envValue != null && !envValue.isBlank()) {
      return envValue.trim();
    }

    return props.getProperty(propertyName, defaultValue).trim();
  }

  private static Properties loadFromResources() {
    log.debug("Starting read props from resources, file name: {}", FILE_NAME);
    Properties props = new Properties();
    try (InputStream in = MnemosyneConfig.class.getClassLoader().getResourceAsStream(FILE_NAME)) {
      if (in != null) {
        props.load(in);
      }
    } catch (IOException e) {
      log.error("IOException while props read");
      throw new RuntimeException("Не удалось прочитать " + FILE_NAME, e);
    }
    log.debug("Successfully loaded props from resources");
    return props;
  }

  public CacheAlgorithm getAlgorithm() {
    String value = getProperty(
            "CACHE_ALGORITHM",
            "cache.algorithm",
            "LRU"
    );

    return CacheAlgorithm.valueOf(value.toUpperCase());
  }

  public boolean isDiskStorageEnabled() {
    String value = getProperty(
            "STORAGE_DISK_ENABLED",
            "storage.disk.enabled",
            "false"
    );

    return Boolean.parseBoolean(value);
  }

  public CompressionAlgorithm getCompressionAlgorithm() {
    String value = getProperty(
            "STORAGE_COMPRESSION_ALGORITHM",
            "storage.compression.algorithm",
            "NONE"
    );

    return CompressionAlgorithm.valueOf(value.toUpperCase());
  }

  public int getCapacity() {
    String value = getProperty(
            "CACHE_CAPACITY",
            "capacity",
            "100"
    );

    return Integer.parseInt(value);
  }
}
