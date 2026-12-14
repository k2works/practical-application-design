package com.example.salesmanagement.tour;

import com.tngtech.archunit.core.domain.Dependency;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/** コードの印から、認証の見どころのマップを作る。順序はなく、層ごとに並べる。 */
final class サイトシーイング {

    private static final String BASE = "com.example.salesmanagement";

    private static final Pattern 画面の印の形 = Pattern.compile("\\s*// @MustSee (.+)");

    /** 地図の区画。要求が入ってくる順に並べる。 */
    private static final List<String> 区画の順 = List.of("画面", "入口", "アプリケーション", "ドメイン", "データソース");

    private static final Map<String, String> 層の区画 = Map.of(
            "presentation", "入口",
            "application", "アプリケーション",
            "domain", "ドメイン",
            "datasource", "データソース");

    private サイトシーイング() {
    }

    static List<見どころ> 集める(Path root) {
        return Stream.concat(本体の印(root), 画面の印(root))
                .sorted(Comparator.<見どころ>comparingInt(一件 -> 区画の順.indexOf(一件.区画()))
                        .thenComparing(見どころ::名前))
                .toList();
    }

    static String 文書(List<見どころ> 一覧, String コミット, Function<場所, String> ideリンク) {
        Function<場所, String> githubリンク = ガイドツアー.githubのリンク(コミット);
        StringBuilder 文書 = new StringBuilder("""
                ---
                type: Reference
                title: "サイトシーイング - 認証の見どころ"
                description: "コードの印から生成する見どころのマップ。"
                ---

                # サイトシーイング: 認証の見どころ

                認証を理解するときに見る場所です。順序はありません。気になるところから読んでください。
                この文書はコードの印（`@MustSee`）から生成しています。直すときは、コードの印を直します。

                ## 地図

                層ごとに並べています。線は、見どころの間の依存です。

                ```plantuml
                """).append(地図(一覧)).append("```\n");
        for (見どころ 一件 : 一覧) {
            文書.append("\n## ").append(一件.名前()).append("\n\n")
                    .append(一件.説明()).append("\n\n")
                    .append('[').append(一件.ファイル().getFileName()).append(':').append(一件.行()).append("](")
                    .append(githubリンク.apply(一件)).append(") ／ [IDE で開く](")
                    .append(ideリンク.apply(一件)).append(")\n");
        }
        return 文書.toString();
    }

    static String 地図(List<見どころ> 一覧) {
        StringBuilder 地図 = new StringBuilder("@startuml\nleft to right direction\n");
        区画の順.forEach(区画 -> {
            List<見どころ> 中 = 一覧.stream().filter(一件 -> 一件.区画().equals(区画)).toList();
            if (!中.isEmpty()) {
                地図.append("package \"").append(区画).append("\" {\n");
                中.forEach(一件 -> 地図.append("  rectangle \"").append(一件.名前()).append("\" as ")
                        .append(別名(一件.名前())).append('\n'));
                地図.append("}\n");
            }
        });
        依存().forEach(線 -> 地図.append(線).append('\n'));
        return 地図.append("@enduml\n").toString();
    }

    private static String 別名(String 名前) {
        return 名前.replace('.', '_');
    }

    private static List<String> 依存() {
        List<JavaClass> 型の一覧 = 印の付いた型();
        return 型の一覧.stream()
                .flatMap(型 -> 型.getDirectDependenciesFromSelf().stream()
                        .map(Dependency::getTargetClass)
                        .filter(先 -> !先.equals(型) && 型の一覧.contains(先))
                        .map(先 -> 型.getSimpleName() + " --> " + 先.getSimpleName()))
                .sorted()
                .distinct()
                .toList();
    }

    private static List<JavaClass> 印の付いた型() {
        JavaClasses 型の一覧 = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages(BASE);
        return 型の一覧.stream().filter(型 -> 型.isAnnotatedWith(MustSee.class)).toList();
    }

    private static Stream<見どころ> 本体の印(Path root) {
        return 印の付いた型().stream().map(型 -> {
            Path ファイル = root.resolve("src/main/java").resolve(型.getName().replace('.', '/') + ".java");
            String パッケージ = 型.getPackageName();
            return new 見どころ(
                    型.getSimpleName(),
                    型.getAnnotationOfType(MustSee.class).description(),
                    層の区画.get(パッケージ.substring(パッケージ.lastIndexOf('.') + 1)),
                    ファイル,
                    ガイドツアー.印の行(ファイル, "@MustSee"));
        });
    }

    private static Stream<見どころ> 画面の印(Path root) {
        try (Stream<Path> ファイル = Files.walk(root.resolve("src/main/resources/static/js"))) {
            return ファイル.filter(path -> path.toString().endsWith(".js"))
                    .toList()
                    .stream()
                    .flatMap(サイトシーイング::画面の見どころ);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static Stream<見どころ> 画面の見どころ(Path ファイル) {
        List<String> 行 = ガイドツアー.読む(ファイル);
        return IntStream.range(0, 行.size()).boxed().flatMap(i -> {
            Matcher 印 = 画面の印の形.matcher(行.get(i));
            return 印.matches()
                    ? Stream.of(new 見どころ(
                            String.valueOf(ファイル.getFileName()), 印.group(1), "画面", ファイル, i + 1))
                    : Stream.empty();
        });
    }
}
