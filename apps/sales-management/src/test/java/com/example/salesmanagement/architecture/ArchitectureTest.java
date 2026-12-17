package com.example.salesmanagement.architecture;

import static org.assertj.core.api.Assertions.assertThat;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.jmolecules.archunit.JMoleculesArchitectureRules;
import org.jmolecules.archunit.JMoleculesDddRules;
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
    void コンテキストの依存は決めた向きだけ() {
        ArchitectureRules.コンテキストの依存は決めた向きだけ(BASE).check(classes);
    }

    @Test
    void 顧客の氏名の照会は画面の層だけが使う() {
        ArchitectureRules.顧客の氏名の照会は画面の層だけが使う(BASE).check(classes);
    }

    @Test
    void 案内の抽出の窓口は提案の層だけが使う() {
        ArchitectureRules.案内の抽出の窓口は提案の層だけが使う(BASE).check(classes);
    }

    @Test
    void 購買の条件は案内の抽出と購買の側だけが使う() {
        ArchitectureRules.購買の条件は案内の抽出と購買の側だけが使う(BASE).check(classes);
    }

    @Test
    void 案内の抽出の窓口は答える側だけが実装する() {
        ArchitectureRules.案内の抽出の窓口は答える側だけが実装する(BASE).check(classes);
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
    void ドメインの型は役割を注釈で表す() {
        ArchitectureRules.ドメインの型は役割を注釈で表す(BASE).check(classes);
    }

    @Test
    void 他のコンテキストはドメインだけを参照する() {
        ArchitectureRules.他のコンテキストはドメインだけを参照する(BASE).check(classes);
    }

    @Test
    void 他のコンテキストの集約の中をたどらない() {
        ArchitectureRules.他のコンテキストの集約の中をたどらない(BASE).check(classes);
    }

    /** 集約どうしは識別子で参照する。集約ルートとエンティティは識別子を持つ。 */
    @Test
    void 集約は識別子を持ち識別子で参照する() {
        JMoleculesDddRules.all().check(classes);
    }

    @Test
    void 層のパッケージはオニオンの輪を宣言する() {
        ArchitectureRules.層のパッケージは輪を宣言する(BASE).check(classes);
    }

    @Test
    void 内側の輪は外側の輪に依存しない() {
        JMoleculesArchitectureRules.ensureOnionSimple().check(classes);
    }

    @Test
    void クラスは決めたコンテキストと層に置く() {
        ArchitectureRules.クラスは決めたコンテキストと層に置く(BASE).check(classes);
    }
}
