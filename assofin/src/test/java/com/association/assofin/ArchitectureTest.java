package com.association.assofin;

import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideOutsideOfPackage;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.fields;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.methods;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaConstructorCall;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.library.GeneralCodingRules;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.persistence.Entity;
import java.util.Set;
import org.springframework.data.repository.Repository;
import org.springframework.http.ResponseEntity;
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

    /**
     * FE-05: a handler states its success status with {@code @ResponseStatus} (or the default 200),
     * which sets the real status and the documented one at once. A handler that builds its own
     * ResponseEntity hides the status from springdoc, so it must document it with {@code @ApiResponse}.
     */
    @ArchTest
    static final ArchRule handlersThatBuildTheirResponseDocumentTheirStatus = methods()
            .that()
            .areDeclaredInClassesThat()
            .areAnnotatedWith(RestController.class)
            .and()
            .haveRawReturnType(ResponseEntity.class)
            .should()
            .beAnnotatedWith(ApiResponse.class)
            .orShould()
            .beAnnotatedWith(ApiResponses.class)
            .because("springdoc can't see a status set inside ResponseEntity, so the contract would say 200");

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
     * Feature packages must not depend on each other in a circle. No exception since ARC-01: each
     * feature registers its own permissions through a {@code PermissionProvider} bean, so the
     * {@code permission} feature no longer imports the others.
     */
    @ArchTest
    static final ArchRule featuresAreFreeOfCycles =
            slices().matching(BASE + ".(*)..").should().beFreeOfCycles();

    /** ARC-01: the registry collects providers; it must never list a feature's permissions by hand. */
    @ArchTest
    static final ArchRule permissionFeatureDoesNotKnowOtherFeatures = noClasses()
            .that()
            .resideInAPackage(BASE + ".permission..")
            .should()
            .dependOnClassesThat()
            .resideInAnyPackage(BASE + ".role..", BASE + ".user..", BASE + ".auth..")
            .because("each feature registers its own permissions with a PermissionProvider bean");

    /** BUG-05: an API contract made only of plain values; an entity in a DTO leaks lazy proxies and internals. */
    @ArchTest
    static final ArchRule dtosDoNotDependOnEntities = noClasses()
            .that()
            .resideInAPackage("..dto..")
            .should()
            .dependOnClassesThat()
            .resideInAPackage("..entity..")
            .because("DTOs are serialized to JSON outside the transaction (BUG-05)");

    /** BUG-04: the principal is AuthenticatedUser; a JPA entity must never be stored in the SecurityContext. */
    @ArchTest
    static final ArchRule entitiesAreNotSecurityPrincipals = noClasses()
            .that()
            .resideInAPackage("..entity..")
            .should()
            .implement("org.springframework.security.core.userdetails.UserDetails")
            .because("the entity would leave the persistence layer with lazy associations (BUG-04)");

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

    // ---- Logging (LOG-01) -------------------------------------------------------------------------
    // These read the bytecode, so they can't see a print that is commented out: the Checkstyle rule
    // (config/checkstyle/checkstyle.xml) reads the source, comments included.

    /** No standard output or error, no printStackTrace() (part of this rule): everything goes through SLF4J. */
    @ArchTest
    static final ArchRule noStandardStreams = GeneralCodingRules.NO_CLASSES_SHOULD_ACCESS_STANDARD_STREAMS;

    @ArchTest
    static final ArchRule noJavaUtilLogging = GeneralCodingRules.NO_CLASSES_SHOULD_USE_JAVA_UTIL_LOGGING;

    /** What Lombok's @Slf4j generates; a logger in an instance field or a public one is a mistake. */
    @ArchTest
    static final ArchRule loggersArePrivateStaticFinal = fields().that()
            .haveRawType(org.slf4j.Logger.class)
            .should()
            .bePrivate()
            .andShould()
            .beStatic()
            .andShould()
            .beFinal();
}
