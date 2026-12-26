package com.example.accounting.architecture;

import static org.assertj.core.api.Assertions.assertThat;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.lang.ArchRule;
import java.util.function.Function;
import org.junit.jupiter.api.Test;

/** 規則が違反を検出できることを、違反を含む見本で確かめる。 */
class ArchitectureRulesTest {

    private static final String SAMPLE = "com.example.accounting.architecture.sample.";

    @Test
    void ドメインがフレームワークを参照すると違反になる() {
        違反を検出する("framework", ArchitectureRules::ドメインは他の層とフレームワークを参照しない);
    }

    @Test
    void アプリケーション層が画面の層を参照すると違反になる() {
        違反を検出する("layer", ArchitectureRules::層の依存は内側へ向く);
    }

    @Test
    void 仕訳と元帳が循環すると違反になる() {
        違反を検出する("cycle", ArchitectureRules::コンテキスト間に循環がない);
    }

    @Test
    void 仕訳が元帳を参照すると違反になる() {
        違反を検出する("direction", ArchitectureRules::コンテキストの依存は決めた向きだけ);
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
    void 知らないコンテキストに置いたクラスは違反になる() {
        違反を検出する("misplaced", ArchitectureRules::クラスは決めたコンテキストと層に置く);
    }

    @Test
    void 月次決算がデータソースを持つと違反になる() {
        違反を検出する("closingstate", ArchitectureRules::クラスは決めたコンテキストと層に置く);
    }

    @Test
    void 役割の注釈がないドメインの型は違反になる() {
        違反を検出する("unannotated", ArchitectureRules::ドメインの型は役割を注釈で表す);
    }

    @Test
    void 層のパッケージに輪の宣言がないと違反になる() {
        違反を検出する("unannotated", ArchitectureRules::層のパッケージは輪を宣言する);
    }

    @Test
    void ドメインの輪が外側の輪に依存すると違反になる() {
        違反を検出する("onion", base -> ArchitectureRules.輪の依存は内側へ向く());
    }

    @Test
    void 集約が別の集約を直接持つと違反になる() {
        違反を検出する("aggregate", base -> ArchitectureRules.集約は識別子で参照する());
    }

    @Test
    void 識別子のない集約ルートは違反になる() {
        違反を検出する("noidentity", base -> ArchitectureRules.集約は識別子で参照する());
    }

    @Test
    void ドメインで金額を直接計算すると違反になる() {
        違反を検出する("calculation", ArchitectureRules::金額の計算は金額の値だけが行う);
    }

    @Test
    void 記録を変える処理が監査に残さないと違反になる() {
        違反を検出する("unaudited", ArchitectureRules::記録を変える処理は監査に残す);
    }

    @Test
    void 監査の漏れは_操作ごとに見つける() {
        String base = SAMPLE + "unaudited";
        JavaClasses classes = new ClassFileImporter().importPackages(base);

        String 違反 = String.join("\n", ArchitectureRules.記録を変える処理は監査に残す(base)
                .evaluate(classes).getFailureReport().getDetails());

        assertThat(違反).contains("取引先の登録.登録する", "取引先の変更.無効にする", "取引先の締め.締める", "失敗の記録.数える")
                .doesNotContain("取引先の変更.変更する");
    }

    @Test
    void 設計どおりの依存は違反にならない() {
        String base = SAMPLE + "valid";
        JavaClasses classes = new ClassFileImporter().importPackages(base);

        assertThat(classes).isNotEmpty();
        ArchitectureRules.すべて(base).forEach(rule -> rule.check(classes));
    }

    private void 違反を検出する(String sample, Function<String, ArchRule> rule) {
        String base = SAMPLE + sample;
        JavaClasses classes = new ClassFileImporter().importPackages(base);

        assertThat(classes).isNotEmpty();
        assertThat(rule.apply(base).evaluate(classes).hasViolation()).isTrue();
    }
}
