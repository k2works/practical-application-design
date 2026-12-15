package com.example.salesmanagement.customer.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.salesmanagement.shared.業務ルール違反;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** 画面の 1 つの入力欄から、電話番号の下 4 桁・全桁・会員番号・氏名のどれで探すかを決める（US-08）。 */
class 顧客の検索語Test {

    @ParameterizedTest
    @CsvSource({"4321,電話番号の下4桁", "090-5550-4321,電話番号", "09055504321,電話番号", "M-0123,会員番号か氏名", "佐藤,会員番号か氏名"})
    void 入力の種類を決める(String 入力, String 期待) {
        assertThat(new 顧客の検索語(入力).種類().name()).isEqualTo(期待);
    }

    @Test
    void 前後の空白は取り除く() {
        assertThat(new 顧客の検索語(" 佐藤 ").値()).isEqualTo("佐藤");
    }

    @Test
    void 電話番号の検索語は数字だけにそろえる() {
        assertThat(new 顧客の検索語("090-5550-4321").値()).isEqualTo("09055504321");
    }

    @Test
    void 空の検索語は作れない() {
        assertThatThrownBy(() -> new 顧客の検索語("  ")).isInstanceOf(業務ルール違反.class);
    }

    @Test
    void 数字が足りない短い入力は氏名か会員番号として扱う() {
        assertThat(new 顧客の検索語("12").種類().name()).isEqualTo("会員番号か氏名");
    }
}
