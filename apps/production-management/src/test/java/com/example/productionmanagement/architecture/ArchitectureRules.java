package com.example.productionmanagement.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.methods;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import java.lang.annotation.Annotation;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.jmolecules.architecture.onion.simplified.ApplicationRing;
import org.jmolecules.architecture.onion.simplified.DomainRing;
import org.jmolecules.architecture.onion.simplified.InfrastructureRing;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Entity;
import org.jmolecules.ddd.annotation.Repository;
import org.jmolecules.ddd.annotation.Service;
import org.jmolecules.ddd.annotation.ValueObject;

/** 設計書が決めた依存の向きと禁止事項（バックエンドアーキテクチャ 6、テスト戦略 9）。 */
final class ArchitectureRules {

    private static final List<String> CONTEXTS =
            List.of("master", "sales", "planning", "production", "quality",
                    "inventory", "shipping", "metrics", "identity", "material", "demand", "diemaking", "export",
            "skill");

    private static final List<String> LAYERS =
            List.of("domain", "application", "presentation", "datasource");

    private ArchitectureRules() {
    }

    static ArchRule ドメインは他の層とフレームワークを参照しない(String base) {
        return classes()
                .that().resideInAnyPackage(base + ".*.domain..", base + ".shared..")
                .should().onlyDependOnClassesThat()
                .resideInAnyPackage(
                        "java..", "org.jmolecules.ddd.annotation..", "org.jmolecules.architecture.onion..",
                        base + ".*.domain..", base + ".shared..")
                .allowEmptyShould(true);
    }

