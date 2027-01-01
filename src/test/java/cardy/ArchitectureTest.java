package cardy;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * docs/rules/architecture.md의 "검증" 절에 적힌 규칙을 검사한다.
 * 규칙을 통과시키려고 이 테스트를 지우거나 예외를 추가하지 않는다.
 */
class ArchitectureTest {

    private static final String API = "cardy.*.api..";
    private static final String APPLICATION = "cardy.*.application..";
    private static final String DOMAIN = "cardy.*.domain..";
    private static final String INFRA = "cardy.*.infra..";

    /**
     * 외부 SDK의 패키지. 외부 SDK 의존성을 추가하면 그 패키지를 여기에 추가한다. 예: "com.google.firebase.."
     * 비어 있는 동안 외부 SDK 검사는 아무것도 검출하지 않는다.
     */
    private static final String[] EXTERNAL_SDK_PACKAGES = {};

    private static final String[] SPRING_WEB_PACKAGES = {"org.springframework.http..", "org.springframework.web.."};

    private static final JavaClasses CLASSES = new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages("cardy");

    @Test
    @DisplayName("application은 api를 참조하지 않는다")
    void applicationDoesNotDependOnApi() {
        check(noClasses().that().resideInAPackage(APPLICATION)
                .should().dependOnClassesThat().resideInAPackage(API));
    }

    @Test
    @DisplayName("domain은 api, application, infra를 참조하지 않는다")
    void domainDoesNotDependOnOuterLayers() {
        check(noClasses().that().resideInAPackage(DOMAIN)
                .should().dependOnClassesThat().resideInAnyPackage(API, APPLICATION, INFRA));
    }

    @Test
    @DisplayName("infra는 api를 참조하지 않는다")
    void infraDoesNotDependOnApi() {
        check(noClasses().that().resideInAPackage(INFRA)
                .should().dependOnClassesThat().resideInAPackage(API));
    }

    @Test
    @DisplayName("api와 application은 infra(Adapter, 외부 연동용 DTO)를 참조하지 않는다")
    void apiAndApplicationDoNotDependOnInfra() {
        check(noClasses().that().resideInAnyPackage(API, APPLICATION)
                .should().dependOnClassesThat().resideInAPackage(INFRA));
    }

    @Test
    @DisplayName("api와 application은 EXTERNAL_SDK_PACKAGES에 등록한 외부 SDK를 참조하지 않는다")
    void apiAndApplicationDoNotDependOnExternalSdk() {
        check(noClasses().that().resideInAnyPackage(API, APPLICATION)
                .should().dependOnClassesThat().resideInAnyPackage(EXTERNAL_SDK_PACKAGES));
    }

    @Test
    @DisplayName("domain은 Spring 웹 타입을 참조하지 않는다")
    void domainDoesNotDependOnSpringWeb() {
        check(noClasses().that().resideInAPackage(DOMAIN)
                .should().dependOnClassesThat().resideInAnyPackage(SPRING_WEB_PACKAGES));
    }

    // 해당 계층에 클래스가 아직 없어도 통과시킨다. 계층은 필요할 때 만든다
    private void check(ArchRule rule) {
        rule.allowEmptyShould(true).check(CLASSES);
    }
}
