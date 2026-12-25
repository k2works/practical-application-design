package com.example.accounting.shared;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

/** 勘定科目コードは 5 桁の数字（データモデル 3.1）。 */
class 勘定科目コードTest {

    @Test
    void 先頭の1桁が大分類の番号になる() {
        assertThat(new 勘定科目コード("11410").大分類の番号()).isEqualTo(1);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"1141", "114100", "1141a", "11410 ", "１１４１０", "11410\n", "01410"})
    void 五桁の数字でないコードは作れない(String 値) {
        assertThatThrownBy(() -> new 勘定科目コード(値))
                .isInstanceOf(業務ルール違反.class)
                .hasMessage("コードは、1〜9 で始まる 5 桁の数字（半角）で入力してください。");
    }
}
