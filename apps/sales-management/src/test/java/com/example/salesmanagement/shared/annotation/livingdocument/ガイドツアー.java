package com.example.salesmanagement.shared.annotation.livingdocument;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/** コードの印から、順路の文書を作る。 */
final class ガイドツアー {

    private static final String BASE = "com.example.salesmanagement";

    static final String REPOSITORY = "https://github.com/k2works/practical-application-design";

    private static final String APP = "apps/sales-management";

    /** IDE で開いているプロジェクトの名前。 */
    private static final String PROJECT = "practical-application-design";

    /** 画面の JavaScript にはアノテーションを付けられないので、同じ形のコメントを読む。 */
    private static final Pattern 画面の印の形 = Pattern.compile("\\s*// @GuidedTour\\(rank = (\\d+)\\) (.+)");

    private ガイドツアー() {
    }

    /**
     * 引数は、出力先のファイル、GitHub のリンクが指すコミット、IDE で開くリンクの形（relative か url）。
     * 手元の版は relative。IDE の Markdown プレビューは、ファイルへの相対リンクなら開ける。
     */
    public static void main(String[] args) throws IOException {
        Path 出力 = Path.of(args[0]).toAbsolutePath();
        Path フォルダ = Objects.requireNonNull(出力.getParent(), "出力先のフォルダ");
        Files.createDirectories(フォルダ);
        Function<場所, String> ideリンク = "url".equals(args[2]) ? ガイドツアー::ideのリンク : 相対リンク(フォルダ);
        Files.writeString(出力, 文書(集める(Path.of("")), args[1], ideリンク, 図()));
        for (MustSee.題材 題材 : MustSee.題材.values()) {
            Files.writeString(
                    フォルダ.resolve(サイトシーイング.ファイル名(題材)),
                    サイトシーイング.文書(題材, サイトシーイング.集める(Path.of(""), 題材), args[1], ideリンク));
        }
    }

    private static String 図() {
        ツアーの図 図 = ツアーの図.コードから();
        return """

                ## 構造

                順路の型と、その間の依存です。

                ```plantuml
                """ + 図.クラス図() + """
                ```

                ## 振る舞い

                確定したときの呼び出しを、順に並べます。分岐と例外は省きます。

                ```plantuml
                """ + 図.シーケンス図() + """
                ```
                """;
    }

    static List<立ち寄り> 集める(Path root) {
        return 並べる(Stream.concat(本体の印(root), 画面の印(root)).toList());
    }

    static List<立ち寄り> 並べる(List<立ち寄り> 一覧) {
        List<立ち寄り> 順 = 一覧.stream().sorted(Comparator.comparingInt(立ち寄り::順番)).toList();
        for (int i = 1; i < 順.size(); i++) {
            if (順.get(i).順番() == 順.get(i - 1).順番()) {
                throw new IllegalStateException("順番が重複しています: " + 順.get(i).順番());
            }
        }
        return 順;
    }

    /** IntelliJ IDEA で、その行を開くリンク。IDE は行と桁を 0 から数える。 */
    static String ideのリンク(場所 一件) {
        try {
            String パス = new URI(null, null, APP + '/' + 区切り(一件.ファイル()), null).toASCIIString();
            return "jetbrains://idea/navigate/reference?project=" + PROJECT + "&path=" + パス
                    + ':' + (一件.行() - 1) + ":0";
        } catch (URISyntaxException e) {
            throw new IllegalStateException(e);
        }
    }

    static Function<場所, String> githubのリンク(String コミット) {
        return 一件 -> REPOSITORY + "/blob/" + コミット + '/' + APP + '/' + 区切り(一件.ファイル()) + "#L" + 一件.行();
    }

    /** 型の宣言の前に付けた印が、何行目にあるか。 */
    static int 印の行(Path ファイル, String 印) {
        List<String> 行 = 読む(ファイル);
        return 1 + IntStream.range(0, 行.size())
                .filter(i -> 行.get(i).startsWith(印))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("印の行がありません: " + ファイル));
    }

    /** 文書の置き場所から、ソースファイルの行を指すリンク。 */
    static Function<場所, String> 相対リンク(Path 文書のフォルダ) {
        Path 基点 = 文書のフォルダ.toAbsolutePath();
        return 一件 -> 区切り(基点.relativize(一件.ファイル().toAbsolutePath())) + "#L" + 一件.行();
    }

    private static String 区切り(Path パス) {
        return パス.toString().replace('\\', '/');
    }

    static String 文書(
            List<立ち寄り> 順路, String コミット, Function<場所, String> ideリンク, String 図) {
        StringBuilder 文書 = new StringBuilder("""
                ---
                type: Reference
                title: "ガイドツアー - 店頭の確定から売上まで"
                description: "コードの印から生成する順路。"
                ---

                # ガイドツアー: 店頭の確定から売上まで

                店頭で確定を押してから、売上が 1 件できるまでを、実行の順にたどります。
                この文書はコードの印（`@GuidedTour`）から生成しています。直すときは、コードの印を直します。
                """).append(図);
        for (int i = 0; i < 順路.size(); i++) {
            立ち寄り 一件 = 順路.get(i);
            文書.append("\n## ").append(i + 1).append(". ").append(一件.名前()).append("\n\n")
                    .append(一件.説明()).append("\n\n")
                    .append('[').append(一件.ファイル().getFileName()).append(':').append(一件.行()).append("](")
                    .append(githubのリンク(コミット).apply(一件))
                    .append(") ／ [IDE で開く](")
                    .append(ideリンク.apply(一件)).append(")\n");
        }
        return 文書.toString();
    }

    private static Stream<立ち寄り> 本体の印(Path root) {
        return new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages(BASE)
                .stream()
                .filter(型 -> 型.isAnnotatedWith(GuidedTour.class))
                .map(型 -> 立ち寄り先(root, 型));
    }

    private static 立ち寄り 立ち寄り先(Path root, JavaClass 型) {
        GuidedTour 印 = 型.getAnnotationOfType(GuidedTour.class);
        Path ファイル = root.resolve("src/main/java").resolve(型.getName().replace('.', '/') + ".java");
        return new 立ち寄り(印.rank(), 型.getSimpleName(), 印.description(), ファイル, 印の行(ファイル, "@GuidedTour"));
    }

    private static Stream<立ち寄り> 画面の印(Path root) {
        try (Stream<Path> ファイル = Files.walk(root.resolve("src/main/resources/static/js"))) {
            return ファイル.filter(path -> path.toString().endsWith(".js"))
                    .toList()
                    .stream()
                    .flatMap(ガイドツアー::画面の立ち寄り先);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static Stream<立ち寄り> 画面の立ち寄り先(Path ファイル) {
        List<String> 行 = 読む(ファイル);
        return IntStream.range(0, 行.size()).boxed().flatMap(i -> {
            Matcher 印 = 画面の印の形.matcher(行.get(i));
            return 印.matches()
                    ? Stream.of(new 立ち寄り(
                            Integer.parseInt(印.group(1)),
                            "画面の島（" + ファイル.getFileName() + "）",
                            印.group(2),
                            ファイル,
                            i + 1))
                    : Stream.empty();
        });
    }

    static List<String> 読む(Path ファイル) {
        try {
            return Files.readAllLines(ファイル);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
