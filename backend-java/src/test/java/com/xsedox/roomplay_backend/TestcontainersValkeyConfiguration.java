package com.xsedox.roomplay_backend;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.DynamicPropertyRegistrar;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.utility.DockerImageName;

/**
 * TestcontainersValkeyConfiguration
 */
@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersValkeyConfiguration {

  private static final DockerImageName VALKEY_IMAGE = DockerImageName.parse("docker.io/valkey/valkey:8.0");

  @Bean
  @SuppressWarnings("resource") // lifecycle managed by Spring
  public GenericContainer<?> valkeyContainer() {
    return new GenericContainer<>(VALKEY_IMAGE).withExposedPorts(6379);
  }

  @Bean
  public DynamicPropertyRegistrar valkeyProperties(GenericContainer<?> valkeyContainer) {
    return registry -> {
      registry.add("spring.data.redis.host", valkeyContainer::getHost);
      registry.add("spring.data.redis.port", () -> valkeyContainer.getMappedPort(6379));
      registry.add("spring.data.redis.ssl.enabled", () -> false);
    };
  }
}
