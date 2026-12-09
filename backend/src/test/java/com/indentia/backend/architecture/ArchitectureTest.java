package com.indentia.backend.architecture;

import jakarta.persistence.Entity;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RestController;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTag;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.library.GeneralCodingRules;

import static com.tngtech.archunit.core.domain.properties.CanBeAnnotated.Predicates.annotatedWith;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

/**
 * Enforces docs/technical/architecture/coupling-rules.md.
 * Tagged "architecture": skipped by {@code ./mvnw test}, run by {@code ./mvnw -Pquality verify}.
 */
@ArchTag("architecture")
@AnalyzeClasses(packages = "com.indentia.backend", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    private static final String[] FEATURE_PACKAGES = {
        "com.indentia.backend.auth..",
        "com.indentia.backend.user..",
        "com.indentia.backend.demo..",
        "com.indentia.backend.indent.."
    };

    @ArchTest
    static final ArchRule controllers_do_not_use_repositories = noClasses()
            .that()
            .areAnnotatedWith(RestController.class)
            .should()
            .dependOnClassesThat()
            .haveSimpleNameEndingWith("Repository")
            .because("controllers go through services (coupling rule 1)");

    @ArchTest
    static final ArchRule controllers_do_not_expose_entities = noClasses()
            .that()
            .areAnnotatedWith(RestController.class)
            .should()
            .dependOnClassesThat()
            .areAnnotatedWith(Entity.class)
            .because("only DTOs cross the API boundary (coupling rule 2)");

    @ArchTest
    static final ArchRule repositories_are_used_by_services_only = classes()
            .that()
            .haveSimpleNameEndingWith("Repository")
            .should()
            .onlyHaveDependentClassesThat(annotatedWith(Service.class).or(annotatedWith(Component.class)))
            .because("data access belongs in the service layer (coupling rules 1 and 3)");

    @ArchTest
    static final ArchRule security_is_storage_agnostic = noClasses()
            .that()
            .resideInAPackage("com.indentia.backend.security..")
            .should()
            .dependOnClassesThat()
            .resideInAnyPackage(FEATURE_PACKAGES)
            .because("security depends only on UserDetailsService/PasswordEncoder (coupling rule 4)");

    @ArchTest
    static final ArchRule common_does_not_depend_on_features = noClasses()
            .that()
            .resideInAPackage("com.indentia.backend.common..")
            .should()
            .dependOnClassesThat()
            .resideInAnyPackage(FEATURE_PACKAGES)
            .because("common is shared by every feature and must not know about them");

    @ArchTest
    static final ArchRule packages_are_free_of_cycles =
            slices().matching("com.indentia.backend.(*)..").should().beFreeOfCycles();

    @ArchTest
    static final ArchRule configuration_properties_live_in_config = classes()
            .that()
            .areAnnotatedWith(ConfigurationProperties.class)
            .should()
            .resideInAPackage("com.indentia.backend.config..")
            .because("typed configuration is centralised (coupling rule 5)");

    @ArchTest
    static final ArchRule no_field_injection = GeneralCodingRules.NO_CLASSES_SHOULD_USE_FIELD_INJECTION;

    @ArchTest
    static final ArchRule no_java_util_logging = GeneralCodingRules.NO_CLASSES_SHOULD_USE_JAVA_UTIL_LOGGING;

    @ArchTest
    static final ArchRule no_standard_streams = GeneralCodingRules.NO_CLASSES_SHOULD_ACCESS_STANDARD_STREAMS;
}
