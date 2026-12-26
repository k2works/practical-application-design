package com.example.salesmanagement.productplan.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.salesmanagement.sales.domain.集計期間;
import com.example.salesmanagement.shared.業務ルール違反;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/** 販売反応を見る期間の指定（US-29）。指定がなければ、販売開始から今日まで。 */
class 期間の指定Test {

    private static final LocalDate 最初 = LocalDate.of(2030, 3, 18);
    private static final LocalDate 今日 = LocalDate.of(2030, 4, 1);

    @Test
    void 指定がなければ_最初の売上日から今日まで() {
        期間の指定 指定 = 期間の指定.既定();

        assertThat(指定.指定あり()).isFalse();
        assertThat(指定.決める(最初, 今日)).isEqualTo(new 集計期間(最初, 今日));
    }

    @Test
    void 指定がなくて長すぎるときは_今日から数えて上限の日数にする() {
        集計期間 期間 = 期間の指定.既定().決める(LocalDate.of(2028, 1, 1), 今日);

        assertThat(期間.終了()).isEqualTo(今日);
        assertThat(期間.日数()).isEqualTo(集計期間.日数の上限);
    }

    @Test
    void 開始だけ指定すると_今日まで() {
        assertThat(new 期間の指定(LocalDate.of(2030, 3, 20), null).決める(最初, 今日))
                .isEqualTo(new 集計期間(LocalDate.of(2030, 3, 20), 今日));
    }

    @Test
    void 終了だけ指定すると_最初の売上日から終了まで() {
        assertThat(new 期間の指定(null, LocalDate.of(2030, 3, 31)).決める(最初, 今日))
                .isEqualTo(new 集計期間(最初, LocalDate.of(2030, 3, 31)));
    }

    @Test
    void 終了が最初の売上日より前なら_開始も同じ日にする() {
        assertThat(new 期間の指定(null, LocalDate.of(2030, 3, 10)).決める(最初, 今日))
                .isEqualTo(new 集計期間(LocalDate.of(2030, 3, 10), LocalDate.of(2030, 3, 10)));
    }

    @Test
    void 両方指定すると_そのまま期間になり_最初の売上日より前から見ることもできる() {
        期間の指定 指定 = new 期間の指定(LocalDate.of(2030, 3, 1), LocalDate.of(2030, 3, 31));

        assertThat(指定.指定あり()).isTrue();
        assertThat(指定.決める(最初, 今日)).isEqualTo(new 集計期間(LocalDate.of(2030, 3, 1), LocalDate.of(2030, 3, 31)));
    }

    @Test
    void 開始が終了より後や_366日を超える指定は_断る() {
        期間の指定 逆順 = new 期間の指定(LocalDate.of(2030, 4, 1), LocalDate.of(2030, 3, 1));
        期間の指定 長すぎる = new 期間の指定(LocalDate.of(2029, 3, 31), LocalDate.of(2030, 4, 1));
        assertThatThrownBy(() -> 逆順.決める(最初, 今日))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("期間の開始は、終了の日以前");
        assertThatThrownBy(() -> 長すぎる.決める(最初, 今日))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("366 日まで");
        assertThat(new 期間の指定(LocalDate.of(2029, 4, 1), LocalDate.of(2030, 4, 1)).決める(最初, 今日).日数())
                .as("366 日ちょうどは受ける").isEqualTo(366);
    }
}
