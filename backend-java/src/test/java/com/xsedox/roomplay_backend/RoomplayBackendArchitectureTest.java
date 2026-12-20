package com.xsedox.roomplay_backend;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.library.Architectures;

/**
 * RoomplayBackendArchitectureTest
 */
@AnalyzeClasses(packages = "com.xsedox.roomplay_backend", importOptions = ImportOption.DoNotIncludeTests.class)
public class RoomplayBackendArchitectureTest {
  @ArchTest
  static final ArchRule layers_are_respected = Architectures.layeredArchitecture()
      .consideringOnlyDependenciesInLayers()
      .layer("Domain").definedBy("..domain..")
      .layer("Application").definedBy("..application..")
      .layer("Infrastructure").definedBy("..infrastructure..")
      .layer("Presentation").definedBy("..presentation..")
      .whereLayer("Domain").mayOnlyBeAccessedByLayers("Application", "Infrastructure", "Presentation")
      .whereLayer("Application").mayOnlyBeAccessedByLayers("Infrastructure", "Presentation")
      .whereLayer("Infrastructure").mayOnlyBeAccessedByLayers("Presentation")
      .whereLayer("Presentation").mayOnlyBeAccessedByLayers("Infrastructure")
      .because("Layers should be respected according to the clean architecture");

}
