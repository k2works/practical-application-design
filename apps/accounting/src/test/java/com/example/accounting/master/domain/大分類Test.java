package com.example.accounting.master.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.accounting.shared.勘定科目コード;
import com.example.accounting.shared.業務ルール違反;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/** コードの先頭の数字が、大分類と区分を決める（データモデル 3.1、Bolt 3-2 の仮定 1・2）。 */
class 大分類Test {

    @ParameterizedTest
    @CsvSource({
        "11410, 資産, 資産, 10000", "21510, 負債, 負債, 20000", "31110, 純資産, 純資産, 30000",
        "41110, 収益, 収益, 40000", "51100, 原価, 費用, 50000", "62100, 販管費, 費用, 60000",
        "71100, 営業外収益, 収益, 70000", "81100, 営業外費用, 費用, 80000",
        "91100, 特別利益, 収益, 91000", "92100, 特別損失, 費用, 92000", "93100, 法人税等, 費用, 93000"
    })
    void コードから大分類が決まる(String コード, 大分類 期待, 取引要素区分 要素, String 見出し) {
        大分類 分類 = 大分類.コードから求める(new 勘定科目コード(コード));

        assertThat(分類).isEqualTo(期待);
        assertThat(分類.取引要素()).isEqualTo(要素);
        assertThat(分類.見出しのコード()).isEqualTo(new 勘定科目コード(見出し));
    }

    @ParameterizedTest
    @ValueSource(strings = {"90100", "94100"})
    void 九で始まるコードは_91から93だけを使える(String コード) {
        var 使えないコード = new 勘定科目コード(コード);
        assertThatThrownBy(() -> 大分類.コードから求める(使えないコード))
                .isInstanceOf(業務ルール違反.class)
                .hasMessage("9 で始まる科目は、91（特別利益）、92（特別損失）、93（法人税等）だけです。");
    }
}
