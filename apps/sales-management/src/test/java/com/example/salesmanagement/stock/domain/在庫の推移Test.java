package com.example.salesmanagement.stock.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.salesmanagement.product.domain.温度帯;
import com.example.salesmanagement.shared.商品コード;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** 冷凍在庫の週次推移の週末と、期限の区分、期限別の内訳（US-34 7-a、7-b）。 */
class 在庫の推移Test {

    private static final LocalDate 今日 = LocalDate.of(2030, 4, 1);

    @Test
    void 週末は_今日以前のいちばん近い日曜から_7日ずつ遡る_古い順() {
        List<LocalDate> 週末 = 冷凍在庫の推移.求める(今日, 8, まで -> 0).週().stream().map(週末の残数::週末).toList();

        assertThat(週末).hasSize(8).startsWith(LocalDate.of(2030, 2, 10)).endsWith(LocalDate.of(2030, 3, 31))
                .allSatisfy(日 -> assertThat(日.getDayOfWeek()).isEqualTo(DayOfWeek.SUNDAY));
    }

    @Test
    void 今日が日曜なら_その日が最後の週末() {
        assertThat(冷凍在庫の推移.求める(LocalDate.of(2030, 3, 31), 8, まで -> 0).週()).last()
                .extracting(週末の残数::週末).isEqualTo(LocalDate.of(2030, 3, 31));
    }

    @Test
    void 残数は_週末の翌日の0時までを渡して求める() {
        List<LocalDateTime> 渡した時刻 = new ArrayList<>();

        冷凍在庫の推移.求める(今日, 2, まで -> {
            渡した時刻.add(まで);
            return 0;
        });

        assertThat(渡した時刻).containsExactly(LocalDateTime.of(2030, 3, 25, 0, 0), LocalDateTime.of(2030, 4, 1, 0, 0));
    }

    @Test
    void 推移は_週末と残数の組を並べる() {
        冷凍在庫の推移 推移 = new 冷凍在庫の推移(List.of(
                new 週末の残数(LocalDate.of(2030, 3, 24), 10), new 週末の残数(LocalDate.of(2030, 3, 31), 7)));

        assertThat(推移.週()).extracting(週末の残数::残数).containsExactly(10, 7);
    }

    @Test
    void 期限の区分は_境界の日で切り替わる() {
        assertThat(期限の区分.区分する(-1)).isEqualTo(期限の区分.期限切れ);
        assertThat(期限の区分.区分する(0)).isEqualTo(期限の区分.七日以内);
        assertThat(期限の区分.区分する(7)).isEqualTo(期限の区分.七日以内);
        assertThat(期限の区分.区分する(8)).isEqualTo(期限の区分.三十日以内);
        assertThat(期限の区分.区分する(30)).isEqualTo(期限の区分.三十日以内);
        assertThat(期限の区分.区分する(31)).isEqualTo(期限の区分.九十日以内);
        assertThat(期限の区分.区分する(90)).isEqualTo(期限の区分.九十日以内);
        assertThat(期限の区分.区分する(91)).isEqualTo(期限の区分.それ以降);
    }

    @Test
    void 内訳は_区分ごとに残数を足し_区分は5つとも出す() {
        在庫の一覧 一覧 = new 在庫の一覧(List.of(行(-2, 3), 行(0, 4), 行(5, 1), 行(20, 6), 行(200, 2)));

        期限別の内訳 内訳 = 期限別の内訳.集計する(一覧, 今日);

        assertThat(内訳.残数(期限の区分.期限切れ)).isEqualTo(3);
        assertThat(内訳.残数(期限の区分.七日以内)).isEqualTo(5);
        assertThat(内訳.残数(期限の区分.三十日以内)).isEqualTo(6);
        assertThat(内訳.残数(期限の区分.九十日以内)).isZero();
        assertThat(内訳.残数(期限の区分.それ以降)).isEqualTo(2);
        assertThat(内訳.合計()).isEqualTo(16);
        assertThat(内訳.区分別().行()).hasSize(5);
    }

    private static 在庫の行 行(int 残日数, int 残数) {
        return new 在庫の行(
                new ロットの鍵(new 商品コード("PD000001"), new ロット番号("LOT-" + 残日数)), new 保管場所("FACTORY-FREEZER"),
                温度帯.冷凍, 在庫区分.原料, new 期限(今日.plusDays(残日数)), 残数);
    }
}
