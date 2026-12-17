package com.example.salesmanagement.architecture;

import static org.assertj.core.api.Assertions.assertThat;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.lang.ArchRule;
import java.util.function.Function;
import java.util.stream.Stream;
import org.jmolecules.archunit.JMoleculesArchitectureRules;
import org.jmolecules.archunit.JMoleculesDddRules;
import org.junit.jupiter.api.Test;

/** 規則が違反を検出できることを、違反を含む見本で確かめる。 */
class ArchitectureRulesTest {

    private static final String SAMPLE = "com.example.salesmanagement.architecture.sample.";

    @Test
    void ドメインがフレームワークを参照すると違反になる() {
        違反を検出する("framework", ArchitectureRules::ドメインは他の層とフレームワークを参照しない);
    }

    @Test
    void アプリケーション層が画面の層を参照すると違反になる() {
        違反を検出する("layer", ArchitectureRules::層の依存は内側へ向く);
    }

    @Test
    void コンテキストが循環すると違反になる() {
        違反を検出する("cycle", ArchitectureRules::コンテキスト間に循環がない);
    }

    @Test
    void 決めていない向きでコンテキストを直接参照すると違反になる() {
        違反を検出する("direction", ArchitectureRules::コンテキストの依存は決めた向きだけ);
    }

    @Test
    void 決めた向きの直接参照は違反にならない() {
        String base = SAMPLE + "direction";
        JavaClasses classes = new ClassFileImporter().importPackages(base + ".retail");

        assertThat(classes).isNotEmpty();
        ArchitectureRules.コンテキストの依存は決めた向きだけ(base).check(classes);
    }

    @Test
    void Utilという名前のクラスは違反になる() {
        違反を検出する("util", ArchitectureRules::Utilという名前のクラスを作らない);
    }

    @Test
    void リポジトリのsaveは違反になる() {
        違反を検出する("repository", ArchitectureRules::リポジトリは業務の言葉で宣言する);
    }

    @Test
    void ドメインのセッターは違反になる() {
        違反を検出する("setter", ArchitectureRules::ドメインにセッターを作らない);
    }

    @Test
    void 画面の層以外が顧客の氏名の照会を使うと違反になる() {
        違反を検出する("namelookup", ArchitectureRules::顧客の氏名の照会は画面の層だけが使う);
    }

    @Test
    void 提案の層以外が案内の抽出の窓口を使うと違反になる() {
        違反を検出する("noticelookup", ArchitectureRules::案内の抽出の窓口は提案の層だけが使う);
    }

    @Test
    void 購買の条件を提案と購買の側以外が使うと違反になる() {
        違反を検出する("conditionuse", ArchitectureRules::購買の条件は案内の抽出と購買の側だけが使う);
    }

    @Test
    void 窓口を答える側以外が実装すると違反になる() {
        違反を検出する("windowimpl", ArchitectureRules::案内の抽出の窓口は答える側だけが実装する);
    }

    @Test
    void 知らないコンテキストに置いたクラスは違反になる() {
        違反を検出する("misplaced", ArchitectureRules::クラスは決めたコンテキストと層に置く);
    }

    @Test
    void 役割の注釈がないドメインの型は違反になる() {
        違反を検出する("unannotated", ArchitectureRules::ドメインの型は役割を注釈で表す);
    }

    @Test
    void 層のパッケージに輪の宣言がないと違反になる() {
        違反を検出する("noring", ArchitectureRules::層のパッケージは輪を宣言する);
    }

    @Test
    void ドメインの輪が外側の輪に依存すると違反になる() {
        違反を検出する("onion", base -> JMoleculesArchitectureRules.ensureOnionSimple());
    }

    @Test
    void 集約が別の集約を直接持つと違反になる() {
        違反を検出する("aggregate", base -> JMoleculesDddRules.all());
    }

    @Test
    void 識別子のない集約ルートは違反になる() {
        違反を検出する("noidentity", base -> JMoleculesDddRules.all());
    }

    @Test
    void 設計どおりの依存は違反にならない() {
        String base = SAMPLE + "valid";
        JavaClasses classes = new ClassFileImporter().importPackages(base);

        assertThat(classes).isNotEmpty();
        Stream.of(
                        ArchitectureRules.ドメインは他の層とフレームワークを参照しない(base),
                        ArchitectureRules.層の依存は内側へ向く(base),
                        ArchitectureRules.コンテキスト間に循環がない(base),
                        ArchitectureRules.クラスは決めたコンテキストと層に置く(base))
                .forEach(rule -> rule.check(classes));
    }

    private void 違反を検出する(String sample, Function<String, ArchRule> rule) {
        String base = SAMPLE + sample;
        JavaClasses classes = new ClassFileImporter().importPackages(base);

        assertThat(classes).isNotEmpty();
        assertThat(rule.apply(base).evaluate(classes).hasViolation()).isTrue();
    }
}
