package com.example.salesmanagement.tour;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;

/** 認証の見どころのマップは、コードの印から生成する。 */
class サイトシーイングTest {

    private final List<見どころ> 見どころの一覧 = サイトシーイング.集める(Path.of(""));

    @Test
    void 見どころは10か所以内に絞る() {
        assertThat(見どころの一覧).hasSizeBetween(5, 10);
        assertThat(見どころの一覧).extracting(見どころ::名前).contains("認証の設定", "利用者", "http.js");
    }

    @Test
    void 各見どころのリンクは印の行を指す() throws Exception {
        for (見どころ 一件 : 見どころの一覧) {
            assertThat(Files.readAllLines(一件.ファイル()).get(一件.行() - 1)).contains("@MustSee");
        }
    }

    @Test
    void 地図は層ごとに並べ依存を線で示す() {
        assertThat(サイトシーイング.地図(見どころの一覧))
                .startsWith("@startuml\n")
                .contains("package \"画面\"", "package \"ドメイン\"", "認証の設定 --> 利用者", "@enduml");
    }

    @Test
    void 文書は地図の後に見どころと2本のリンクを並べる() {
        String 文書 = サイトシーイング.文書(
                List.of(new 見どころ("利用者", "判断する場所。", "ドメイン", Path.of("src", "main", "A.java"), 7)),
                "abc123",
                ガイドツアー::ideのリンク);

        assertThat(文書)
                .startsWith("---\ntype: Reference\n")
                .containsSubsequence("@startuml", "## 利用者", "判断する場所。", "/blob/abc123/", "A.java#L7", "jetbrains://");
    }
}
