package com.example.salesmanagement.shared.annotation.livingdocument;

import com.tngtech.archunit.core.domain.Dependency;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/** コードの印から、題材ごとの見どころのマップを作る。順序はなく、区画ごとに並べる。 */
final class サイトシーイング {

    private static final String BASE = "com.example.salesmanagement";

    private static final Pattern 画面の印の形 = Pattern.compile("\\s*// @MustSee\\((.+?)\\) (.+)");

    /** 地図の区画。全体と検査の後に、要求が入ってくる順で層を並べる。 */
    private static final List<String> 区画の順 =
            List.of("全体", "検査", "画面", "入口", "アプリケーション", "共有", "ドメイン", "データソース", "DB");

    private static final Pattern SQLの印の形 = Pattern.compile("\\s*-- @MustSee\\((.+?)\\) (.+)");

    /** 文書の置き場所と、題と、導入の文。 */
    private record 体裁(String ファイル名, String 題, String 導入, String 地図の説明) {
    }

    private static final Map<MustSee.題材, 体裁> 体裁の一覧 = Map.of(
            MustSee.題材.認証,
            new 体裁("sightseeing.md", "認証", "認証を理解するときに見る場所です。",
                    "層ごとに並べています。線は、見どころの間の依存です。"),
            MustSee.題材.アーキテクチャ,
            new 体裁("sightseeing-architecture.md", "アーキテクチャ",
                    "依存はドメインへ向きます。その形を、宣言し、検査で守っていることが分かる場所です。",
                    "全体、検査、層の順に並べています。矢印は依存の向きで、データソースからはドメインの口へ向きます。"),
            MustSee.題材.監査,
            new 体裁("sightseeing-audit.md", "監査",
                    "監査ログは、業務のコミットの後に追記します。失敗しても業務を止めず、書き換えさせません。"
                            + "それが分かる場所です。",
                    "層ごとに並べています。共有は業務の側が知る口、DB は権限です。線は、見どころの間の依存です。"));

    private static final Map<String, String> 層の区画 = Map.of(
            "presentation", "入口",
            "application", "アプリケーション",
            "domain", "ドメイン",
            "datasource", "データソース",
            "shared", "共有");

    private サイトシーイング() {
    }

    static String ファイル名(MustSee.題材 題材) {
        return 体裁の一覧.get(題材).ファイル名();
    }

    static List<見どころ> 集める(Path root, MustSee.題材 題材) {
        return Stream.of(型の印(root, 題材), パッケージの印(root, 題材), 画面の印(root, 題材), SQLの印(root, 題材))
                .flatMap(Function.identity())
                .sorted(Comparator.<見どころ>comparingInt(一件 -> 区画の順.indexOf(一件.区画()))
                        .thenComparing(見どころ::名前))
                .toList();
    }

    static String 文書(MustSee.題材 題材, List<見どころ> 一覧, String コミット, Function<場所, String> ideリンク) {
        Function<場所, String> githubリンク = ガイドツアー.githubのリンク(コミット);
        体裁 形 = 体裁の一覧.get(題材);
        StringBuilder 文書 = new StringBuilder("---\ntype: Reference\ntitle: \"サイトシーイング - ")
                .append(形.題()).append("の見どころ\"\ndescription: \"コードの印から生成する見どころのマップ。\"\n---\n")
                .append("\n# サイトシーイング: ").append(形.題()).append("の見どころ\n\n")
                .append(形.導入()).append("順序はありません。気になるところから読んでください。\n")
                .append("この文書はコードの印（`@MustSee`）から生成しています。直すときは、コードの印を直します。\n")
                .append("\n## 地図\n\n").append(形.地図の説明())
                .append("\n\n```plantuml\n").append(地図(一覧)).append("```\n");
        for (見どころ 一件 : 一覧) {
            文書.append("\n## ").append(一件.名前()).append("\n\n")
                    .append(一件.説明()).append("\n\n")
                    .append('[').append(一件.ファイル().getFileName()).append(':').append(一件.行()).append("](")
                    .append(githubリンク.apply(一件)).append(") ／ [IDE で開く](")
                    .append(ideリンク.apply(一件)).append(")\n");
            if (!一件.根拠().isEmpty()) {
                文書.append("\n根拠: ").append(一件.根拠().stream()
                        .map(番号 -> adrのリンク(番号, コミット))
                        .collect(Collectors.joining("、"))).append('\n');
            }
        }
        return 文書.toString();
    }

