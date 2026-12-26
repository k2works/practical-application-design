package com.example.accounting.journal.domain;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.accounting.master.domain.勘定科目;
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
                    資産の科目("11430", "旧科目", 集計区分.計上科目).無効にする())),
            new 税区分の一覧(List.of(new 税区分(new 税区分コード("99"), "対象外"))));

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

    private static 勘定科目 資産の科目(String コード, String 名称, 集計区分 集計) {
        return new 勘定科目(new 勘定科目コード(コード), new 勘定科目名(名称),
                new 科目の分類(取引要素区分.資産, Optional.empty()), 集計, new 表示順(1), true);
    }
}
