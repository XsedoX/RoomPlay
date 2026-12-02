package com.xsedox.roomplay_backend.presentation.validation.annotations;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Target;

import com.xsedox.roomplay_backend.presentation.validation.validators.NoWhitespaceValidator;

import jakarta.validation.Constraint;

/**
 * NoWhiteSpace
 */
@Documented
@Constraint(validatedBy = NoWhitespaceValidator.class)
@Target({ ElementType.FIELD, ElementType.PARAMETER,
    ElementType.RECORD_COMPONENT, ElementType.TYPE_USE })
public @interface NoWhiteSpace {
  String message() default "must not contain whitespace characters";

  Class<?>[] groups() default {};

  Class<?>[] payload() default {};
}
