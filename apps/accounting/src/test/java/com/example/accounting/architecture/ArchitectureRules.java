package com.example.accounting.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.methods;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.CompositeArchRule;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

/** 設計書が決めた依存の向きと禁止事項（テスト戦略 9、バックエンドアーキテクチャ 5.2・6）。 */
final class ArchitectureRules {

    /**
     * コンテキストごとの、依存してよいコンテキスト（バックエンドアーキテクチャ 6.1・6.2）。
     * 利用者・監査への依存は設計で決めていないため、必要になったときに向きを決めて足す。
     */
    private static final Map<String, Set<String>> DEPENDENCIES = Map.of(
            "master", Set.of(),
            "period", Set.of(),
            "journal", Set.of("master", "period"),
            "ledger", Set.of("journal", "master", "period"),
            "closing", Set.of("period", "journal", "ledger"),
            "statement", Set.of("ledger", "master"),
            "security", Set.of());

    private static final List<String> LAYERS =
            List.of("domain", "application", "presentation", "datasource");

    private ArchitectureRules() {
    }

    static Stream<ArchRule> すべて(String base) {
        return Stream.of(
                ドメインは他の層とフレームワークを参照しない(base),
                層の依存は内側へ向く(base),
                コンテキスト間に循環がない(base),
                コンテキストの依存は決めた向きだけ(base),
                Utilという名前のクラスを作らない(base),
                リポジトリは業務の言葉で宣言する(base),
                ドメインにセッターを作らない(base),
                クラスは決めたコンテキストと層に置く(base));
    }

    static ArchRule ドメインは他の層とフレームワークを参照しない(String base) {
        return classes()
                .that().resideInAnyPackage(base + ".*.domain..", base + ".shared..")
                .should().onlyDependOnClassesThat()
                .resideInAnyPackage("java..", base + ".*.domain..", base + ".shared..")
                .allowEmptyShould(true);
    }

    static ArchRule 層の依存は内側へ向く(String base) {
        return layeredArchitecture()
                .consideringOnlyDependenciesInLayers()
                .withOptionalLayers(true)
                .layer("presentation").definedBy(base + ".*.presentation..")
                .layer("application").definedBy(base + ".*.application..")
                .layer("datasource").definedBy(base + ".*.datasource..")
                .layer("domain").definedBy(base + ".*.domain..")
                .whereLayer("presentation").mayNotBeAccessedByAnyLayer()
                .whereLayer("datasource").mayNotBeAccessedByAnyLayer()
                .whereLayer("application").mayOnlyBeAccessedByLayers("presentation")
                .allowEmptyShould(true);
    }

    static ArchRule コンテキスト間に循環がない(String base) {
        return slices()
                .matching(base + ".(*)..")
                .should().beFreeOfCycles()
                .allowEmptyShould(true);
    }

    static ArchRule コンテキストの依存は決めた向きだけ(String base) {
        List<ArchRule> rules = DEPENDENCIES.keySet().stream()
                .map(context -> 許していないコンテキストを参照しない(base, context))
                .toList();
        return CompositeArchRule.of(rules).as("コンテキストの依存は決めた向きだけ");
    }

    private static ArchRule 許していないコンテキストを参照しない(String base, String context) {
        String[] forbidden = DEPENDENCIES.keySet().stream()
                .filter(other -> !other.equals(context))
                .filter(other -> !DEPENDENCIES.get(context).contains(other))
                .map(other -> base + "." + other + "..")
                .toArray(String[]::new);

        return noClasses()
                .that().resideInAPackage(base + "." + context + "..")
                .should().dependOnClassesThat().resideInAnyPackage(forbidden)
                .allowEmptyShould(true);
    }

    static ArchRule Utilという名前のクラスを作らない(String base) {
        return noClasses()
                .that().resideInAPackage(base + "..")
                .should().haveSimpleNameEndingWith("Util")
                .orShould().haveSimpleNameEndingWith("Utils")
                .allowEmptyShould(true);
    }

    static ArchRule リポジトリは業務の言葉で宣言する(String base) {
        return methods()
                .that().areDeclaredInClassesThat().resideInAPackage(base + ".*.domain..")
                .and().areDeclaredInClassesThat().haveSimpleNameEndingWith("リポジトリ")
                .should().haveNameNotMatching("(save|select|insert|update|delete).*")
                .allowEmptyShould(true);
    }

    static ArchRule ドメインにセッターを作らない(String base) {
        return methods()
                .that().areDeclaredInClassesThat().resideInAPackage(base + ".*.domain..")
                .should().haveNameNotMatching("set\\P{javaLowerCase}.*")
                .allowEmptyShould(true);
    }

    static ArchRule クラスは決めたコンテキストと層に置く(String base) {
        String[] allowed = Stream.concat(
                        Stream.of(base, base + ".shared.."),
                        DEPENDENCIES.keySet().stream().flatMap(context -> 層のパッケージ(base, context)))
                .toArray(String[]::new);

        return classes()
                .that().resideInAPackage(base + "..")
                .should().resideInAnyPackage(allowed);
    }

    /** 月次決算は独自の永続データを持たないため、データソース層を認めない（バックエンドアーキテクチャ 6.2）。 */
    private static Stream<String> 層のパッケージ(String base, String context) {
        return LAYERS.stream()
                .filter(layer -> !("closing".equals(context) && "datasource".equals(layer)))
                .map(layer -> base + "." + context + "." + layer + "..");
    }
}
