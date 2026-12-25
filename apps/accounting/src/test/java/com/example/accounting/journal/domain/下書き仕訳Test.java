package com.example.accounting.journal.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.accounting.master.domain.貸借区分;
import com.example.accounting.shared.会計期間ID;
import com.example.accounting.shared.操作者;
import com.example.accounting.shared.月度;
import com.example.accounting.shared.決算期;
import com.example.accounting.testsupport.仕訳の例;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

/** 下書きを確定すると、内容を変えずに仕訳番号が付く（US-10）。 */
class 下書き仕訳Test {

    private static final 会計期間ID 四月 = new 会計期間ID(new 決算期(2027), new 月度(1));
    private static final 仕訳番号 一番 = new 仕訳番号("J-2027-000001");
    private static final 確定の記録 確定 = new 確定の記録(
            new 確定要求ID("request-1"), new 操作者("keiri"), LocalDateTime.of(2027, 4, 10, 9, 0));

    @Test
    void 貸借が一致すれば_内容と期間を引き継いで確定する() {
        下書き仕訳 下書き = 下書き(仕訳の例.税込の売上("2027-04-10", 100_000));

        assertThat(下書き.確定する(一番, 確定))
                .isEqualTo(new 確定仕訳(下書き.番号(), 一番, 四月, 下書き.内容(), 確定));
    }

    @Test
    void 貸借が一致しなければ_すべての理由を示して断る() {
        下書き仕訳 下書き = 下書き(仕訳の例.仕訳("2027-04-10", 仕訳の例.行(1, 貸借区分.借方, "11410", 100, "99")));

        assertThatThrownBy(() -> 下書き.確定する(一番, 確定))
                .isInstanceOf(確定できない仕訳.class)
                .hasMessage("貸借が一致していません。借方が 100 円多くなっています。"
                        + "借方と貸方の明細を、合わせて 2 件以上入力してください。");
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "要求", "1234567890123456789012345678901234567"})
    void 確定要求IDは_半角の英数字とハイフンの36文字以内(String 値) {
        assertThatThrownBy(() -> new 確定要求ID(値)).hasMessageStartingWith("確定要求 ID は、");
    }

    private static 下書き仕訳 下書き(仕訳の内容 内容) {
        return new 下書き仕訳(new 仕訳ID(1), 四月, 内容, new 操作者("keiri"));
    }
}
