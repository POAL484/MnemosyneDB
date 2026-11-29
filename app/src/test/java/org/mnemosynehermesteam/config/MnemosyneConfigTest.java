package org.mnemosynehermesteam.config;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mnemosynehermesteam.LoggerTestsUtils;
import org.mnemosynehermesteam.TestLog;
import org.mnemosynehermesteam.caching.CacheAlgorithm;
import org.mnemosynehermesteam.diskstorage.CompressionAlgorithm;

import lombok.extern.slf4j.Slf4j;

import java.util.Map;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

@Slf4j
class MnemosyneConfigTest {

  @BeforeAll
  static public void BeforeAllMnemosyneConfigTest() {
    LoggerTestsUtils.startTestBlock(log, "Mnemosyne Config Test");
  }

  @AfterAll
  static public void AfterAllMnemosyneConfigTest() {
    LoggerTestsUtils.testBlockEnded(log, "Mnemosyne Config Test");
  }

  @Test
  void usesDefaultsWhenPropertiesAreEmpty() {
    TestLog testLog = new TestLog(log, "Uses defaults when properties are empty");

    MnemosyneConfig config = new MnemosyneConfig(
            new Properties(),
            Map.of()
    );

    assertEquals(CacheAlgorithm.LRU, config.getAlgorithm());
    assertFalse(config.isDiskStorageEnabled());

    testLog.testPassed();
  }

  @Test
  void readsValuesFromProperties() {
    TestLog testLog = new TestLog(log, "Reads values from properties");

    testLog.startPart("Prepare properties");

    Properties props = new Properties();
    props.setProperty("cache.algorithm", "LFU");
    props.setProperty("storage.disk.enabled", "true");

    testLog.partPassed();

    testLog.startPart("Test MnemosyneConfig");

    MnemosyneConfig config = new MnemosyneConfig(
            props,
            Map.of()
    );

    assertEquals(CacheAlgorithm.LFU, config.getAlgorithm());
    assertTrue(config.isDiskStorageEnabled());

    testLog.partPassed();
    testLog.testPassed();
  }

  @Test
  void ignoresSpacesAndCaseInAlgorithm() {
    TestLog testLog = new TestLog(log, "Ignores spaces and case in algorithm");

    testLog.startPart("Prepare properties");

    Properties props = new Properties();
    props.setProperty("cache.algorithm", "  lfu ");

    testLog.partPassed();

    testLog.startPart("Test MnemosyneConfig");

    MnemosyneConfig config = new MnemosyneConfig(
            props,
            Map.of()
    );

    assertEquals(CacheAlgorithm.LFU, config.getAlgorithm());

    testLog.partPassed();
    testLog.testPassed();
  }

  @Test
  void throwsOnUnknownAlgorithm() {
    TestLog testLog = new TestLog(log, "Throws on unknown algorithm");

    testLog.startPart("Prepare properties");

    Properties props = new Properties();
    props.setProperty("cache.algorithm", "FIFO");

    testLog.partPassed();

    testLog.startPart("Test MnemosyneConfig");

    MnemosyneConfig config = new MnemosyneConfig(
            props,
            Map.of()
    );

    assertThrows(IllegalArgumentException.class, config::getAlgorithm);

    testLog.partPassed();
    testLog.testPassed();
  }

  // Проверяем capacity по умолчанию
  @Test
  void shouldUseDefaultCapacity() {
    MnemosyneConfig config = new MnemosyneConfig(
            new Properties(),
            Map.of()
    );

    assertEquals(100, config.getCapacity());
  }

  // Проверяем чтение capacity из properties
  @Test
  void shouldReadCapacityFromProperties() {
    Properties props = new Properties();
    props.setProperty("capacity", " 2 ");

    MnemosyneConfig config = new MnemosyneConfig(
            props,
            Map.of()
    );

    assertEquals(2, config.getCapacity());
  }

  // ENV должна иметь приоритет над properties
  @Test
  void shouldPreferEnvironmentOverProperties() {
    Properties props = new Properties();
    props.setProperty("capacity", "100");

    Map<String, String> env = Map.of(
            "CACHE_CAPACITY", "250"
    );

    MnemosyneConfig config = new MnemosyneConfig(props, env);

    assertEquals(250, config.getCapacity());
  }

  // Если ENV нет, используем properties
  @Test
  void shouldFallbackToProperties() {
    Properties props = new Properties();
    props.setProperty("capacity", "50");

    MnemosyneConfig config = new MnemosyneConfig(
            props,
            Map.of()
    );

    assertEquals(50, config.getCapacity());
  }

  // Если нет ни ENV, ни properties, используем значения по умолчанию
  @Test
  void shouldFallbackToDefault() {
    MnemosyneConfig config = new MnemosyneConfig(
            new Properties(),
            Map.of()
    );

    assertEquals(100, config.getCapacity());
    assertEquals(CacheAlgorithm.LRU, config.getAlgorithm());
    assertFalse(config.isDiskStorageEnabled());
  }

  // Проверяем остальные ENV-переменные
  @Test
  void shouldReadOtherEnvironmentVariables() {
    Map<String, String> env = Map.of(
            "CACHE_ALGORITHM", " tlru ",
            "STORAGE_DISK_ENABLED", "true",
            "STORAGE_COMPRESSION_ALGORITHM", "gzip"
    );

    MnemosyneConfig config = new MnemosyneConfig(
            new Properties(),
            env
    );

    assertEquals(CacheAlgorithm.TLRU, config.getAlgorithm());
    assertTrue(config.isDiskStorageEnabled());
    assertEquals(
            CompressionAlgorithm.GZIP,
            config.getCompressionAlgorithm()
    );
  }
}
