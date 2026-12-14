package com.xsedox.roomplay_backend.presentation.validation.validators;

import com.xsedox.roomplay_backend.presentation.validation.annotations.NoWhiteSpace;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * NoWhitespaceValidator
 */
public final class NoWhitespaceValidator implements ConstraintValidator<NoWhiteSpace, CharSequence> {

  @Override
  public boolean isValid(CharSequence value, ConstraintValidatorContext context) {
    if (value == null) {
      return true;
    }
    return !value.toString().contains(" ");
  }

}
