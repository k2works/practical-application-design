package com.example.salesmanagement.retail.domain;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.権限違反;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class 後入力の規則Test {

    private static final LocalDateTime 今 = LocalDateTime.of(2030, 4, 1, 10, 0);

    @Test
    void 当日の過去の時刻は店舗スタッフでも入力できる() {
        assertThatCode(() -> new 後入力の規則(今, false).確かめる(今.minusHours(3))).doesNotThrowAnyException();
    }

    @Test
    void 七日前までは店舗スタッフが入力できる() {
        assertThatCode(() -> new 後入力の規則(今, false).確かめる(今.minusDays(7))).doesNotThrowAnyException();
    }

    @Test
    void 七日より前は専務だけが入力できる() {
        LocalDateTime 八日前 = 今.minusDays(8);

        後入力の規則 店舗スタッフ = new 後入力の規則(今, false);
        後入力の規則 専務 = new 後入力の規則(今, true);

        assertThatThrownBy(() -> 店舗スタッフ.確かめる(八日前))
                .isInstanceOf(権限違反.class).hasMessage("7 日より前の販売の後入力は、専務だけができます");
        assertThatCode(() -> 専務.確かめる(八日前)).doesNotThrowAnyException();
    }

    @Test
    void 未来の日時は断る() {
        後入力の規則 規則 = new 後入力の規則(今, true);
        LocalDateTime 未来 = 今.plusMinutes(1);

        assertThatThrownBy(() -> 規則.確かめる(未来))
                .isInstanceOf(業務ルール違反.class).hasMessage("販売の日時は、いまより前を指定してください");
    }

    @Test
    void 七日より前かどうかは_日付で数える() {
        LocalDateTime 七日前の朝 = LocalDateTime.of(2030, 3, 25, 0, 0);

        assertThatCode(() -> new 後入力の規則(今, false).確かめる(七日前の朝)).doesNotThrowAnyException();
    }

    @Test
    void 八日前の終わりの1分は店舗スタッフには断る() {
        LocalDateTime 八日前の夜 = LocalDateTime.of(2030, 3, 24, 23, 59);

        後入力の規則 店舗スタッフ = new 後入力の規則(今, false);

        assertThatThrownBy(() -> 店舗スタッフ.確かめる(八日前の夜))
                .isInstanceOf(権限違反.class);
    }

    @Test
    void いまちょうどは入力できる() {
        後入力の規則 店舗スタッフ = new 後入力の規則(今, false);

        assertThatCode(() -> 店舗スタッフ.確かめる(今)).doesNotThrowAnyException();
    }
}
