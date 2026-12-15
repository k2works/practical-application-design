package com.example.salesmanagement.shared.annotation.livingdocument;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;

/** 順路が最後まで通ることを確かめる。 */
class ガイドツアーTest {

    private final List<立ち寄り> 順路 = ガイドツアー.集める(Path.of(""));

    @Test
    void 画面の島から始まり順番に並ぶ() {
        assertThat(順路).hasSizeBetween(6, 10);
        assertThat(順路).extracting(立ち寄り::順番).isSorted().doesNotHaveDuplicates();
        assertThat(順路.get(0).ファイル().toString()).endsWith(".js");
    }

    @Test
    void 各ステップの行には印がある() throws Exception {
        for (立ち寄り 一件 : 順路) {
            assertThat(Files.readAllLines(一件.ファイル()).get(一件.行() - 1)).contains("@GuidedTour");
        }
    }

    @Test
    void 見出しと行へのリンクを持つ文書になる() {
        String 文書 = ガイドツアー.文書(
                List.of(new 立ち寄り(10, "売上を起こす", "売上を作る。", Path.of("src", "main", "A.java"), 7)),
                "abc123",
                ガイドツアー::ideのリンク,
                "## 図\n");

        assertThat(文書)
                .startsWith("---\ntype: Reference\n")
                .containsSubsequence("## 図", "## 1. 売上を起こす")
                .contains("売上を作る。")
                .contains("/blob/abc123/apps/sales-management/src/main/A.java#L7");
    }

    @Test
    void IDEで開くリンクは行を0始まりで指す() {
        立ち寄り 一件 = new 立ち寄り(10, "a", "説明", Path.of("src", "main", "店.java"), 7);

        assertThat(ガイドツアー.ideのリンク(一件)).isEqualTo(
                "jetbrains://idea/navigate/reference?project=practical-application-design"
                        + "&path=apps/sales-management/src/main/%E5%BA%97.java:6:0");
    }

    @Test
    void 手元の版はプレビューで開ける相対パスでリンクする() {
        立ち寄り 一件 = new 立ち寄り(10, "a", "説明", Path.of("src", "main", "A.java"), 7);

        String リンク = ガイドツアー.相対リンク(Path.of("build", "out")).apply(一件);

        assertThat(リンク).isEqualTo("../../src/main/A.java#L7");
    }

    @Test
    void 順番が重複すると生成しない() {
        立ち寄り 一件 = new 立ち寄り(10, "a", "説明", Path.of("a.js"), 1);

        assertThatThrownBy(() -> ガイドツアー.並べる(List.of(一件, 一件)))
                .hasMessageContaining("10");
    }
}
