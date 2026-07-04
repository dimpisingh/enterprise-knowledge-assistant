
package test.java.com.enterprise.knowledge.architecture;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.*;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;

/**
 * Architecture Fitness Tests using ArchUnit.
 *
 * <p>These tests enforce hexagonal architecture rules at compile time.
 * They prevent architectural drift as the codebase grows.
 *
 * <p>If a developer violates the architecture (e.g., a domain class
 * imports a JPA annotation), these tests will fail the build immediately.
 */
@DisplayName("Hexagonal Architecture Compliance Tests")
class ArchitectureTest {

    private static final String BASE_PACKAGE = "com.enterprise.knowledge";
    private static JavaClasses importedClasses;

    @BeforeAll
    static void setUp() {
        importedClasses = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages(BASE_PACKAGE);
    }

    @Test
    @DisplayName("Domain layer must not depend on any framework")
    void domainMustNotDependOnFrameworks() {
        ArchRule rule = noClasses()
                .that().resideInAPackage("..domain..")
                .should().dependOnClassesThat()
                .resideInAnyPackage(
                        "org.springframework..",
                        "jakarta.persistence..",
                        "org.hibernate.."
                )
                .because("Domain model must be framework-agnostic for testability and portability");

        rule.check(importedClasses);
    }

    @Test
    @DisplayName("Controllers must not directly access repositories")
    void controllersMustNotAccessRepositories() {
        ArchRule rule = noClasses()
                .that().resideInAPackage("..adapter.inbound.rest..")
                .should().dependOnClassesThat()
                .resideInAPackage("..adapter.outbound.persistence.jpa..")
                .because("Controllers must go through application services, not repositories directly");

        rule.check(importedClasses);
    }

    @Test
    @DisplayName("Application services must not depend on adapter implementations")
    void applicationServicesMustNotDependOnAdapters() {
        ArchRule rule = noClasses()
                .that().resideInAPackage("..application.service..")
                .should().dependOnClassesThat()
                .resideInAPackage("..adapter..")
                .because("Application services must only depend on port interfaces, not adapter implementations");

        rule.check(importedClasses);
    }

    @Test
    @DisplayName("Layered architecture dependencies are respected")
    void layeredArchitectureIsRespected() {
        ArchRule rule = layeredArchitecture()
                .consideringAllDependencies()
                .layer("Domain").definedBy("..domain..")
                .layer("Application").definedBy("..application..")
                .layer("Adapter").definedBy("..adapter..")
                .layer("Infrastructure").definedBy("..infrastructure..")
                .whereLayer("Domain").mayNotAccessAnyLayer()
                .whereLayer("Application").mayOnlyAccessLayers("Domain")
                .whereLayer("Adapter").mayOnlyAccessLayers("Application", "Domain", "Infrastructure")
                .whereLayer("Infrastructure").mayOnlyAccessLayers("Domain", "Application");

        rule.check(importedClasses);
    }

    @Test
    @DisplayName("Port interfaces must be in domain package")
    void portsMustBeInDomainPackage() {
        ArchRule rule = classes()
                .that().haveNameMatching(".*UseCase")
                .or().haveNameMatching(".*Port")
                .should().resideInAPackage("..domain.port..")
                .because("All ports (inbound/outbound interfaces) belong to the domain layer");

        rule.check(importedClasses);
    }

    @Test
    @DisplayName("DTOs must not be used in domain layer")
    void dtosMustNotBeUsedInDomain() {
        ArchRule rule = noClasses()
                .that().resideInAPackage("..domain..")
                .should().dependOnClassesThat()
                .resideInAPackage("..application.dto..")
                .because("Domain model must not depend on transport-layer DTOs");

        rule.check(importedClasses);
    }

    @Test
    @DisplayName("JPA entities must reside in persistence adapter package")
    void jpaEntitiesMustBeInPersistencePackage() {
        ArchRule rule = classes()
                .that().areAnnotatedWith("jakarta.persistence.Entity")
                .should().resideInAPackage("..adapter.outbound.persistence.entity..")
                .because("JPA entities are infrastructure concerns, not domain objects");

        rule.check(importedClasses);
    }
}
