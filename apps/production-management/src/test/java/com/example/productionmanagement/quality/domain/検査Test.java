package com.example.productionmanagement.quality.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.productionmanagement.master.domain.工程コード;
import com.example.productionmanagement.master.domain.担当者コード;
import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.planning.domain.ロット番号;
import com.example.productionmanagement.production.domain.確定要求ID;
import com.example.productionmanagement.shared.業務ルール違反;
import java.time.LocalDate;
import java.util.UUID;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** 仕上完了のロットの検査（ドメインモデル 8.4、US-26）。 */
class 検査Test {

    private static final ロット番号 ロット = new ロット番号("LT-1");
    private static final 検査の証 証 = new 検査の証(new 検査番号("IN-202701-0001"), LocalDate.of(2027, 1, 8));
    private static final 検査待ち 待ち =
            new 検査待ち(ロット, new 製品コード("PROD-0001"), new 工程コード("FINISH"), 100);

    @Test
    void 検査待ちの全数を合格にする() {
        検査の内容 内容 = 内容("100", "0");

        検査 検査 = 待ち.検査する(内容, 証);

        assertThat(検査).isEqualTo(new 検査(証.番号(), ロット, new 製品コード("PROD-0001"), new 工程コード("FINISH"),
                証.検査日(), 内容));
        assertThat(検査.内容().数().合格()).isEqualTo(100);
    }

    @ParameterizedTest
    @CsvSource({"99, 0", "101, 0", "100, 1", "0, 0"})
    void 合格数と不合格数の合計は_検査待ちの数に合わせる(String 合格, String 不合格) {
        検査の内容 内容 = 内容(合格, 不合格);

        assertThatThrownBy(() -> 待ち.検査する(内容, 証)).isInstanceOf(業務ルール違反.class)
                .hasMessage("合格数と不合格数の合計を、検査待ちの 100 個に合わせてください");
    }

    @ParameterizedTest
    @CsvSource({"99, 1", "0, 100"})
    void 不合格のある検査は_まだ登録できない(String 合格, String 不合格) {
        検査の内容 内容 = 内容(合格, 不合格);

        assertThatThrownBy(() -> 待ち.検査する(内容, 証)).isInstanceOf(業務ルール違反.class)
                .hasMessage("不合格の登録は、まだできません");
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', textBlock = """
            ''      | 0   | 合格数は、0〜999,999 の整数で入力してください
            x       | 0   | 合格数は、0〜999,999 の整数で入力してください
            -1      | 0   | 合格数は、0〜999,999 の整数で入力してください
            1000000 | 0   | 合格数は、0〜999,999 の整数で入力してください
            100     | 1.5 | 不合格数は、0〜999,999 の整数で入力してください
            """)
    void 数でない入力は断る(String 合格, String 不合格, String 理由) {
        assertThatThrownBy(() -> 検査数.読む(合格, 不合格)).isInstanceOf(業務ルール違反.class).hasMessage(理由);
    }

    @Test
    void 不合格数を空にすると_零とみなす() {
        assertThat(検査数.読む(" 100 ", " ")).isEqualTo(new 検査数(100, 0));
    }

    @Test
    void 再送は_登録した内容とすべて同じときだけ_同じ登録とみなす() {
        検査の内容 内容 = 内容("100", "0");
        検査 検査 = 待ち.検査する(内容, 証);

        assertThat(検査.同じ登録である(ロット, 内容)).isTrue();
        assertThat(検査.同じ登録である(new ロット番号("LT-2"), 内容)).isFalse();
        assertThat(Stream.of(
                new 検査の内容(new 検査数(99, 1), 内容.検査者(), 内容.要求()),
                new 検査の内容(内容.数(), new 担当者コード("WK-2"), 内容.要求())))
                .noneMatch(違う内容 -> 検査.同じ登録である(ロット, 違う内容));
    }

    private static 検査の内容 内容(String 合格, String 不合格) {
        return new 検査の内容(検査数.読む(合格, 不合格), new 担当者コード("WK-1"), new 確定要求ID(UUID.randomUUID()));
    }
}
