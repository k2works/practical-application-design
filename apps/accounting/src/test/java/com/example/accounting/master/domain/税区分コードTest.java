package com.example.accounting.master.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.accounting.shared.業務ルール違反;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

/** 税区分コードは 2 桁の数字。 */
class 税区分コードTest {

    @Test
    void 二桁の数字を使える() {
        assertThat(new 税区分コード("08").値()).isEqualTo("08");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"8", "100", "1a", "１２"})
    void ほかの形は断る(String 値) {
        assertThatThrownBy(() -> new 税区分コード(値))
                .isInstanceOf(業務ルール違反.class).hasMessage("税区分を選んでください。");
    }
}
