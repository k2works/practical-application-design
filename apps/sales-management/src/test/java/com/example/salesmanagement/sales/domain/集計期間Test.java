package com.example.salesmanagement.sales.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.salesmanagement.shared.業務ルール違反;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/** 売上を見る期間。日・週（月曜始まり）・月・任意。前期は、直前の同じ長さの期間（IT5 Q6）。 */
class 集計期間Test {

    @Test
    void 日は同じ日を始まりと終わりにする() {
        集計期間 期間 = 集計期間.日(LocalDate.of(2030, 4, 3));

        assertThat(期間.開始()).isEqualTo(LocalDate.of(2030, 4, 3));
        assertThat(期間.終了()).isEqualTo(LocalDate.of(2030, 4, 3));
        assertThat(期間.日数()).isEqualTo(1);
    }

    @Test
    void 週は月曜始まりで日曜までになる() {
        // 2030-04-03 は水曜日
        集計期間 期間 = 集計期間.週(LocalDate.of(2030, 4, 3));

        assertThat(期間.開始()).isEqualTo(LocalDate.of(2030, 4, 1));
        assertThat(期間.終了()).isEqualTo(LocalDate.of(2030, 4, 7));
        assertThat(期間.日数()).isEqualTo(7);
    }

    @Test
    void 日曜の週は前の月曜から始まる() {
        集計期間 期間 = 集計期間.週(LocalDate.of(2030, 4, 7));

        assertThat(期間.開始()).isEqualTo(LocalDate.of(2030, 4, 1));
    }

    @Test
    void 月は月初から月末までになる() {
        集計期間 期間 = 集計期間.月(LocalDate.of(2030, 2, 14));

        assertThat(期間.開始()).isEqualTo(LocalDate.of(2030, 2, 1));
        assertThat(期間.終了()).isEqualTo(LocalDate.of(2030, 2, 28));
        assertThat(期間.日数()).isEqualTo(28);
    }

    @Test
    void 前の期間は直前の同じ長さの期間() {
        集計期間 前 = 集計期間.週(LocalDate.of(2030, 4, 3)).前の期間();

        assertThat(前.開始()).isEqualTo(LocalDate.of(2030, 3, 25));
        assertThat(前.終了()).isEqualTo(LocalDate.of(2030, 3, 31));
    }

    @Test
    void 月の前期は同じ日数だけ前になる() {
        // 3 月は 31 日。直前の 31 日は 2030-01-29 から 2030-02-28
        集計期間 前 = 集計期間.月(LocalDate.of(2030, 3, 10)).前の期間();

        assertThat(前.日数()).isEqualTo(31);
        assertThat(前.終了()).isEqualTo(LocalDate.of(2030, 2, 28));
    }

    @Test
    void 任意の期間は開始が終了以前でなければ断る() {
        LocalDate 開始 = LocalDate.of(2030, 4, 2);
        LocalDate 終了 = LocalDate.of(2030, 4, 1);

        assertThatThrownBy(() -> 集計期間.任意(開始, 終了))
                .isInstanceOf(業務ルール違反.class)
                .hasMessage("期間の開始は、終了の日以前にしてください");
    }

    @Test
    void 任意の期間は366日まで() {
        LocalDate 開始 = LocalDate.of(2030, 1, 1);

        assertThat(集計期間.任意(開始, 開始.plusDays(365)).日数()).isEqualTo(366);
        LocalDate 越える = 開始.plusDays(366);
        assertThatThrownBy(() -> 集計期間.任意(開始, 越える))
                .isInstanceOf(業務ルール違反.class)
                .hasMessage("期間は 366 日までにしてください");
    }

    @Test
    void 日付がなければ断る() {
        assertThatThrownBy(() -> 集計期間.日(null))
                .isInstanceOf(業務ルール違反.class)
                .hasMessage("日付を指定してください");
    }

    @Test
    void 閏年の2月は29日まである() {
        集計期間 期間 = 集計期間.月(LocalDate.of(2032, 2, 10));

        assertThat(期間.終了()).isEqualTo(LocalDate.of(2032, 2, 29));
        assertThat(期間.日数()).isEqualTo(29);
    }

    @Test
    void 年をまたぐ週は前の年の月曜から始まる() {
        // 2031-01-02 は木曜日。その週の月曜は 2030-12-30
        集計期間 期間 = 集計期間.週(LocalDate.of(2031, 1, 2));

        assertThat(期間.開始()).isEqualTo(LocalDate.of(2030, 12, 30));
        assertThat(期間.終了()).isEqualTo(LocalDate.of(2031, 1, 5));
    }

    @Test
    void 三十日の月の前期は直前の30日になる() {
        // 4 月は 30 日。直前の 30 日は 2030-03-02 から 2030-03-31
        集計期間 前 = 集計期間.月(LocalDate.of(2030, 4, 15)).前の期間();

        assertThat(前.日数()).isEqualTo(30);
        assertThat(前.開始()).isEqualTo(LocalDate.of(2030, 3, 2));
        assertThat(前.終了()).isEqualTo(LocalDate.of(2030, 3, 31));
    }
}
