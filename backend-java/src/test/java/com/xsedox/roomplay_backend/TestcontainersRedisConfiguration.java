package com.xsedox.roomplay_backend;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.utility.DockerImageName;

/**
 * TestcontainersRedisConfiguration
 */
@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersRedisConfiguration {
  @Bean
  @ServiceConnection(name = "redis")
  @SuppressWarnings("resource") // lifecycle is managed by Spring
  public GenericContainer<?> redisContainer() {
    return new GenericContainer<>(DockerImageName.parse("redis:latest")).withExposedPorts(6379);
  }

}
