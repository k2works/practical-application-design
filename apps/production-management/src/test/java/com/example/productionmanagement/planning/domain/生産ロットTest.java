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
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** 受注明細からロットを作る条件（US-13）。 */
class 生産ロットTest {

    private static final LocalDate 今日 = LocalDate.of(2027, 1, 5);
    private static final ロット番号 番号 = new ロット番号("LT-20270105-001");
    private static final 受注明細 明細 = new 受注明細(new 受注明細番号(new 受注番号("SO-202701-0001"), 2),
            new 製品コード("PROD-0001"), new 受注数量(100), LocalDate.of(2027, 2, 26), 1, 受注明細状態.受注済, 0);

    private static final ロットの計画 計画 = new ロットの計画(明細.製品コード(),
            new 対応受注明細一覧(List.of(new 対応受注明細(明細.番号(), 100))), 0);

    @Test
    void 受注明細の全量を_プレス_組付_仕上の順に作る() {
        生産ロット ロット = 生産ロット.作る(番号, 今日, 計画, 製品区分.プレス加工製品.標準工程());

        assertThat(ロット).isEqualTo(new 生産ロット(番号, 今日, 明細.製品コード(), 100, 生産ロット状態.計画,
                計画.対応(), ロット.工程(), 1));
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
    void 受注明細に充てる数と見込の数を合わせて_一つのロットにする() {
        対応受注明細一覧 対応 = new 対応受注明細一覧(List.of(new 対応受注明細(番号の明細(10), 30), new 対応受注明細(番号の明細(9), 20)));
        生産ロット ロット = 生産ロット.作る(番号, 今日, new ロットの計画(明細.製品コード(), 対応, 5),
                製品区分.プレス加工製品.標準工程());

        assertThat(ロット.数量()).isEqualTo(55);
        assertThat(ロット.見込の数()).isEqualTo(5);
        assertThat(ロット.対応().値()).extracting(一つ -> 一つ.番号().行番号()).containsExactly(9, 10);
    }

    @ParameterizedTest
    @CsvSource({"0, 0", "999999, 1"})
    void ロットで作る数の合計は_一から上限まで(int 充てる数, int 見込) {
        対応受注明細一覧 対応 = new 対応受注明細一覧(List.of(new 対応受注明細(明細.番号(), 充てる数)));

        製品コード 製品 = 明細.製品コード();

        assertThatThrownBy(() -> new ロットの計画(製品, 対応, 見込))
                .isInstanceOf(業務ルール違反.class).hasMessage("ロットで作る数の合計は、1〜999,999 個にしてください");
    }

    @ParameterizedTest
    @CsvSource({"0, この受注明細は、すでに計画されています", "59, SO-202701-0001-2 に充てる数は、割り当て待ちの 59 個までにしてください"})
    void 割り当て待ちの数を超えて充てない(int 待ちの数, String 理由) {
        対応受注明細 対応 = new 対応受注明細(明細.番号(), 60);

        assertThatThrownBy(() -> 対応.充てられることを確かめる(待ちの数)).isInstanceOf(業務ルール違反.class).hasMessage(理由);
    }

    private static 受注明細番号 番号の明細(int 行) {
        return new 受注明細番号(明細.番号().受注番号(), 行);
    }
}
