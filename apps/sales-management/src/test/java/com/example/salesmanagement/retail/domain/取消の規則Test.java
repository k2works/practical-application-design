package com.example.salesmanagement.retail.domain;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.salesmanagement.shared.権限違反;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/** 取消の規則：当日は店舗スタッフ以上、前日以前は専務だけ（US-14）。 */
class 取消の規則Test {

    private static final LocalDate 今日 = LocalDate.of(2027, 3, 16);

    @Test
    void 当日の販売は前日以前の権限がなくても取り消せる() {
        assertThatCode(() -> new 取消の規則(今日, false).確かめる(今日)).doesNotThrowAnyException();
    }

    @Test
    void 前日以前の販売は権限がなければ断られる() {
        取消の規則 規則 = new 取消の規則(今日, false);
        LocalDate 前日 = 今日.minusDays(1);

        assertThatThrownBy(() -> 規則.確かめる(前日))
                .isInstanceOf(権限違反.class).hasMessageContaining("専務");
    }

    @Test
    void 前日以前の販売でも権限があれば取り消せる() {
        assertThatCode(() -> new 取消の規則(今日, true).確かめる(今日.minusDays(1))).doesNotThrowAnyException();
        assertThatCode(() -> new 取消の規則(今日, true).確かめる(今日.minusYears(1))).doesNotThrowAnyException();
    }
}
