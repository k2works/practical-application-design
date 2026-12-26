package com.example.productionmanagement.planning.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.productionmanagement.master.domain.工程コード;
import com.example.productionmanagement.master.domain.標準工程;
import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.master.domain.製品区分;
import com.example.productionmanagement.sales.domain.受注数量;
import com.example.productionmanagement.sales.domain.受注明細;
import com.example.productionmanagement.sales.domain.受注明細状態;
import com.example.productionmanagement.sales.domain.受注明細番号;
import com.example.productionmanagement.sales.domain.受注番号;
import com.example.productionmanagement.shared.業務ルール違反;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/** 受注明細からロットを作る条件（US-13）。 */
class 生産ロットTest {

    private static final LocalDate 今日 = LocalDate.of(2027, 1, 5);
    private static final ロット番号 番号 = new ロット番号("LT-20270105-001");
    private static final 受注明細 明細 = new 受注明細(new 受注明細番号(new 受注番号("SO-202701-0001"), 2),
            new 製品コード("PROD-0001"), new 受注数量(100), LocalDate.of(2027, 2, 26), 1, 受注明細状態.受注済);

    private static final 計画する明細 計画 = new 計画する明細(明細.番号(), 明細.製品コード(), 100);

    @Test
    void 受注明細の全量を_プレス_組付_仕上の順に作る() {
        生産ロット ロット = 生産ロット.作る(番号, 今日, 計画, 製品区分.プレス加工製品.標準工程());

        assertThat(ロット).isEqualTo(new 生産ロット(番号, 今日, 明細.製品コード(), 100, 生産ロット状態.計画,
                new 対応受注明細(明細.番号(), 100), ロット.工程(), 1));
        assertThat(ロット.工程().値()).containsExactly(
                new ロット工程(1, new 工程コード("PRESS"), 工程の予定.未定),
                new ロット工程(2, new 工程コード("ASM"), 工程の予定.未定),
                new ロット工程(3, new 工程コード("FINISH"), 工程の予定.未定));
    }

    @Test
    void 板金加工製品のロットは作れない() {
        標準工程 工程なし = 製品区分.板金加工製品.標準工程();

        assertThatThrownBy(() -> 生産ロット.作る(番号, 今日, 計画, 工程なし))
                .isInstanceOf(業務ルール違反.class).hasMessage("この製品には標準工程がないので、ロットを作れません");
    }

    @Test
    void ロットを作った受注明細は計画済になり_二度は作れない() {
        受注明細 計画した明細 = 明細.計画済にする();

        assertThat(計画した明細).isEqualTo(new 受注明細(明細.番号(), 明細.製品コード(), 明細.数量(), 明細.納期(),
                明細.納品先番号(), 受注明細状態.計画済));
        assertThatThrownBy(計画した明細::計画済にする)
                .isInstanceOf(業務ルール違反.class).hasMessage("この受注明細は、すでに計画されています");
    }
}
