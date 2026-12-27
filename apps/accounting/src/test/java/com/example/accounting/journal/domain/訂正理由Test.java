package com.example.accounting.journal.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.accounting.shared.業務ルール違反;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class 訂正理由Test {

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "  ")
    void 理由は空にできない(String 値) {
        assertThatThrownBy(() -> new 訂正理由(値)).isInstanceOf(業務ルール違反.class);
    }

    @Test
    void 二百文字まで() {
        String 上限 = "あ".repeat(200);
        String 超過 = 上限 + "あ";

        assertThat(new 訂正理由(上限).値()).isEqualTo(上限);
        assertThatThrownBy(() -> new 訂正理由(超過)).isInstanceOf(業務ルール違反.class);
    }
}
