package com.example.salesmanagement.stock.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.salesmanagement.shared.業務ルール違反;
import org.junit.jupiter.api.Test;

class 再送防止の識別子Test {

    @Test
    void 空や空白は_識別子なしとして扱う() {
        assertThat(再送防止の識別子.画面の値(null).ある()).isFalse();
        assertThat(再送防止の識別子.画面の値("").ある()).isFalse();
        assertThat(再送防止の識別子.画面の値("  ").ある()).isFalse();
        assertThat(再送防止の識別子.なし().ある()).isFalse();
    }

    @Test
    void 英数字とハイフンの識別子は_前後の空白を除いて受ける() {
        再送防止の識別子 識別子 = 再送防止の識別子.画面の値(" 3f2b8c1e-aaaa-4bbb-8ccc-0123456789ab ");

        assertThat(識別子.ある()).isTrue();
        assertThat(識別子.値()).isEqualTo("3f2b8c1e-aaaa-4bbb-8ccc-0123456789ab");
    }

    @Test
    void 長すぎる値や_使えない文字を含む値は断る() {
        String 長すぎる = "a".repeat(37);
        assertThatThrownBy(() -> 再送防止の識別子.画面の値(長すぎる)).isInstanceOf(業務ルール違反.class);
        assertThatThrownBy(() -> 再送防止の識別子.画面の値("abc def")).isInstanceOf(業務ルール違反.class);
        assertThatThrownBy(() -> 再送防止の識別子.画面の値("abc'; DROP")).isInstanceOf(業務ルール違反.class);
    }

    @Test
    void 新しく作る識別子は_毎回違う() {
        assertThat(再送防止の識別子.新しく作る().値()).isNotEqualTo(再送防止の識別子.新しく作る().値());
    }
}
