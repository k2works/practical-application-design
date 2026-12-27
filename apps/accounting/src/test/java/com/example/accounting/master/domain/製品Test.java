package com.example.accounting.master.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.accounting.shared.業務ルール違反;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

/** 製品コード、名称、製品系列の指定の決まり（US-04）。 */
class 製品Test {

    @ParameterizedTest
    @ValueSource(strings = {"W", "P-001", "0123456789"})
    void 製品コードは_半角の英大文字と数字とハイフンで10文字まで(String 値) {
        assertThat(new 製品コード(値).値()).isEqualTo(値);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"p-001", "P 001", "Ｐ００１", "P_001", "01234567890"})
    void 形式の違う製品コードは断る(String 値) {
        assertThatThrownBy(() -> new 製品コード(値))
                .isInstanceOf(業務ルール違反.class)
                .hasMessage("コードは、半角の英大文字・数字・ハイフンで 10 文字までで入力してください。");
    }

    @Test
    void 名称は前後の空白を除き_100文字まで() {
        assertThat(new マスタ名(" W 製品 ").値()).isEqualTo("W 製品");
        assertThatThrownBy(() -> new マスタ名("　")).hasMessage("名称を入力してください。");
        assertThatThrownBy(() -> new マスタ名(null)).hasMessage("名称を入力してください。");
        assertThatThrownBy(() -> new マスタ名("あ".repeat(101))).hasMessage("名称は 100 文字以内で入力してください。");
    }

    @Test
    void 製品系列のコードは_今ある番号の次になる() {
        assertThat(製品系列コード.次の番号(List.of())).isEqualTo(new 製品系列コード("F-01"));
        assertThat(製品系列コード.次の番号(List.of(new 製品系列コード("F-02"), new 製品系列コード("F-09"))))
                .isEqualTo(new 製品系列コード("F-10"));
    }

    @Test
    void 製品系列は_選ぶか名称で追加するかのどちらか一方() {
        String 理由 = "製品系列は、一覧から選ぶか、新しい系列名を入れるかの、どちらか一方にしてください。";
        Optional<製品系列コード> 選んだ系列 = Optional.of(new 製品系列コード("F-01"));
        Optional<マスタ名> 新しい名称 = Optional.of(new マスタ名("サプリメント"));

        assertThatThrownBy(() -> new 製品系列の指定(Optional.empty(), Optional.empty())).hasMessage(理由);
        assertThatThrownBy(() -> new 製品系列の指定(選んだ系列, 新しい名称)).hasMessage(理由);
        assertThat(new 製品系列の指定(選んだ系列, Optional.empty()).選んだ系列()).isEqualTo(選んだ系列);
    }
}
