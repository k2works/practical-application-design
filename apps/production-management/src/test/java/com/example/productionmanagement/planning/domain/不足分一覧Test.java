package com.example.productionmanagement.planning.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.productionmanagement.inventory.domain.引当先;
import com.example.productionmanagement.inventory.domain.引当数一覧;
import com.example.productionmanagement.inventory.domain.製品別在庫;
import com.example.productionmanagement.inventory.domain.製品別在庫一覧;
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
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** 不足数 ＝ 受注残 − 未引当在庫 − 未完成ロットの対応数量（ドメインモデル 8.2）。 */
class 不足分一覧Test {

    private static final 製品コード 製品A = new 製品コード("PROD-0001");
    private static final 製品コード 製品B = new 製品コード("PROD-0002");
    private static final 引当数一覧 引当なし = new 引当数一覧(Map.of());
    private static final LocalDate 早い納期 = LocalDate.of(2027, 1, 20);
    private static final LocalDate 遅い納期 = LocalDate.of(2027, 2, 26);

    @Tag("US-11-AC1")
    @Test
    void 製品ごとに受注残を合計し_最も早い納期の順に並べる() {
        受注残 残り = new 受注残(List.of(明細(1, 製品B, 30, 遅い納期), 明細(2, 製品A, 100, 遅い納期),
                明細(3, 製品A, 50, 早い納期)));

        assertThat(不足分一覧.求める(残り, 引当なし, 在庫(製品A, 0), 計画中(製品A, 0)).値()).containsExactly(
                new 不足分(製品A, 150, 0, 0, 早い納期), new 不足分(製品B, 30, 0, 0, 遅い納期));
    }

    @Tag("US-11-AC3")
    @ParameterizedTest
    @CsvSource({"0, 0, 100", "30, 0, 70", "0, 40, 60", "30, 40, 30", "0, 100, 0", "60, 60, 0"})
    void 在庫と計画中の数を差し引き_余るときは零にする(int 在庫, long 計画中, long 不足数) {
        不足分 不足 = 不足分一覧.求める(new 受注残(List.of(明細(1, 製品A, 100, 早い納期))),
                引当なし, 在庫(製品A, 在庫), 計画中(製品A, 計画中)).値().getFirst();

        assertThat(不足.不足数()).isEqualTo(不足数);
    }

    @Test
    void 不足のある製品を先に並べ_不足のある製品だけにも_一つの製品だけにも絞れる() {
        受注残 残り = new 受注残(List.of(明細(1, 製品A, 100, 早い納期), 明細(2, 製品B, 30, 遅い納期)));
        不足分 足りる = new 不足分(製品A, 100, 100, 0, 早い納期);
        不足分 足りない = new 不足分(製品B, 30, 0, 0, 遅い納期);

        不足分一覧 一覧 = 不足分一覧.求める(残り, 引当なし, 在庫(製品A, 100), 計画中(製品A, 0));

        assertThat(一覧.値()).containsExactly(足りない, 足りる);
        assertThat(一覧.不足のある製品().値()).containsExactly(足りない);
        assertThat(一覧.製品の分(製品A).値()).containsExactly(足りる);
        assertThat(一覧.製品の分(new 製品コード("PROD-0003")).値()).isEmpty();
    }

    /** 引き当てた分は、未引当在庫にも計画中にも入っていないので、受注残から引く。 */
    @Test
    void 引き当てた数を受注残から引き_全量そろった明細は数えない() {
        受注残 残り = new 受注残(List.of(明細(1, 製品A, 100, 早い納期), 明細(2, 製品A, 50, 遅い納期),
                明細(3, 製品B, 30, 早い納期)));
        引当数一覧 引当 = new 引当数一覧(Map.of(new 引当先("SO-202701-0001", 1), 100,
                new 引当先("SO-202701-0001", 2), 20, new 引当先("SO-202701-0001", 3), 30));

        assertThat(不足分一覧.求める(残り, 引当, 在庫(製品A, 10), 計画中(製品A, 5)).値())
                .containsExactly(new 不足分(製品A, 30, 10, 5, 遅い納期));
    }

    private static 製品別在庫一覧 在庫(製品コード 製品, int 未引当数) {
        return new 製品別在庫一覧(List.of(new 製品別在庫(製品, 未引当数 + 7, 7, 早い納期)));
    }

    private static 製品ごとの数量 計画中(製品コード 製品, long 数) {
        return new 製品ごとの数量(Map.of(製品, 数, new 製品コード("PROD-0009"), 999L));
    }

    private static 受注明細 明細(int 行, 製品コード 製品, int 数量, LocalDate 納期) {
        return new 受注明細(new 受注明細番号(new 受注番号("SO-202701-0001"), 行), 製品, new 受注数量(数量), 納期, 1,
                受注明細状態.受注済, 0);
    }
}
