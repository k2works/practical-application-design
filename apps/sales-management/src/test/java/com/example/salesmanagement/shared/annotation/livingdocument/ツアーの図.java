package com.example.salesmanagement.shared.annotation.livingdocument;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaMethod;
import com.tngtech.archunit.core.domain.JavaMethodCall;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;

/**
 * 順路の型の呼び出し関係を、コンパイルしたコードから取り出して図にする。
 * 分岐と例外は追わず、呼び出しは行の順に並べる。
 */
final class ツアーの図 {

    private static final String BASE = "com.example.salesmanagement";

    private static final List<String> 役割 =
            List.of("AggregateRoot", "Repository", "Service", "RestController", "Component");

    private final List<JavaClass> 順路の型;

    private final List<呼び出し> 一覧 = new ArrayList<>();

    private final Set<String> 辿った操作 = new HashSet<>();

    private ツアーの図(List<JavaClass> 順路の型) {
        this.順路の型 = 順路の型;
        入口から辿る();
    }

    static ツアーの図 コードから() {
        return new ツアーの図(new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages(BASE)
                .stream()
                .filter(型 -> 型.isAnnotatedWith(GuidedTour.class))
                .sorted(Comparator.comparingInt(ツアーの図::順番))
                .toList());
    }

    List<呼び出し> 呼び出し() {
        return List.copyOf(一覧);
    }

    /** 最初の画面の島は、入口の操作を呼ぶ。 */
    String シーケンス図() {
        Map<String, String> 参加者 = new LinkedHashMap<>();
        参加者.put("画面の島", "p0");
        一覧.forEach(呼び -> Stream.of(呼び.元(), 呼び.先())
                .forEach(名前 -> 参加者.putIfAbsent(名前, "p" + 参加者.size())));
        StringBuilder 図 = new StringBuilder("@startuml\n");
        参加者.forEach((名前, 別名) -> 図.append("participant \"").append(名前).append("\" as ").append(別名).append('\n'));
        図.append("p0 -> p1 : ").append(一覧.get(0).操作()).append('\n');
        一覧.forEach(呼び -> 図.append(参加者.get(呼び.元())).append(" -> ").append(参加者.get(呼び.先()))
                .append(" : ").append(呼び.操作()).append('\n'));
        return 図.append("@enduml\n").toString();
    }

    String クラス図() {
        Map<String, Set<String>> 操作 = new LinkedHashMap<>();
        Set<String> 関係 = new LinkedHashSet<>();
        for (呼び出し 呼び : 一覧) {
            操作.computeIfAbsent(呼び.元(), 名前 -> new LinkedHashSet<>());
            操作.computeIfAbsent(呼び.経由(), 名前 -> new LinkedHashSet<>()).add(呼び.操作());
            関係.add(呼び.元() + " --> " + 呼び.経由());
            if (!呼び.経由().equals(呼び.先())) {
                操作.computeIfAbsent(呼び.先(), 名前 -> new LinkedHashSet<>());
                関係.add(呼び.経由() + " <|.. " + 呼び.先());
            }
        }
        StringBuilder 図 = new StringBuilder("@startuml\nleft to right direction\nhide empty members\n");
        操作.forEach((名前, 一つの型の操作) -> 図.append(型の宣言(名前, 一つの型の操作)));
        関係.forEach(線 -> 図.append(線).append('\n'));
        return 図.append("@enduml\n").toString();
    }

    private String 型の宣言(String 名前, Set<String> 操作) {
        JavaClass 型 = 型(名前);
        StringBuilder 宣言 = new StringBuilder(型.isInterface() ? "interface" : "class")
                .append(" \"").append(名前).append("\" as ").append(名前);
        役割.stream()
                .filter(役 -> 型.getAnnotations().stream()
                        .anyMatch(注釈 -> 注釈.getRawType().getSimpleName().equals(役)))
                .findFirst()
                .ifPresent(役 -> 宣言.append(" <<").append(役).append(">>"));
        宣言.append(" {\n");
        操作.forEach(一つ -> 宣言.append("  +").append(一つ).append("()\n"));
        return 宣言.append("}\n").toString();
    }

    private JavaClass 型(String 名前) {
        return 順路の型.stream()
                .flatMap(型 -> Stream.concat(Stream.of(型), 型.getRawInterfaces().stream()))
                .filter(型 -> 型.getSimpleName().equals(名前))
                .findFirst()
                .orElseThrow();
    }

    /** 入口は、順路の最初の型のうち、順路の型を呼ぶ操作。 */
    private void 入口から辿る() {
        JavaClass 最初 = 順路の型.get(0);
        最初.getMethods().stream()
                .filter(操作 -> 操作.getMethodCallsFromSelf().stream()
                        .anyMatch(呼び -> 実装(呼び.getTargetOwner()).isPresent()))
                .forEach(操作 -> 辿る(最初, 操作));
    }

    private void 辿る(JavaClass 型, JavaMethod 操作) {
        if (!辿った操作.add(操作.getFullName())) {
            return;
        }
        // 同じ行の呼び出しは、順番の小さい型を先にする（引数の呼び出しが先に実行される）。
        操作.getMethodCallsFromSelf().stream()
                .sorted(Comparator.comparingInt(JavaMethodCall::getLineNumber)
                        .thenComparingInt(呼び -> 実装(呼び.getTargetOwner()).map(ツアーの図::順番).orElse(0))
                        .thenComparing(JavaMethodCall::getName))
                .forEach(呼び -> 一件を辿る(型, 呼び));
    }

    private void 一件を辿る(JavaClass 型, JavaMethodCall 呼び) {
        if (呼び.getTargetOwner().equals(型)) {
            同じ名前の操作(型, 呼び.getName()).forEach(中 -> 辿る(型, 中));
            return;
        }
        実装(呼び.getTargetOwner()).ifPresent(先 -> {
            呼び出し 一件 = new 呼び出し(
                    型.getSimpleName(), 先.getSimpleName(), 呼び.getTargetOwner().getSimpleName(), 呼び.getName());
            if (!一覧.contains(一件)) {
                一覧.add(一件);
                同じ名前の操作(先, 呼び.getName()).forEach(次 -> 辿る(先, 次));
            }
        });
    }

    /** 呼び先が順路の型か、順路の型が実装するインターフェースなら、その型。 */
    private Optional<JavaClass> 実装(JavaClass 呼び先) {
        return 順路の型.stream()
                .filter(型 -> 型.equals(呼び先) || 呼び先.isInterface() && 型.getRawInterfaces().contains(呼び先))
                .findFirst();
    }

    private static List<JavaMethod> 同じ名前の操作(JavaClass 型, String 名前) {
        return 型.getMethods().stream().filter(操作 -> 操作.getName().equals(名前)).toList();
    }

    private static int 順番(JavaClass 型) {
        return 型.getAnnotationOfType(GuidedTour.class).rank();
    }
}