    /** 層のパッケージは、層に対応するオニオンの輪を宣言する。共有の型はドメインの輪に置く。 */
    static ArchRule 層のパッケージは輪を宣言する(String base) {
        Map<String, Class<? extends Annotation>> 輪 = Map.of(
                "domain", DomainRing.class,
                "shared", DomainRing.class,
                "application", ApplicationRing.class,
                "presentation", InfrastructureRing.class,
                "datasource", InfrastructureRing.class);
        return classes()
                .that().resideInAnyPackage(base + ".*.domain..", base + ".*.application..",
                        base + ".*.presentation..", base + ".*.datasource..", base + ".shared..")
                .should(new ArchCondition<JavaClass>("層に対応するオニオンの輪を宣言したパッケージにある") {
                    @Override
                    public void check(JavaClass 型, ConditionEvents events) {
                        String パッケージ = 型.getPackageName();
                        Class<? extends Annotation> 期待 = 輪.get(パッケージ.substring(パッケージ.lastIndexOf('.') + 1));
                        if (期待 == null || !型.getPackage().isAnnotatedWith(期待)) {
                            events.add(SimpleConditionEvent.violated(型, 型.getName() + " の輪の宣言がありません"));
                        }
                    }
                })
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

    /** 他のコンテキストは、相手の domain の層だけを参照する。 */
    static ArchRule 他のコンテキストはドメインだけを参照する(String base) {
        return classes()
                .that().resideInAPackage(base + "..")
                .should(new ArchCondition<JavaClass>("他のコンテキストは domain の層だけを参照する") {
                    @Override
                    public void check(JavaClass 型, ConditionEvents events) {
                        String 自分 = コンテキスト(base, 型);
                        型.getDirectDependenciesFromSelf().forEach(依存 -> {
                            JavaClass 相手 = 依存.getTargetClass().getBaseComponentType();
                            String 先 = コンテキスト(base, 相手);
                            if (!自分.isEmpty() && !先.isEmpty() && !自分.equals(先)
                                    && !相手.getPackageName().startsWith(base + "." + 先 + ".domain")) {
                                events.add(SimpleConditionEvent.violated(型, 依存.getDescription()));
                            }
                        });
                    }
                })
                .allowEmptyShould(true);
    }

    /** 参照してよいコンテキスト（バックエンドアーキテクチャ 6.3）。向きを増やすときは、設計を直してからこの表に足す。 */
    private static final Map<String, List<String>> 許す向き = Map.ofEntries(
            Map.entry("sales", List.of("master")),
            Map.entry("inventory", List.of("master")),
            Map.entry("material", List.of("master", "production")),
            Map.entry("demand", List.of("master", "sales")),
            Map.entry("diemaking", List.of("master")),
            Map.entry("export", List.of()),
            Map.entry("skill", List.of("master")),
            Map.entry("planning", List.of("sales", "inventory", "master")),
            Map.entry("production", List.of("planning", "master")),
            Map.entry("quality", List.of("production", "planning", "inventory", "sales", "master")),
            Map.entry("shipping", List.of("sales", "inventory", "master")),
            Map.entry("metrics", List.of("master", "sales", "planning", "production", "quality",
                    "inventory", "shipping")));

    static ArchRule コンテキストの依存は決めた向きだけ(String base) {
        return classes()
                .that().resideInAPackage(base + "..")
                .should(new ArchCondition<JavaClass>("別のコンテキストを直接使うのは、決めた向きだけ") {
                    @Override
                    public void check(JavaClass 型, ConditionEvents events) {
                        String 自分 = コンテキスト(base, 型);
                        型.getDirectDependenciesFromSelf().forEach(依存 -> {
                            String 先 = コンテキスト(base, 依存.getTargetClass().getBaseComponentType());
                            if (!自分.isEmpty() && !先.isEmpty() && !自分.equals(先)
                                    && !許す向き.getOrDefault(自分, List.of()).contains(先)) {
                                events.add(SimpleConditionEvent.violated(型,
                                        自分 + " から " + 先 + " への直接の参照は、決めた向きにない: " + 依存.getDescription()));
                            }
                        });
                    }
                })
                .allowEmptyShould(true);
    }

    /** base の直下のコンテキスト名。コンテキストに属さない型は空。 */
    private static String コンテキスト(String base, JavaClass 型) {
        String パッケージ = 型.getPackageName();
        if (!パッケージ.startsWith(base + ".")) {
            return "";
        }
        String 直下 = パッケージ.substring(base.length() + 1).split("\\.")[0];
        return CONTEXTS.contains(直下) ? 直下 : "";
    }

    static ArchRule コンテキスト間に循環がない(String base) {
        return slices()
                .matching(base + ".(*)..")
                .should().beFreeOfCycles()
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

    /** 例外は DDD の語彙に当たる役割がないため、対象から外す。 */
    static ArchRule ドメインの型は役割を注釈で表す(String base) {
        return classes()
                .that().resideInAnyPackage(base + ".*.domain..", base + ".shared..")
                .and().areTopLevelClasses()
                .and().areNotAssignableTo(Throwable.class)
                .and().doNotHaveSimpleName("package-info")
                .should().beAnnotatedWith(AggregateRoot.class)
                .orShould().beAnnotatedWith(Entity.class)
                .orShould().beAnnotatedWith(ValueObject.class)
                .orShould().beAnnotatedWith(Repository.class)
                .orShould().beAnnotatedWith(Service.class)
                .allowEmptyShould(true);
    }

    static ArchRule クラスは決めたコンテキストと層に置く(String base) {
        String[] allowed = Stream.concat(
                        // 移行用タスクは、業務のコンテキストに属さない別の起動口。
                        Stream.of(base, base + ".shared..", base + ".migration"),
                        CONTEXTS.stream().flatMap(context ->
                                LAYERS.stream().map(layer -> base + "." + context + "." + layer + "..")))
                .toArray(String[]::new);

        // コンテキストの直下に置けるのは、@BoundedContext を付ける package-info だけ。
        return classes()
                .that().resideInAPackage(base + "..")
                .and().doNotHaveSimpleName("package-info")
                .should().resideInAnyPackage(allowed);
    }
}
