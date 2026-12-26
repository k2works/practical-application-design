package com.example.productionmanagement.planning.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.sales.domain.受注数量;
import com.example.productionmanagement.sales.domain.受注明細;
import com.example.productionmanagement.sales.domain.受注明細状態;
import com.example.productionmanagement.sales.domain.受注明細番号;
import com.example.productionmanagement.sales.domain.受注残;
import com.example.productionmanagement.sales.domain.受注番号;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** 不足数 ＝ 受注残 − 未引当在庫 − 未完成ロットの対応数量（ドメインモデル 8.2）。 */
class 不足分一覧Test {

    private static final 製品コード 製品A = new 製品コード("PROD-0001");
    private static final 製品コード 製品B = new 製品コード("PROD-0002");
    private static final LocalDate 早い納期 = LocalDate.of(2027, 1, 20);
    private static final LocalDate 遅い納期 = LocalDate.of(2027, 2, 26);

    @Test
    void 製品ごとに受注残を合計し_最も早い納期の順に並べる() {
        受注残 残り = new 受注残(List.of(明細(1, 製品B, 30, 遅い納期), 明細(2, 製品A, 100, 遅い納期),
                明細(3, 製品A, 50, 早い納期)));

        assertThat(不足分一覧.求める(残り, 製品ごとの数量.なし, 製品ごとの数量.なし).値()).containsExactly(
                new 不足分(製品A, 150, 0, 0, 早い納期), new 不足分(製品B, 30, 0, 0, 遅い納期));
    }

    @ParameterizedTest
    @CsvSource({"0, 0, 100", "30, 0, 70", "0, 40, 60", "30, 40, 30", "0, 100, 0", "60, 60, 0"})
    void 在庫と計画中の数を差し引き_余るときは零にする(long 在庫, long 計画中, long 不足数) {
        不足分 不足 = 不足分一覧.求める(new 受注残(List.of(明細(1, 製品A, 100, 早い納期))),
                new 製品ごとの数量(Map.of(製品A, 在庫)), new 製品ごとの数量(Map.of(製品A, 計画中, 製品B, 999L))).値().getFirst();

        assertThat(不足.不足数()).isEqualTo(不足数);
    }

    private static 受注明細 明細(int 行, 製品コード 製品, int 数量, LocalDate 納期) {
        return new 受注明細(new 受注明細番号(new 受注番号("SO-202701-0001"), 行), 製品, new 受注数量(数量), 納期, 1,
                受注明細状態.受注済);
    }
}
