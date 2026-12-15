package com.example.salesmanagement.shared.annotation.livingdocument;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** 図を、コードの呼び出し関係から作る。 */
class ツアーの図Test {

    private final ツアーの図 図 = ツアーの図.コードから();

    @Test
    void 確定の呼び出しを順に並べる() {
        assertThat(図.呼び出し())
                .extracting(呼び出し -> 呼び出し.元() + " -> " + 呼び出し.先() + "." + 呼び出し.操作())
                .containsExactly(
                        "店頭販売API -> 店頭販売の確定.確定する",
                        "店頭販売の確定 -> 店頭販売データソース.探す",
                        "店頭販売の確定 -> 店頭販売の記録係.記録する",
                        "店頭販売の記録係 -> 販売の組み立て.評価する",
                        "店頭販売の記録係 -> 記録先.記録する",
                        "記録先 -> 店頭販売データソース.登録する",
                        "記録先 -> 売上を起こす.店頭販売から",
                        "記録先 -> 売上データソース.計上する");
    }

    @Test
    void 振る舞いは画面から始まるシーケンス図になる() {
        assertThat(図.シーケンス図())
                .startsWith("@startuml\n")
                .containsSubsequence("participant \"画面の島\" as p0", "p0 -> p1 : 確定する", "@enduml");
    }

    @Test
    void 構造はインターフェースと実装を分けたクラス図になる() {
        assertThat(図.クラス図())
                .startsWith("@startuml\n")
                .contains("interface \"店頭販売リポジトリ\"", "<<Service>>", " <|.. ", "@enduml");
    }
}
