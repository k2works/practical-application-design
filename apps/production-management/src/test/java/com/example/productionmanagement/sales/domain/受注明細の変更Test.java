package com.example.productionmanagement.sales.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.shared.業務ルール違反;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/** 受注明細を変え、取り消すときの約束。 */
class 受注明細の変更Test {

    private static final LocalDate 納期 = LocalDate.of(2027, 1, 10);

    @Test
    void ロットの対応数まで数量を減らすと_計画済になる() {
        受注明細 変えた後 = 明細(0).変える(new 受注数量(60), 納期, new 割り当て済みの数(0, 60));

        assertThat(変えた後.状態()).isEqualTo(受注明細状態.計画済);
    }

    @Test
    void 引当か出荷があれば_変えも取り消しもしない() {
        割り当て済みの数 引当あり = new 割り当て済みの数(1, 0);

        受注明細 出荷前 = 明細(0);
        受注明細 出荷後 = 明細(1);
        受注数量 数量 = new 受注数量(60);
        割り当て済みの数 引当なし = new 割り当て済みの数(0, 0);

        assertThatThrownBy(() -> 出荷前.変える(数量, 納期, 引当あり)).isInstanceOf(業務ルール違反.class);
        assertThatThrownBy(() -> 取消を試す(出荷後, 引当なし)).isInstanceOf(業務ルール違反.class);
    }

    @Test
    void 取り消した明細は_引当の対象にしない() {
        受注明細 取り消し = 明細(0).取り消す(false, new 割り当て済みの数(0, 0));

        assertThat(取り消し.引当の残り(0)).isZero();
        assertThat(取り消し.割り当てを反映する(100, 0).状態()).isEqualTo(受注明細状態.取消);
        assertThatThrownBy(取り消し::引き当てられることを確かめる).hasMessageContaining("取り消した");
    }

    private static void 取消を試す(受注明細 明細, 割り当て済みの数 割り当て) {
        assertThat(明細.取り消す(true, 割り当て)).isNull();
    }

    private static 受注明細 明細(int 出荷済数) {
        return new 受注明細(new 受注明細番号(new 受注番号("OD-1"), 1), new 製品コード("P-1"), new 受注数量(100), 納期, 1,
                受注明細状態.受注済, 出荷済数);
    }
}
