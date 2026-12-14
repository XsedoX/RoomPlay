package com.xsedox.roomplay_backend.infrastructure.config;

import java.time.Duration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.serializer.GenericJacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext.SerializationPair;

import tools.jackson.databind.jsontype.BasicPolymorphicTypeValidator;

/**
 * GenericConfig
 */
@Configuration
public class GenericConfig {
  @Bean
  public RedisCacheConfiguration redisCacheConfiguration() {
    var typeValidatior = BasicPolymorphicTypeValidator.builder()
        .allowIfSubType("java.util.")
        .allowIfSubType("com.xsedox.roomplay_backend.")
        .build();

    var serializer = GenericJacksonJsonRedisSerializer.builder()
        .enableDefaultTyping(typeValidatior).build();

    return RedisCacheConfiguration.defaultCacheConfig()
        .entryTtl(Duration.ofHours(1))
        .disableCachingNullValues()
        .serializeValuesWith(SerializationPair.fromSerializer(serializer));
  }
}