    private static String adrのリンク(String 番号, String コミット) {
        try (Stream<Path> ファイル = Files.list(Path.of("..", "..", "docs", "adr"))) {
            String 名前 = ファイル.map(path -> String.valueOf(path.getFileName()))
                    .filter(name -> name.startsWith(番号 + "-"))
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("ADR がありません: " + 番号));
            String パス = new URI(null, null, "docs/adr/" + 名前, null).toASCIIString();
            return "[ADR-" + 番号 + "](" + ガイドツアー.REPOSITORY + "/blob/" + コミット + '/' + パス + ')';
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } catch (URISyntaxException e) {
            throw new IllegalStateException(e);
        }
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
        依存(一覧).forEach(線 -> 地図.append(線).append('\n'));
        return 地図.append("@enduml\n").toString();
    }

    private static String 別名(String 名前) {
        return 名前.replaceAll("[ .\\-]", "_");
    }

    /** 同じ地図に載る型の間の依存だけを線にする。 */
    private static List<String> 依存(List<見どころ> 一覧) {
        List<String> 名前 = 一覧.stream().map(見どころ::名前).toList();
        return 型の一覧().stream()
                .filter(型 -> 名前.contains(型.getSimpleName()))
                .flatMap(型 -> 型.getDirectDependenciesFromSelf().stream()
                        .map(Dependency::getTargetClass)
                        .filter(先 -> !先.equals(型) && 名前.contains(先.getSimpleName()))
                        .map(先 -> 型.getSimpleName() + " --> " + 先.getSimpleName()))
                .sorted()
                .distinct()
                .toList();
    }

    /** 本体の型と、依存の向きを検査するテストの型。 */
    private static JavaClasses 型の一覧() {
        return new ClassFileImporter().importPackages(BASE);
    }

    private static Stream<見どころ> 型の印(Path root, MustSee.題材 題材) {
        return 型の一覧().stream()
                .filter(型 -> !"package-info".equals(型.getSimpleName()) && 型.isAnnotatedWith(MustSee.class))
                .filter(型 -> 型.getAnnotationOfType(MustSee.class).topic() == 題材)
                .map(型 -> {
                    String パッケージ = 型.getPackageName();
                    String 末尾 = パッケージ.substring(パッケージ.lastIndexOf('.') + 1);
                    boolean 検査 = "architecture".equals(末尾);
                    Path ファイル = root.resolve(検査 ? "src/test/java" : "src/main/java")
                            .resolve(型.getName().replace('.', '/') + ".java");
                    return new 見どころ(
                            型.getSimpleName(),
                            型.getAnnotationOfType(MustSee.class).description(),
                            検査 ? "検査" : 層の区画.get(末尾),
                            ファイル,
                            ガイドツアー.印の行(ファイル, "@MustSee"),
                            List.of());
                });
    }

    private static Stream<見どころ> パッケージの印(Path root, MustSee.題材 題材) {
        return 型の一覧().stream()
                .map(JavaClass::getPackage)
                .distinct()
                .filter(パッケージ -> パッケージ.isAnnotatedWith(MustSee.class))
                .filter(パッケージ -> パッケージ.getAnnotationOfType(MustSee.class).topic() == 題材)
                .map(パッケージ -> {
                    String 名前 = パッケージ.getName();
                    Path ファイル = root.resolve("src/main/java")
                            .resolve(名前.replace('.', '/') + "/package-info.java");
                    return new 見どころ(
                            名前.substring(名前.lastIndexOf('.') + 1) + " パッケージ",
                            パッケージ.getAnnotationOfType(MustSee.class).description(),
                            "全体",
                            ファイル,
                            ガイドツアー.印の行(ファイル, "@MustSee"),
                            パッケージ.isAnnotatedWith(根拠.class)
                                    ? List.of(パッケージ.getAnnotationOfType(根拠.class).adr())
                                    : List.of());
                });
    }

    private static Stream<見どころ> 画面の印(Path root, MustSee.題材 題材) {
        return ファイルの印(root.resolve("src/main/resources/static/js"), ".js", 画面の印の形, "画面", 題材);
    }

    private static Stream<見どころ> SQLの印(Path root, MustSee.題材 題材) {
        return ファイルの印(root.resolve("src/main/resources/db"), ".sql", SQLの印の形, "DB", 題材);
    }

    /** アノテーションを付けられないファイルは、コメントの印を読む。 */
    private static Stream<見どころ> ファイルの印(
            Path フォルダ, String 拡張子, Pattern 印の形, String 区画, MustSee.題材 題材) {
        try (Stream<Path> ファイル = Files.walk(フォルダ)) {
            return ファイル.filter(path -> path.toString().endsWith(拡張子))
                    .toList()
                    .stream()
                    .flatMap(path -> 行の見どころ(path, 印の形, 区画, 題材));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static Stream<見どころ> 行の見どころ(Path ファイル, Pattern 印の形, String 区画, MustSee.題材 題材) {
        List<String> 行 = ガイドツアー.読む(ファイル);
        return IntStream.range(0, 行.size()).boxed().flatMap(i -> {
            Matcher 印 = 印の形.matcher(行.get(i));
            return 印.matches() && 題材.name().equals(印.group(1))
                    ? Stream.of(new 見どころ(
                            String.valueOf(ファイル.getFileName()), 印.group(2), 区画, ファイル, i + 1, List.of()))
                    : Stream.empty();
        });
    }
}
