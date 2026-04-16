package com.gwangmo.gameplatformbackend.player

import com.tngtech.archunit.core.importer.ImportOption
import com.tngtech.archunit.junit.AnalyzeClasses
import com.tngtech.archunit.junit.ArchTest
import com.tngtech.archunit.lang.ArchRule
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses
import com.tngtech.archunit.library.Architectures.layeredArchitecture

@AnalyzeClasses(
    packages = ["com.gwangmo.gameplatformbackend.player"],
    importOptions = [ImportOption.DoNotIncludeTests::class],
)
class ArchitectureTest {

    @ArchTest
    val layerDependencies: ArchRule = layeredArchitecture()
        .consideringAllDependencies()
        .layer("Presentation").definedBy("..presentation..")
        .layer("Application").definedBy("..application..")
        .layer("Domain").definedBy("..domain..")
        .layer("Infrastructure").definedBy("..infrastructure..")
        .whereLayer("Presentation").mayOnlyAccessLayers("Application", "Domain")
        .whereLayer("Application").mayOnlyAccessLayers("Domain")
        .whereLayer("Infrastructure").mayOnlyAccessLayers("Application", "Domain")
        .whereLayer("Domain").mayNotAccessAnyLayer()

    @ArchTest
    val domainHasNoDependencyOnSpring: ArchRule =
        noClasses()
            .that().resideInAPackage("..domain..")
            .should().dependOnClassesThat()
            .resideInAnyPackage(
                "org.springframework..",
                "jakarta.persistence..",
            )
            .because("Domain 레이어는 프레임워크에 의존하지 않아야 합니다.")

    @ArchTest
    val commandHandlersShouldBeTransactional: ArchRule =
        noClasses()
            .that().resideInAPackage("..application.command..")
            .and().haveSimpleNameEndingWith("CommandHandler")
            .should().notBeAnnotatedWith(
                org.springframework.transaction.annotation.Transactional::class.java
            )
            .because("CommandHandler는 반드시 @Transactional이어야 합니다.")
            .allowEmptyShould(true)
}