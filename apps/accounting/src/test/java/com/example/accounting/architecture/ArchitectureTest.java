package com.example.accounting.architecture;

import static org.assertj.core.api.Assertions.assertThat;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchRule;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/** 本体のコードに、アーキテクチャの規則を適用する。 */
class ArchitectureTest {

    private static final String BASE = "com.example.accounting";

    private static final JavaClasses CLASSES = new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages(BASE);

    @Test
    void 本体のクラスを読み込めている() {
        assertThat(CLASSES).isNotEmpty();
    }

    @ParameterizedTest
    @MethodSource("規則")
    void 本体は規則を守る(ArchRule rule) {
        rule.check(CLASSES);
    }

    static Stream<ArchRule> 規則() {
        return ArchitectureRules.すべて(BASE);
    }
}
