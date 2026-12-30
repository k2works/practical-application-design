package com.example.accounting.master.domain;

import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.ParameterizedTest;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.accounting.shared.勘定科目コード;
import com.example.accounting.shared.業務ルール違反;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/** 勘定科目の登録（US-01）。 */
class 勘定科目Test {

    private static final 勘定科目名 広告宣伝費 = new 勘定科目名("広告宣伝費");
    private static final 科目の分類 固定費 = new 科目の分類(取引要素区分.費用, Optional.of(費用区分.固定費));

    @Test
    void 新しい科目は仕訳に使える計上科目になり_大分類の下に置く() {
        勘定科目 科目 = 勘定科目.新しく作る(new 勘定科目コード("62100"), 広告宣伝費, 固定費, new 表示順(520));

        assertThat(科目.集計()).isEqualTo(集計区分.計上科目);
        assertThat(科目.表示順()).isEqualTo(new 表示順(520));
        assertThat(科目.パス()).isEqualTo("60000~62100");
    }

    @Test
    void コードの先頭と区分が合わない科目は作れない() {
        var 資産のコード = new 勘定科目コード("11100");
        var 先頭の表示順 = new 表示順(1);
        assertThatThrownBy(() -> 勘定科目.新しく作る(資産のコード, 広告宣伝費, 固定費, 先頭の表示順))
                .isInstanceOf(業務ルール違反.class)
                .hasMessage("1 で始まるコードは「資産」の科目です。コードか区分を直してください。");
    }

    @Test
    void 九で始まるコードは_2桁の大分類を理由に示す() {
        var 特別利益のコード = new 勘定科目コード("91001");
        var 順 = new 表示順(1);
        assertThatThrownBy(() -> 勘定科目.新しく作る(特別利益のコード, 広告宣伝費, 固定費, 順))
                .isInstanceOf(業務ルール違反.class)
                .hasMessage("91 で始まるコードは「収益」の科目です。コードか区分を直してください。");
    }

    @Test
    void 表示順は1以上で_決めなければコードと同じ値にする() {
        assertThat(表示順.コードと同じ(new 勘定科目コード("62100"))).isEqualTo(new 表示順(62100));
        assertThatThrownBy(() -> new 表示順(0))
                .isInstanceOf(業務ルール違反.class).hasMessage("表示順は 1 以上の整数で入力してください。");
    }
    @ParameterizedTest
    @CsvSource({
            "11410,資産,10000~11000~11410",
            "12100,資産,10000~12000~12100",
            "13100,資産,10000~13100",
            "21110,負債,20000~21000~21110",
            "22100,負債,20000~22000~22100",
            "31110,純資産,30000~31110",
            "41110,収益,40000~41110"})
    void 流動と固定の科目は_中分類の見出しの下に置く(String コード, 取引要素区分 区分, String パス) {
        var 科目 = 勘定科目.新しく作る(new 勘定科目コード(コード), new 勘定科目名("見本"),
                new 科目の分類(区分, Optional.empty()), new 表示順(1));

        assertThat(科目.パス()).isEqualTo(パス);
    }

}
