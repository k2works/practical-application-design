package com.example.productionmanagement;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/**
 * Phase 1 の Must のストーリーの受入条件すべてに、テストが対応していることを確かめる（テスト戦略 5.1）。
 * テストには {@code @Tag("US-22-AC1")} の形で、対応する受入条件を付ける。番号は、ユーザーストーリーの箇条書きの順。
 */
class 受入条件の対応Test {

    private static final Path ストーリー = Path.of("../../docs/requirements/user_story.md");
    private static final Path テスト = Path.of("src/test/java");
    private static final Pattern MUSTの行 =
            Pattern.compile("(?m)^\\| (US-\\d\\d) \\|[^|]*\\|[^|]*\\|[^|]*\\| *Must *\\|[^|]*\\| *1 *\\|");
    private static final Pattern 見出し = Pattern.compile("(?m)^#{4} ");
    private static final Pattern 条件 = Pattern.compile("(?m)^- \\[[ x]\\] ");
    private static final Pattern 印 = Pattern.compile("@Tag\\(\"(US-\\d\\d-AC\\d+)\"\\)");

    @Test
    void Mustの受入条件には_対応するテストがある() {
        List<String> 条件の一覧 = Mustの受入条件(読む(ストーリー));

        assertThat(条件の一覧).isNotEmpty();
        assertThat(条件の一覧).filteredOn(一つ -> !印の一覧().contains(一つ)).as("テストがない受入条件").isEmpty();
    }

    @Test
    void テストの印は_ある受入条件を指す() {
        String 本文 = 読む(ストーリー);

        assertThat(印の一覧()).allSatisfy(一つ -> {
            String[] 分けた = 一つ.split("-AC");
            assertThat(Integer.parseInt(分けた[1])).as(一つ).isBetween(1, 条件の数(本文, 分けた[0]));
        });
    }

    private static List<String> Mustの受入条件(String 本文) {
        List<String> 一覧 = new ArrayList<>();
        MUSTの行.matcher(本文).results().map(一致 -> 一致.group(1)).forEach(番号 -> {
            for (int 順 = 1; 順 <= 条件の数(本文, 番号); 順++) {
                一覧.add(番号 + "-AC" + 順);
            }
        });
        return 一覧;
    }

    private static int 条件の数(String 本文, String 番号) {
        return (int) 見出し.splitAsStream(本文)
                .filter(節 -> 節.startsWith(番号 + " "))
                .flatMap(節 -> 条件.matcher(節).results())
                .count();
    }

    private static Set<String> 印の一覧() {
        try (Stream<Path> ファイル = Files.walk(テスト)) {
            return ファイル.filter(一つ -> 一つ.toString().endsWith(".java"))
                    .flatMap(一つ -> 印.matcher(読む(一つ)).results())
                    .map(一致 -> 一致.group(1))
                    .collect(Collectors.toSet());
        } catch (IOException 失敗) {
            throw new UncheckedIOException(失敗);
        }
    }

    private static String 読む(Path ファイル) {
        try {
            return Files.readString(ファイル);
        } catch (IOException 失敗) {
            throw new UncheckedIOException(失敗);
        }
    }
}
