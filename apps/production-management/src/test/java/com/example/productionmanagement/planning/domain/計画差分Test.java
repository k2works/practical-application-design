package com.example.productionmanagement.planning.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.productionmanagement.master.domain.設備コード;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

/** 前の版との違い（US-19）。 */
class 計画差分Test {

    private static final LocalDate 初日 = LocalDate.of(2027, 1, 4);

    @Test
    void 追加_削除_予定日と設備の変更_段取順の変更_数量の変更を分ける() {
        版一覧 版 = new 版一覧(List.of(
                版(1, 行("残る", 100, 0, "M1", 1), 行("日", 100, 0, "M1", 2), 行("機", 100, 0, "M1", 3),
                        行("順", 100, 0, "M1", 4), 行("数", 100, 0, "M1", 5), 行("消える", 100, 0, "M1", 6)),
                版(2, 行("残る", 100, 0, "M1", 1), 行("日", 100, 1, "M1", 2), 行("機", 100, 0, "M2", 3),
                        行("順", 100, 0, "M1", 7), 行("数", 80, 0, "M1", 5), 行("足す", 100, 0, "M1", 8))));

        assertThat(版.差分(2).値()).extracting(違い -> 違い.区分() + " " + 違い.対象().ロット番号().値())
                .containsExactly("予定日変更 日", "予定日変更 機", "段取順変更 順", "数量変更 数", "追加 足す", "削除 消える");
        assertThat(版.差分(1).値()).isEmpty();
        assertThat(版.後から変わった(new ロット番号("残る"), 1)).isFalse();
        assertThat(版.後から変わった(new ロット番号("順"), 1)).isTrue();
        assertThat(版.後から変わった(new ロット番号("消える"), 1)).isFalse();
    }

    private static 計画の版 版(int 番号, 計画行... 行) {
        return new 計画の版(new 版番号(new 対象週(初日), 番号), LocalDateTime.of(2027, 1, 4, 9, 0), "planner",
                new 計画行一覧(List.of(行)));
    }

    private static 計画行 行(String ロット, int 数量, int 日数, String 設備, int 段取順) {
        return new 計画行(new ロット番号(ロット), 1, 数量,
                new 工程の予定(初日.plusDays(日数), new 設備コード(設備), 段取順));
    }
}
