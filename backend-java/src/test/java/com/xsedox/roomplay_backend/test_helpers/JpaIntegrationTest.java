package com.xsedox.roomplay_backend.test_helpers;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

import com.xsedox.roomplay_backend.TestcontainersPostgresConfiguration;

/**
 * JpaIntegrationTest
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@DataJpaTest
@Import(TestcontainersPostgresConfiguration.class)
public @interface JpaIntegrationTest {

}
