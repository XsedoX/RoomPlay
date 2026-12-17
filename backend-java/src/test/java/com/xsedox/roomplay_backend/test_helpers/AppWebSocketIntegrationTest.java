package com.xsedox.roomplay_backend.test_helpers;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;

import com.xsedox.roomplay_backend.TestcontainersPostgresConfiguration;
import com.xsedox.roomplay_backend.TestcontainersRedisConfiguration;
import com.xsedox.roomplay_backend.infrastructure.config.TestWebSocketAuthConfig;

/**
 * AppIntegrationTest
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import({ TestcontainersPostgresConfiguration.class, TestcontainersRedisConfiguration.class,
    TestWebSocketAuthConfig.class })
@AutoConfigureMockMvc
public @interface AppWebSocketIntegrationTest {

}
