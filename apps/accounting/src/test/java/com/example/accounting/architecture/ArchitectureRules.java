package com.example.accounting.architecture;

import static com.tngtech.archunit.core.domain.JavaCall.Predicates.target;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.type;
import static com.tngtech.archunit.core.domain.properties.HasName.Predicates.nameMatching;
import static com.tngtech.archunit.core.domain.properties.HasOwner.Predicates.With.owner;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.methods;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import com.tngtech.archunit.core.domain.JavaCall;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaCodeUnit;
import com.tngtech.archunit.core.domain.JavaMethod;
import com.tngtech.archunit.core.domain.JavaMethodReference;
import com.tngtech.archunit.core.domain.JavaModifier;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.CompositeArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import java.lang.annotation.Annotation;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import org.jmolecules.archunit.JMoleculesArchitectureRules;
import org.jmolecules.archunit.JMoleculesDddRules;
import org.jmolecules.architecture.onion.simplified.ApplicationRing;
import org.jmolecules.architecture.onion.simplified.DomainRing;
import org.jmolecules.architecture.onion.simplified.InfrastructureRing;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Entity;
import org.jmolecules.ddd.annotation.Repository;
import org.jmolecules.ddd.annotation.Service;
import org.jmolecules.ddd.annotation.ValueObject;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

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

    private static final Map<String, Class<? extends Annotation>> RINGS = Map.of(
            "domain", DomainRing.class,
            "shared", DomainRing.class,
            "application", ApplicationRing.class,
            "presentation", InfrastructureRing.class,
            "datasource", InfrastructureRing.class);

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
                クラスは決めたコンテキストと層に置く(base),
                ドメインの型は役割を注釈で表す(base),
                層のパッケージは輪を宣言する(base),
                輪の依存は内側へ向く(),
                集約は識別子で参照する(),
                金額の計算は金額の値だけが行う(base),
                記録を変える処理は監査に残す(base));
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
                .and().doNotHaveSimpleName("package-info")
                .should().resideInAnyPackage(allowed);
    }

    /** 例外は、当たる役割がないため対象から外す（ADR-010）。 */
    static ArchRule ドメインの型は役割を注釈で表す(String base) {
        return classes()
                .that().resideInAnyPackage(base + ".*.domain..", base + ".shared..")
                .and().areTopLevelClasses().and().areNotAnnotations()
                .and().areNotAssignableTo(Throwable.class)
                .and().doNotHaveSimpleName("package-info")
                .should().beAnnotatedWith(AggregateRoot.class)
                .orShould().beAnnotatedWith(Entity.class)
                .orShould().beAnnotatedWith(ValueObject.class)
                .orShould().beAnnotatedWith(Repository.class)
                .orShould().beAnnotatedWith(Service.class)
                .allowEmptyShould(true);
    }

    /** 層のパッケージは、層に対応するオニオンの輪を宣言する。共有カーネルはドメインの輪に置く。 */
    static ArchRule 層のパッケージは輪を宣言する(String base) {
        return classes()
                .that().resideInAnyPackage(base + ".*.domain..", base + ".*.application..",
                        base + ".*.presentation..", base + ".*.datasource..", base + ".shared..")
                .should(new ArchCondition<JavaClass>("層に対応するオニオンの輪を宣言したパッケージにある") {
                    @Override
                    public void check(JavaClass type, ConditionEvents events) {
                        String name = type.getPackageName();
                        Class<? extends Annotation> ring = RINGS.get(name.substring(name.lastIndexOf('.') + 1));
                        if (ring == null || !type.getPackage().isAnnotatedWith(ring)) {
                            events.add(SimpleConditionEvent.violated(type, type.getName() + " の輪の宣言がありません"));
                        }
                    }
                })
                .allowEmptyShould(true);
    }

    private static final String 金額の計算の操作 =
            "add|subtract|multiply|divide.*|negate|abs|setScale|round|remainder|pow";

    /** 丸めと円未満の扱いを 1 か所に集める（ドメインモデル設計 6.1）。 */
    static ArchRule 金額の計算は金額の値だけが行う(String base) {
        return noClasses()
                .that().resideInAnyPackage(base + ".*.domain..", base + ".shared..")
                .and().doNotHaveFullyQualifiedName(base + ".shared.金額")
                .should().callMethodWhere(target(owner(type(BigDecimal.class)))
                        .and(target(nameMatching(金額の計算の操作))))
                .as("金額の計算は、金額の値だけが行う")
                .allowEmptyShould(true);
    }

    /**
     * 監査に残さない操作（ADR-012）。下書きは残高に影響せず、確定で残る。初期パスワードは起動時にシステムが設定する。
     */
    private static final Set<String> 監査に残さない操作 = Set.of("下書きの登録.登録する", "初期パスワードの設定.設定する");

    /** 残し忘れを見つける。記録を変える公開の操作ごとに、直接か、アプリケーション層の呼び出す先で、監査の窓口を使うこと。 */
    static ArchRule 記録を変える処理は監査に残す(String base) {
        return classes()
                .that().resideInAPackage(base + ".*.application..")
                .should(new ArchCondition<JavaClass>("記録を変える操作ごとに、監査の窓口に届く") {
                    @Override
                    public void check(JavaClass type, ConditionEvents events) {
                        type.getMethods().stream()
                                .filter(ArchitectureRules::記録を変える)
                                .filter(method -> !監査に残さない操作.contains(呼び名(method)))
                                .filter(method -> !監査に届く(method, base, new HashSet<>()))
                                .forEach(method -> events.add(SimpleConditionEvent.violated(
                                        method, 呼び名(method) + " が監査に残しません")));
                    }
                })
                .allowEmptyShould(true);
    }

    private static String 呼び名(JavaMethod method) {
        return method.getOwner().getSimpleName() + "." + method.getName();
    }

    /**
     * 読み取り専用でない公開の操作。クラスに付けたトランザクションも対象にする。
     * 呼び出す側のトランザクションに加わるだけの操作（MANDATORY）は、呼び出す側で確かめる。
     */
    private static boolean 記録を変える(JavaMethod method) {
        if (!method.getModifiers().contains(JavaModifier.PUBLIC)) {
            return false;
        }
        return method.tryGetAnnotationOfType(Transactional.class)
                .or(() -> method.getOwner().tryGetAnnotationOfType(Transactional.class))
                .filter(transaction -> !transaction.readOnly()
                        && transaction.propagation() != Propagation.MANDATORY)
                .isPresent();
    }

    private static boolean 監査に届く(JavaCodeUnit unit, String base, Set<JavaCodeUnit> 調べた) {
        if (!調べた.add(unit)) {
            return false;
        }
        return Stream.concat(
                        unit.getCallsFromSelf().stream().map(JavaCall::getTarget),
                        unit.getMethodReferencesFromSelf().stream().map(JavaMethodReference::getTarget))
                .anyMatch(呼び先 -> 呼び先.getOwner().getName().equals(base + ".shared.監査ログ")
                        || 呼び先.getOwner().getPackageName().startsWith(base + ".")
                                && 呼び先.getOwner().getPackageName().contains(".application")
                                && 呼び先.resolveMember()
                                        .filter(member -> member instanceof JavaCodeUnit next
                                                && 監査に届く(next, base, 調べた))
                                        .isPresent());
    }

    static ArchRule 輪の依存は内側へ向く() {
        return JMoleculesArchitectureRules.ensureOnionSimple();
    }

    /** 集約は識別子を持ち、別の集約を直接持たない（ドメインモデル設計 5）。 */
    static ArchRule 集約は識別子で参照する() {
        return JMoleculesDddRules.all();
    }

    /** 月次決算は独自の永続データを持たないため、データソース層を認めない（バックエンドアーキテクチャ 6.2）。 */
    private static Stream<String> 層のパッケージ(String base, String context) {
        return LAYERS.stream()
                .filter(layer -> !("closing".equals(context) && "datasource".equals(layer)))
                .map(layer -> base + "." + context + "." + layer + "..");
    }
}
