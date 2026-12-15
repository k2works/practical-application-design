package com.example.salesmanagement.shared.annotation.livingdocument;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/** 題材ごとの見どころのマップは、コードの印から生成する。 */
class サイトシーイングTest {

    private final List<見どころ> 認証 = サイトシーイング.集める(Path.of(""), MustSee.題材.認証);

    private final List<見どころ> 構成 = サイトシーイング.集める(Path.of(""), MustSee.題材.アーキテクチャ);

    @ParameterizedTest
    @EnumSource(MustSee.題材.class)
    void 見どころは題材ごとに10か所以内に絞る(MustSee.題材 題材) {
        assertThat(サイトシーイング.集める(Path.of(""), 題材)).hasSizeBetween(5, 10);
    }

    @ParameterizedTest
    @EnumSource(MustSee.題材.class)
    void 各見どころのリンクはその題材の印の行を指す(MustSee.題材 題材) throws Exception {
        for (見どころ 一件 : サイトシーイング.集める(Path.of(""), 題材)) {
            assertThat(Files.readAllLines(一件.ファイル()).get(一件.行() - 1)).contains("@MustSee", 題材.name());
        }
    }

    @Test
    void 題材の違う見どころは混ざらない() {
        assertThat(認証).extracting(見どころ::名前)
                .contains("認証の設定", "利用者", "http.js")
                .doesNotContain("ArchitectureRules");
        assertThat(構成).extracting(見どころ::名前)
                .contains("salesmanagement パッケージ", "ArchitectureRules", "店頭販売リポジトリ")
                .doesNotContain("認証の設定");
    }

    @Test
    void 監査の地図は業務と記録係から口への線とDBの権限を示す() {
        List<見どころ> 監査 = サイトシーイング.集める(Path.of(""), MustSee.題材.監査);

        assertThat(監査).extracting(見どころ::名前)
                .contains("監査の記録係", "監査の記録", "afterMigrate__grant_app_user.sql")
                .doesNotContain("認証の設定");
        assertThat(サイトシーイング.地図(監査))
                .contains("package \"共有\"", "package \"DB\"", "商品の登録 --> 監査の記録", "監査の記録係 --> 監査の記録");
        assertThat(サイトシーイング.ファイル名(MustSee.題材.監査)).isEqualTo("sightseeing-audit.md");
    }

    @Test
    void 地図は層ごとに並べ依存を線で示す() {
        assertThat(サイトシーイング.地図(認証))
                .startsWith("@startuml\n")
                .contains("package \"画面\"", "package \"ドメイン\"", "認証の設定 --> 利用者", "@enduml");
    }

    @Test
    void 構成の地図はデータソースからドメインの口へ向く線を示す() {
        assertThat(サイトシーイング.地図(構成))
                .contains("package \"全体\"", "package \"検査\"", "店頭販売データソース --> 店頭販売リポジトリ")
                .doesNotContain("認証の設定");
    }

    @Test
    void 文書は地図の後に見どころと2本のリンクを並べる() {
        String 文書 = サイトシーイング.文書(
                MustSee.題材.認証,
                List.of(new 見どころ("利用者", "判断する場所。", "ドメイン", Path.of("src", "main", "A.java"), 7, List.of())),
                "abc123",
                ガイドツアー::ideのリンク);

        assertThat(文書)
                .startsWith("---\ntype: Reference\n")
                .containsSubsequence("@startuml", "## 利用者", "判断する場所。", "/blob/abc123/", "A.java#L7", "jetbrains://")
                .doesNotContain("根拠:");
    }

    @Test
    void パッケージの見どころは根拠のADRへのリンクを並べる() {
        assertThat(サイトシーイング.文書(MustSee.題材.アーキテクチャ, 構成, "abc123", ガイドツアー::ideのリンク))
                .contains("根拠: [ADR-005](", "/blob/abc123/docs/adr/005-", "[ADR-006](");
    }
}
