package com.example.salesmanagement.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.methods;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import com.example.salesmanagement.shared.annotation.livingdocument.MustSee;
import com.example.salesmanagement.shared.分類の商品の照会;
import com.example.salesmanagement.shared.案内可の顧客の照会;
import com.example.salesmanagement.shared.購買の条件;
import com.example.salesmanagement.shared.購買の条件に合う顧客の照会;
import com.example.salesmanagement.shared.顧客の氏名の照会;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.CompositeArchRule;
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

/** 設計書が決めた依存の向きと禁止事項（テスト戦略 9、アーキテクチャ 5.2）。 */
@MustSee(topic = MustSee.題材.アーキテクチャ,
        description = "依存の向きと置き場所を守る規則。破ると、テストが失敗する。")
final class ArchitectureRules {

    private static final List<String> CONTEXTS =
            List.of("product", "customer", "retail", "proposal", "sales", "security", "stock", "productplan",
                    "ecorder");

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
                .and().resideOutsideOfPackage(base + ".shared.annotation..")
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

    /**
     * 別のコンテキストを直接使ってよい向きは、決めたものだけ（ADR-015）。ほかは、shared の窓口を使う。
     * 向きを増やすときは、ADR で決めてから、この表に足す。
     */
    private static final Map<String, List<String>> 許す向き = Map.of(
            "retail", List.of("product", "sales"),
            "proposal", List.of("product"),
            "stock", List.of("product"),
            "productplan", List.of("product", "stock", "sales", "proposal"),
            "ecorder", List.of("customer"));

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

    /** 他のコンテキストの集約とエンティティの中はたどらない。必要な値は、相手が値オブジェクトで公開する。 */
    static ArchRule 他のコンテキストの集約の中をたどらない(String base) {
        return classes()
                .that().resideInAPackage(base + "..")
                .should(new ArchCondition<JavaClass>("他のコンテキストの集約・エンティティのメソッドを呼ばない") {
                    @Override
                    public void check(JavaClass 型, ConditionEvents events) {
                        String 自分 = コンテキスト(base, 型);
                        Stream.concat(
                                        型.getMethodCallsFromSelf().stream(),
                                        型.getMethodReferencesFromSelf().stream())
                                .forEach(呼び出し -> {
                                    JavaClass 相手 = 呼び出し.getTargetOwner();
                                    String 先 = コンテキスト(base, 相手);
                                    if (!自分.isEmpty() && !先.isEmpty() && !自分.equals(先)
                                            && (相手.isAnnotatedWith(AggregateRoot.class)
                                                    || 相手.isAnnotatedWith(Entity.class))) {
                                        events.add(SimpleConditionEvent.violated(型, 呼び出し.getDescription()));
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

    /**
     * 顧客の氏名の照会は、個人情報を画面に表示するための窓口なので、画面の層（と、その実装）だけが使う（ADR-015）。
     * 表示のためではない使い方（集計・書き出し・監査など）が、気づかないうちに増えないようにする。
     */
    static ArchRule 顧客の氏名の照会は画面の層だけが使う(String base) {
        return noClasses()
                .that().resideOutsideOfPackages(base + ".*.presentation..", base + ".shared..")
                .and().areNotAssignableTo(顧客の氏名の照会.class)
                .should().dependOnClassesThat().areAssignableTo(顧客の氏名の照会.class)
                .allowEmptyShould(true);
    }

    /**
     * 案内の抽出の窓口（購買の条件に合う顧客・案内可の顧客・分類の商品）は、案内の抽出（proposal の application）だけが使う
     * （ADR-017）。答える側（窓口を実装するクラス）と shared は除く。購買の記録・案内可否・商品分類の読み方が、
     * 案内の抽出以外へ広がらないようにする。
     */
    static ArchRule 案内の抽出の窓口は提案の層だけが使う(String base) {
        return noClasses()
                .that().resideOutsideOfPackages(base + ".proposal.application..", base + ".shared..")
                .and().areNotAssignableTo(購買の条件に合う顧客の照会.class)
                .and().areNotAssignableTo(案内可の顧客の照会.class)
                .and().areNotAssignableTo(分類の商品の照会.class)
                .should().dependOnClassesThat().areAssignableTo(購買の条件に合う顧客の照会.class)
                .orShould().dependOnClassesThat().areAssignableTo(案内可の顧客の照会.class)
                .orShould().dependOnClassesThat().areAssignableTo(分類の商品の照会.class)
                .allowEmptyShould(true);
    }

    /**
     * 購買の条件（値）を知ってよいのは、条件を作る proposal と、購買の側（retail の datasource。SQL に渡す道具の Mapper を含む）だけ。
     * 窓口とは別に、値の型の広がりを止める。
     */
    static ArchRule 購買の条件は案内の抽出と購買の側だけが使う(String base) {
        return noClasses()
                .that().resideOutsideOfPackages(base + ".proposal..", base + ".retail.datasource..", base + ".shared..")
                .should().dependOnClassesThat().areAssignableTo(購買の条件.class)
                .allowEmptyShould(true);
    }

    /** 窓口を実装してよいのは、答える側の層だけ。購買は retail の datasource、案内可は customer、分類の商品は product の application。 */
    static ArchRule 案内の抽出の窓口は答える側だけが実装する(String base) {
        return CompositeArchRule
                .of(実装する場所(購買の条件に合う顧客の照会.class, base + ".retail.datasource.."))
                .and(実装する場所(案内可の顧客の照会.class, base + ".customer.application.."))
                .and(実装する場所(分類の商品の照会.class, base + ".product.application.."));
    }

    private static ArchRule 実装する場所(Class<?> 窓口, String パッケージ) {
        return classes().that().implement(窓口).should().resideInAPackage(パッケージ).allowEmptyShould(true);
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

    /** 例外は DDD の語彙に当たる役割がないため、対象から外す（ADR-012）。注釈の型も業務の型ではないため外す。 */
    static ArchRule ドメインの型は役割を注釈で表す(String base) {
        return classes()
                .that().resideInAnyPackage(base + ".*.domain..", base + ".shared..")
                .and().resideOutsideOfPackage(base + ".shared.annotation..")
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
                        Stream.of(base, base + ".shared.."),
                        CONTEXTS.stream().flatMap(context ->
                                LAYERS.stream().map(layer -> base + "." + context + "." + layer + "..")))
                .toArray(String[]::new);

        // コンテキスト直下の package-info は、@BoundedContext を付けるためのもの。
        return classes()
                .that().resideInAPackage(base + "..")
                .and().doNotHaveSimpleName("package-info")
                .should().resideInAnyPackage(allowed);
    }
}
