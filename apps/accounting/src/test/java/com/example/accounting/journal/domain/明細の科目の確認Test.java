package com.example.accounting.journal.domain;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.accounting.master.domain.マスタ名;
import com.example.accounting.master.domain.勘定科目;
import com.example.accounting.master.domain.取引先;
import com.example.accounting.master.domain.取引先コード;
import com.example.accounting.master.domain.取引先の一覧;
import com.example.accounting.master.domain.取引先区分;
import com.example.accounting.master.domain.製品;
import com.example.accounting.master.domain.製品の一覧;
import com.example.accounting.master.domain.製品コード;
import com.example.accounting.master.domain.製品系列コード;
import com.example.accounting.master.domain.勘定科目の一覧;
import com.example.accounting.master.domain.勘定科目名;
import com.example.accounting.master.domain.取引要素区分;
import com.example.accounting.master.domain.科目の分類;
import com.example.accounting.master.domain.税区分;
import com.example.accounting.master.domain.税区分の一覧;
import com.example.accounting.master.domain.税区分コード;
import com.example.accounting.master.domain.表示順;
import com.example.accounting.master.domain.貸借区分;
import com.example.accounting.master.domain.集計区分;
import com.example.accounting.shared.勘定科目コード;
import com.example.accounting.testsupport.仕訳の例;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** 明細の科目と税区分は、登録された仕訳に使えるものに限る（US-08）。 */
class 明細の科目の確認Test {

    private final 明細の科目の確認 確認 = new 明細の科目の確認(
            new 勘定科目の一覧(List.of(
                    資産の科目("10000", "資産", 集計区分.見出科目), 資産の科目("11410", "売掛金", 集計区分.計上科目),
                    資産の科目("11430", "旧科目", 集計区分.計上科目).無効にする(),
                    資産の科目("11440", "掛け金", 集計区分.計上科目).取引先の要否(true),
                    new 勘定科目(new 勘定科目コード("41110"), new 勘定科目名("売上高"),
                            new 科目の分類(取引要素区分.収益, Optional.empty()), 集計区分.計上科目, new 表示順(1), true, false))),
            new 税区分の一覧(List.of(new 税区分(new 税区分コード("99"), "対象外"))),
            new 取引先の一覧(List.of(取引先("C-001", true), 取引先("C-002", false))),
            new 製品の一覧(List.of(製品("P-001", true), 製品("P-002", false))));

    @Test
    void 登録された計上科目と税区分なら通る() {
        仕訳の内容 内容 = 仕訳の例.仕訳("2027-04-10", 仕訳の例.行(1, 貸借区分.借方, "11410", 100, "99"));

        assertThatCode(() -> 確認.確かめる(内容)).doesNotThrowAnyException();
    }

    @ParameterizedTest
    @CsvSource({
        "11420, 99, 2 行目：科目 11420 は登録されていません。",
        "10000, 99, 2 行目：科目 10000（資産）は見出しなので、仕訳に使えません。",
        "11410, 10, 2 行目：税区分 10 は登録されていません。",
        "11430, 99, 2 行目：科目 11430（旧科目）は無効にされているので、仕訳に使えません。",
    })
    void 使えない科目か税区分があれば_該当する行と理由を示す(String 科目, String 税区分, String 文) {
        仕訳の内容 内容 = 仕訳の例.仕訳("2027-04-10",
                仕訳の例.行(1, 貸借区分.借方, "11410", 100, "99"), 仕訳の例.行(2, 貸借区分.貸方, 科目, 100, 税区分));

        assertThatThrownBy(() -> 確認.確かめる(内容))
                .isInstanceOf(明細の誤り.class).hasMessage(文).hasFieldOrPropertyWithValue("行", 2);
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', textBlock = """
            11440 | ''    | ''    | 1 行目：科目 11440（掛け金）は取引先を選んでください。
            11440 | C-999 | ''    | 1 行目：取引先 C-999 は登録されていません。
            11440 | C-002 | ''    | 1 行目：取引先 C-002（見本の取引先）は無効にされているので、仕訳に使えません。
            11410 | ''    | P-001 | 1 行目：科目 11410（売掛金）の明細には、製品を選べません。
            41110 | ''    | P-999 | 1 行目：製品 P-999 は登録されていません。
            41110 | ''    | P-002 | 1 行目：製品 P-002（見本の製品）は無効にされているので、仕訳に使えません。
            """)
    void 取引先と製品が使えなければ_行と理由を示す(String 科目, String 取引先, String 製品, String 文) {
        仕訳の内容 内容 = 仕訳の例.仕訳("2027-04-10", 仕訳の例.内訳付き(
                仕訳の例.行(1, 貸借区分.借方, 科目, 100, "99"), 仕訳の例.内訳(取引先, 製品)));

        assertThatThrownBy(() -> 確認.確かめる(内容)).isInstanceOf(明細の誤り.class).hasMessage(文);
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', textBlock = """
            11440 | C-001 | ''
            11410 | C-001 | ''
            41110 | C-001 | P-001
            41110 | ''    | ''
            """)
    void 使える取引先と製品なら通る(String 科目, String 取引先, String 製品) {
        仕訳の内容 内容 = 仕訳の例.仕訳("2027-04-10", 仕訳の例.内訳付き(
                仕訳の例.行(1, 貸借区分.借方, 科目, 100, "99"), 仕訳の例.内訳(取引先, 製品)));

        assertThatCode(() -> 確認.確かめる(内容)).doesNotThrowAnyException();
    }

    private static 取引先 取引先(String コード, boolean 有効) {
        return new 取引先(new 取引先コード(コード), new マスタ名("見本の取引先"), 取引先区分.その他, Optional.empty(), 有効);
    }

    private static 製品 製品(String コード, boolean 有効) {
        return new 製品(new 製品コード(コード), new マスタ名("見本の製品"), new 製品系列コード("F-01"), Optional.empty(), 有効);
    }

    private static 勘定科目 資産の科目(String コード, String 名称, 集計区分 集計) {
        return new 勘定科目(new 勘定科目コード(コード), new 勘定科目名(名称),
                new 科目の分類(取引要素区分.資産, Optional.empty()), 集計, new 表示順(1), true, false);
    }
}
