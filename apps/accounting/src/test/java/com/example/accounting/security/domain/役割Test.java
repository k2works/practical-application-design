package com.example.accounting.security.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.accounting.shared.操作;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** 役割ごとに使える操作（US-25、IT2 の計画の「役割と操作」）。 */
class 役割Test {

    @ParameterizedTest
    @CsvSource({
        "経理担当者, 仕訳の記帳 仕訳の照会 試算表の照会 勘定科目の照会 勘定科目の保守 製品と取引先の照会 製品と取引先の保守 締めの照会 締めの申請",
        "管理部門の責任者, 仕訳の記帳 仕訳の照会 試算表の照会 勘定科目の照会 勘定科目の保守 製品と取引先の照会 製品と取引先の保守 会計期間の照会 会計年度の作成 締めの照会 締めの申請 "
                + "利用者の管理 監査ログの照会 監査ログの出力",
        "社長, 仕訳の照会 試算表の照会 勘定科目の照会 製品と取引先の照会 会計期間の照会 締めの照会 締めの承認 監査ログの照会",
        "税理士, 仕訳の照会 試算表の照会",
        "企画・開発担当者, ''",
        "販売担当者, ''"
    })
    void 役割が許す操作は決まっている(String 名称, String 許す操作) {
        役割 対象 = 役割.名称から(名称);
        List<String> 許した操作 = Stream.of(操作.values()).filter(対象::許す).map(Enum::name).toList();

        assertThat(String.join(" ", 許した操作)).isEqualTo(許す操作);
        assertThat(対象.名称()).isEqualTo(名称);
        assertThat(対象.使える操作がある()).isEqualTo(!許した操作.isEmpty());
    }

    @Test
    void 停止された利用者には_何も許さない() {
        assertThat(責任者(利用の状態.使える()).許す(操作.会計年度の作成)).isTrue();
        assertThat(責任者(利用の状態.停止した()).許す(操作.会計年度の作成)).isFalse();
    }

    private static 利用者 責任者(利用の状態 状態) {
        return new 利用者(new ログインID("sekinin"), new パスワードハッシュ("{noop}x"), 状態, ログインの失敗.なし(),
                役割.管理部門の責任者);
    }

    @Test
    void パスワードを決めるまでは_どの操作も許さない() {
        assertThat(責任者(利用の状態.仮の()).許す(操作.試算表の照会)).isFalse();
    }
}
