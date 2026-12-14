package com.xsedox.roomplay_backend.presentation.validation.annotations;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import com.xsedox.roomplay_backend.domain.rooms.Room;

import jakarta.validation.Constraint;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * RoomPassword
 */
@NotBlank
@Size(min = Room.MIN_ROOM_PASSWORD_LENGTH, max = Room.MAX_ROOM_PASSWORD_LENGTH)
@NoWhiteSpace
@Documented
@Target({ ElementType.FIELD, ElementType.PARAMETER,
    ElementType.RECORD_COMPONENT, ElementType.TYPE_USE })
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = {})
public @interface RoomPassword {
  String message() default "room password incorrect";

  Class<?>[] groups() default {};

  Class<?>[] payload() default {};

}
