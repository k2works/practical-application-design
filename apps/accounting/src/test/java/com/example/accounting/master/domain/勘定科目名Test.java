package com.example.accounting.master.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.accounting.shared.業務ルール違反;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

/** 勘定科目の名称（データモデル 4.1.2）。 */
class 勘定科目名Test {

    @Test
    void 前後の空白を除く() {
        assertThat(new 勘定科目名("　売掛金 ").値()).isEqualTo("売掛金");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "　"})
    void 空の名称は作れない(String 値) {
        assertThatThrownBy(() -> new 勘定科目名(値))
                .isInstanceOf(業務ルール違反.class).hasMessage("名称を入力してください。");
    }

    @Test
    void 百文字まで使える() {
        assertThat(new 勘定科目名("あ".repeat(100)).値()).hasSize(100);
        String 長すぎる名称 = "あ".repeat(101);
        assertThatThrownBy(() -> new 勘定科目名(長すぎる名称))
                .isInstanceOf(業務ルール違反.class).hasMessage("名称は 100 文字以内で入力してください。");
    }

    @Test
    void 略名は50文字で切る() {
        assertThat(new 勘定科目名("売掛金").略名()).isEqualTo("売掛金");
        assertThat(new 勘定科目名("あ".repeat(51)).略名()).isEqualTo("あ".repeat(50));
    }
}
