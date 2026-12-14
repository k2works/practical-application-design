package com.example.salesmanagement.architecture;

import static org.assertj.core.api.Assertions.assertThat;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.Test;

/** 本体のコードに、アーキテクチャの規則を適用する。 */
class ArchitectureTest {

    private static final String BASE = "com.example.salesmanagement";

    private final JavaClasses classes = new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages(BASE);

    @Test
    void 本体のクラスを読み込めている() {
        assertThat(classes).isNotEmpty();
    }

    @Test
    void ドメインは他の層とフレームワークを参照しない() {
        ArchitectureRules.ドメインは他の層とフレームワークを参照しない(BASE).check(classes);
    }

    @Test
    void 層の依存は内側へ向く() {
        ArchitectureRules.層の依存は内側へ向く(BASE).check(classes);
    }

    @Test
    void コンテキスト間に循環がない() {
        ArchitectureRules.コンテキスト間に循環がない(BASE).check(classes);
    }

    @Test
    void Utilという名前のクラスを作らない() {
        ArchitectureRules.Utilという名前のクラスを作らない(BASE).check(classes);
    }

    @Test
    void リポジトリは業務の言葉で宣言する() {
        ArchitectureRules.リポジトリは業務の言葉で宣言する(BASE).check(classes);
    }

    @Test
    void ドメインにセッターを作らない() {
        ArchitectureRules.ドメインにセッターを作らない(BASE).check(classes);
    }

    @Test
    void クラスは決めたコンテキストと層に置く() {
        ArchitectureRules.クラスは決めたコンテキストと層に置く(BASE).check(classes);
    }
}
