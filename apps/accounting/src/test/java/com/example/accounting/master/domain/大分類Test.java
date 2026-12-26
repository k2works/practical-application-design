package com.example.accounting.master.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.accounting.shared.勘定科目コード;
import com.example.accounting.shared.業務ルール違反;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** コードの先頭の数字が、大分類と区分を決める（データモデル 3.1、Bolt 3-2 の仮定 1・2）。 */
class 大分類Test {

    @ParameterizedTest
    @CsvSource({
        "11410, 資産, 資産, 10000", "21510, 負債, 負債, 20000", "31110, 純資産, 純資産, 30000",
        "41110, 収益, 収益, 40000", "51100, 原価, 費用, 50000", "62100, 販管費, 費用, 60000",
        "71100, 営業外収益, 収益, 70000", "81100, 営業外費用, 費用, 80000"
    })
    void コードから大分類が決まる(String コード, 大分類 期待, 取引要素区分 要素, String 見出し) {
        大分類 分類 = 大分類.コードから求める(new 勘定科目コード(コード));

        assertThat(分類).isEqualTo(期待);
        assertThat(分類.取引要素()).isEqualTo(要素);
        assertThat(分類.見出しのコード()).isEqualTo(new 勘定科目コード(見出し));
    }

    @Test
    void 九で始まるコードはまだ使えない() {
        var 九で始まるコード = new 勘定科目コード("91100");
        assertThatThrownBy(() -> 大分類.コードから求める(九で始まるコード))
                .isInstanceOf(業務ルール違反.class)
                .hasMessage("9 で始まる科目（特別損益、法人税等）は、まだ登録できません。");
    }
}
