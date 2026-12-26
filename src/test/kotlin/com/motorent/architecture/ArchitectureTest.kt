package com.motorent.architecture

import com.tngtech.archunit.core.importer.ClassFileImporter
import com.tngtech.archunit.core.importer.ImportOption
import com.tngtech.archunit.lang.ArchRule
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses
import org.junit.jupiter.api.Test

class ArchitectureTest {

    private val classes = ClassFileImporter()
        .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
        .importPackages("com.motorent")

    @Test
    fun `allrent dtos are isolated inside the adapter`() {
        val rule: ArchRule = noClasses()
            .that().resideOutsideOfPackage("..crm.adapter.allrent..")
            .should().dependOnClassesThat().resideInAPackage("..crm.adapter.allrent.dto..")
        rule.check(classes)
    }

    @Test
    fun `business layers do not depend on the adapter`() {
        val rule: ArchRule = noClasses()
            .that().resideInAnyPackage("..rental..", "..telegram..", "..common..")
            .should().dependOnClassesThat().resideInAPackage("..crm.adapter..")
        rule.check(classes)
    }
}
