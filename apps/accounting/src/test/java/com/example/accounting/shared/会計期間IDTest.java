package com.example.accounting.shared;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** 会計期間は、決算期（開始日の西暦年）と月度（年度の何か月目か）で指す。 */
class 会計期間IDTest {

    @Test
    void 決算期は開始日の西暦年() {
        assertThat(決算期.開始日から求める(LocalDate.of(2027, 4, 1))).isEqualTo(new 決算期(2027));
    }

    @ParameterizedTest
    @ValueSource(ints = {999, 10_000})
    void 年が4桁でない決算期は断る(int 年) {
        assertThatThrownBy(() -> new 決算期(年))
                .isInstanceOf(業務ルール違反.class).hasMessage("年は 4 桁で入力してください。");
    }

    @ParameterizedTest
    @ValueSource(ints = {1000, 9999})
    void 年が4桁なら使える(int 年) {
        assertThat(new 決算期(年).値()).isEqualTo(年);
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 12})
    void 月度は1から12まで(int 値) {
        assertThat(new 会計期間ID(new 決算期(2027), new 月度(値)).月度().値()).isEqualTo(値);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 13})
    void ほかの月度は断る(int 値) {
        assertThatThrownBy(() -> new 月度(値))
                .isInstanceOf(業務ルール違反.class).hasMessage("月度は 1〜12 にしてください。");
    }
}
