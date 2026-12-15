package com.example.salesmanagement.product.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.salesmanagement.shared.業務ルール違反;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class 適用期間Test {

    private static final LocalDate 十日 = LocalDate.of(2030, 4, 10);

    @Test
    void 開始日が終了日より後だと作れない() {
        LocalDate 前日 = 十日.minusDays(1);

        assertThatThrownBy(() -> new 適用期間(十日, 前日)).isInstanceOf(業務ルール違反.class);
    }

    @Test
    void 開始日と終了日の両端を含む() {
        適用期間 期間 = new 適用期間(十日, 十日.plusDays(5));

        assertThat(期間.含む(十日.minusDays(1))).isFalse();
        assertThat(期間.含む(十日)).isTrue();
        assertThat(期間.含む(十日.plusDays(5))).isTrue();
        assertThat(期間.含む(十日.plusDays(6))).isFalse();
    }

    @Test
    void 終了日がなければ開始日以降はずっと含む() {
        適用期間 期間 = 適用期間.開始日から(十日);

        assertThat(期間.含む(十日.minusDays(1))).isFalse();
        assertThat(期間.含む(十日.plusYears(10))).isTrue();
    }

    @Test
    void 一日でも重なれば重なる() {
        適用期間 期間 = new 適用期間(十日, 十日.plusDays(5));

        assertThat(期間.重なる(new 適用期間(十日.plusDays(5), 十日.plusDays(9)))).isTrue();
        assertThat(期間.重なる(new 適用期間(十日.plusDays(6), 十日.plusDays(9)))).isFalse();
        assertThat(期間.重なる(適用期間.開始日から(十日.minusDays(3)))).isTrue();
        assertThat(期間.重なる(new 適用期間(十日.minusDays(3), 十日.minusDays(1)))).isFalse();
    }
}
