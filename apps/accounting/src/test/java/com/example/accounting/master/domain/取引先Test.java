package com.example.accounting.master.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.accounting.shared.業務ルール違反;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

/** 取引先コード、区分、登録番号の決まり（US-05）。 */
class 取引先Test {

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"c-001", "C 001", "C_001", "01234567890"})
    void 形式の違う取引先コードは断る(String 値) {
        assertThatThrownBy(() -> new 取引先コード(値))
                .isInstanceOf(業務ルール違反.class)
                .hasMessage("コードは、半角の英大文字・数字・ハイフンで 10 文字までで入力してください。");
    }

    @Test
    void 区分は4つ() {
        assertThat(Stream.of(取引先区分.values()).map(取引先区分::名称))
                .containsExactly("取り扱い店", "OEM 委託先", "仕入先", "その他");
        assertThat(取引先区分.名称から("OEM 委託先")).isEqualTo(取引先区分.OEM委託先);
        assertThatThrownBy(() -> 取引先区分.名称から("")).hasMessage("区分を選んでください。");
    }

    @Test
    void 登録番号は_Tと13桁の数字() {
        assertThat(new 登録番号("T1234567890123").値()).isEqualTo("T1234567890123");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"1234567890123", "T123456789012", "T12345678901234", "t1234567890123",
            "T123456789012A", "T１２３４５６７８９０１２３"})
    void 形式の違う登録番号は断る(String 値) {
        assertThatThrownBy(() -> new 登録番号(値))
                .isInstanceOf(業務ルール違反.class)
                .hasMessage("登録番号は、T と 13 桁の数字（半角）で入力してください。");
    }
}
