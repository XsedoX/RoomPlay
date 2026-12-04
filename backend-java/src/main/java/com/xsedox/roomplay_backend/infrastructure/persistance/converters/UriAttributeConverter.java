package com.xsedox.roomplay_backend.infrastructure.persistance.converters;

import java.net.URI;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class UriAttributeConverter implements AttributeConverter<URI, String> {
  @Override
  public String convertToDatabaseColumn(URI value) {
    return value == null ? null : value.toString();
  }

  @Override
  public URI convertToEntityAttribute(String value) {
    return value == null ? null : URI.create(value);
  }
}
