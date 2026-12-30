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
                .isEqualTo(new 確定仕訳(下書き.番号(), 一番, 四月, 下書き.内容(), 確定, 仕訳の分類.通常の仕訳()));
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

    @Test
    void 確定できない理由は_判定の結果としても取り出せる() {
        下書き仕訳 下書き = 下書き(仕訳の例.仕訳("2027-04-10",
                仕訳の例.行(1, 貸借区分.借方, "11410", 100, "99"), 仕訳の例.行(2, 貸借区分.貸方, "41110", 90, "10")));

        assertThatThrownBy(() -> 下書き.確定する(一番, 確定))
                .isInstanceOfSatisfying(確定できない仕訳.class, 違反 -> assertThat(違反.満たさない条件().理由())
                        .containsExactly("貸借が一致していません。借方が 10 円多くなっています。"));
    }

    @Test
    void 内容と入力者が両方同じときだけ_同じ入力とみなす() {
        下書き仕訳 下書き = 下書き(仕訳の例.税込の売上("2027-04-10", 100_000));
        var 同じ内容 = 仕訳の例.税込の売上("2027-04-10", 100_000);

        assertThat(下書き.同じ入力である(同じ内容, new 操作者("keiri"))).isTrue();
        assertThat(下書き.同じ入力である(仕訳の例.税込の売上("2027-04-10", 200_000), new 操作者("keiri"))).isFalse();
        assertThat(下書き.同じ入力である(同じ内容, new 操作者("sekinin"))).isFalse();
    }

    @Test
    void 確定した要求と同じ要求かを答える() {
        確定仕訳 確定済み = 下書き(仕訳の例.税込の売上("2027-04-10", 100_000)).確定する(一番, 確定);

        assertThat(確定済み.この要求で確定した(new 確定要求ID("request-1"))).isTrue();
        assertThat(確定済み.この要求で確定した(new 確定要求ID("request-2"))).isFalse();
    }

    @Test
    void 確定済みの理由には_付いている仕訳番号を示す() {
        仕訳の確定済み 違反 = new 仕訳の確定済み(一番);

        assertThat(違反).hasMessage("この仕訳は、仕訳番号 J-2027-000001 で確定済みです。");
        assertThat(違反.付いている番号()).isEqualTo("J-2027-000001");
    }

    private static 下書き仕訳 下書き(仕訳の内容 内容) {
        return new 下書き仕訳(new 仕訳ID(1), 四月, 内容, new 操作者("keiri"), 仕訳の分類.通常の仕訳());
    }
}
