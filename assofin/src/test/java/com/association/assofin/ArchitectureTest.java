package com.association.assofin;

import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideOutsideOfPackage;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import com.association.assofin.permission.PermissionExpressions;
import com.association.assofin.permission.PermissionRegistry;
import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaConstructorCall;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import jakarta.persistence.Entity;
import java.util.Set;
import org.springframework.data.repository.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RestController;

/**
 * The package layout, written as tests so it can't drift.
 *
 * <pre>
 * assofin
 *  ├─ bootstrap   startup seeding; may use every feature, nothing uses it
 *  ├─ shared      cross-cutting code (error, security, persistence, mail); never depends on a feature
 *  └─ auth, user, role, permission, ...   features: controller, service, repository, entity, dto, mapper
 * </pre>
 */
@AnalyzeClasses(packages = "com.association.assofin", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    private static final String BASE = "com.association.assofin";

    // ---- Where things live ----------------------------------------------------------------------

    @ArchTest
    static final ArchRule controllersLiveInControllerPackages =
            classes().that().areAnnotatedWith(RestController.class).should().resideInAPackage("..controller..");

    @ArchTest
    static final ArchRule entitiesLiveInEntityPackages =
            classes().that().areAnnotatedWith(Entity.class).should().resideInAPackage("..entity..");

    @ArchTest
    static final ArchRule repositoriesLiveInRepositoryPackages = classes()
            .that()
            .areInterfaces()
            .and()
            .areAssignableTo(Repository.class)
            .should()
            .resideInAPackage("..repository..");

    // ---- Layers inside a feature ----------------------------------------------------------------

    @ArchTest
    static final ArchRule controllersDoNotUseRepositories = noClasses()
            .that()
            .resideInAPackage("..controller..")
            .should()
            .dependOnClassesThat()
            .resideInAPackage("..repository..")
            .because("controllers go through a service, which owns the transaction");

    @ArchTest
    static final ArchRule persistenceDoesNotDependOnUpperLayers = noClasses()
            .that()
            .resideInAnyPackage("..entity..", "..repository..")
            .should()
            .dependOnClassesThat()
            .resideInAnyPackage("..controller..", "..service..", "..dto..", "..mapper..")
            .because("entities and repositories are the bottom layer");

    // ---- Between top-level packages -------------------------------------------------------------

    @ArchTest
    static final ArchRule sharedDoesNotDependOnFeatures = classes()
            .that()
            .resideInAPackage(BASE + ".shared..")
            .should()
            .onlyDependOnClassesThat(resideOutsideOfPackage(BASE + "..").or(resideInAPackage(BASE + ".shared..")))
            .because("shared code is copied into every project and must work without any feature");

    @ArchTest
    static final ArchRule nothingDependsOnBootstrap = noClasses()
            .that()
            .resideOutsideOfPackage(BASE + ".bootstrap..")
            .should()
            .dependOnClassesThat()
            .resideInAPackage(BASE + ".bootstrap..")
            .because("bootstrap runs once at startup and sits on top of the features");

    /**
     * Feature packages must not depend on each other in a circle.
     *
     * <p>Known exception, removed by ARC-01: {@link PermissionRegistry} and {@link PermissionExpressions}
     * list every feature's permission enum by hand, so {@code permission} depends on the features that
     * depend on it. ARC-01 lets each feature register its own permissions instead.
     */
    @ArchTest
    static final ArchRule featuresAreFreeOfCycles = slices().matching(BASE + ".(*)..")
            .should()
            .beFreeOfCycles()
            .ignoreDependency(
                    JavaClass.Predicates.equivalentTo(PermissionRegistry.class)
                            .or(JavaClass.Predicates.equivalentTo(PermissionExpressions.class)),
                    JavaClass.Predicates.resideInAPackage(BASE + ".."));

    // ---- Libraries ------------------------------------------------------------------------------

    /** From BUG-08: a Lettuce {@code @Param} was once imported into a JPA repository by mistake. */
    @ArchTest
    static final ArchRule onlyRedisAdaptersUseTheRedisClient = noClasses()
            .that()
            .resideOutsideOfPackage("..redis..")
            .should()
            .dependOnClassesThat()
            .resideInAnyPackage("io.lettuce..", "redis.clients..", "org.springframework.data.redis..")
            .because("Redis stays behind a port; only its adapter package may use the client");

    // ---- Errors (BUG-11) ------------------------------------------------------------------------

    private static final Set<String> GENERIC_EXCEPTIONS = Set.of(
            "java.lang.RuntimeException",
            "java.lang.IllegalArgumentException",
            "jakarta.persistence.EntityNotFoundException",
            "jakarta.persistence.EntityExistsException");

    /**
     * A generic exception from a service or controller reaches the catch-all handler and becomes a 500.
     * JPA's own exceptions carry messages that name internal classes. Throw a {@code BusinessException}
     * subclass instead ({@code IllegalStateException} stays allowed: it reports a bug, so 500 is right).
     */
    @ArchTest
    static final ArchRule servicesAndControllersThrowBusinessExceptions = noClasses()
            .that()
            .resideInAnyPackage("..service..", "..controller..")
            .should()
            .callConstructorWhere(DescribedPredicate.describe(
                    "a generic or JPA exception",
                    (JavaConstructorCall call) ->
                            GENERIC_EXCEPTIONS.contains(call.getTargetOwner().getFullName())))
            .because("expected failures must map to a 4xx through a BusinessException subclass");

    // ---- Transactions (PER-04) ------------------------------------------------------------------

    /**
     * Spring's annotation supports {@code readOnly}, propagation and rollback rules; the Jakarta one
     * doesn't, and mixing them makes the same word mean two things.
     */
    @ArchTest
    static final ArchRule onlySpringTransactionalIsUsed = noClasses()
            .should()
            .dependOnClassesThat()
            .haveFullyQualifiedName("jakarta.transaction.Transactional")
            .because("the back end uses org.springframework.transaction.annotation.Transactional only");

    @ArchTest
    static final ArchRule controllersAreNotTransactional = noClasses()
            .that()
            .resideInAPackage("..controller..")
            .should()
            .beAnnotatedWith(Transactional.class)
            .orShould()
            .dependOnClassesThat()
            .haveFullyQualifiedName(Transactional.class.getName())
            .because("a transaction belongs to the service method that owns the work, not to the request");
}
