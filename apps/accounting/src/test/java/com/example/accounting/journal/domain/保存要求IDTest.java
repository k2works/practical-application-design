package com.example.accounting.journal.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.accounting.shared.業務ルール違反;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

/** 端末が付ける保存要求の番号。 */
class 保存要求IDTest {

    @Test
    void UUIDを受け付ける() {
        String 値 = UUID.randomUUID().toString();

        assertThat(new 保存要求ID(値).値()).isEqualTo(値);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", " ", "要求-1", "1234567890123456789012345678901234567"})
    void 空と_記号や37文字以上は断る(String 値) {
        assertThatThrownBy(() -> new 保存要求ID(値))
                .isInstanceOf(業務ルール違反.class)
                .hasMessage("保存要求 ID は、半角の英数字とハイフンの 36 文字以内にしてください。");
    }
}
