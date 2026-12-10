package com.xsedox.roomplay_backend.test_helpers;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.springframework.security.test.context.support.WithSecurityContext;

import com.xsedox.roomplay_backend.testdata.RoomPlayPrincipalSecurityContextFactory;

/**
 * WithCustomRoomPlayPrincipal
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
@WithSecurityContext(factory = RoomPlayPrincipalSecurityContextFactory.class)
public @interface WithCustomRoomPlayPrincipal {
  String userId();

  String oidcProvider() default "google";

  String oidcSubject();

}
