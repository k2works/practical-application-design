package com.example.salesmanagement.customer.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.salesmanagement.shared.業務ルール違反;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** 顧客の識別キー。電話番号か会員番号の少なくとも一方がなければ、最終消費者は登録できない（US-07）。 */
class 顧客識別Test {

    @Test
    void 電話番号だけでも会員番号だけでも作れる() {
        assertThat(new 顧客識別(new 電話番号("090-1234-5678"), null).電話番号()).isNotNull();
        assertThat(new 顧客識別(null, new 会員番号("M-0001")).会員番号()).isNotNull();
    }

    @Test
    void どちらもない識別は作れない() {
        電話番号 なし電話 = null;
        会員番号 なし会員 = null;

        assertThatThrownBy(() -> new 顧客識別(なし電話, なし会員))
                .isInstanceOf(業務ルール違反.class)
                .hasMessageContaining("電話番号か会員番号");
    }

    @Test
    void 電話番号は数字だけにそろえる() {
        assertThat(new 電話番号("090-1234 5678").値()).isEqualTo("09012345678");
        assertThat(new 電話番号("03-1234-5678").値()).isEqualTo("0312345678");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "123", "090-1234-56789", "電話番号", "090-abcd-5678"})
    void 桁数や文字が誤った電話番号は作れない(String 誤り) {
        assertThatThrownBy(() -> new 電話番号(誤り))
                .isInstanceOf(業務ルール違反.class)
                .hasMessageContaining("電話番号");
    }

    @Test
    void 会員番号は前後の空白を除き_20_文字以内() {
        assertThat(new 会員番号(" M-0001 ").値()).isEqualTo("M-0001");
        String 長すぎる = "1".repeat(21);

        assertThatThrownBy(() -> new 会員番号(" ")).isInstanceOf(業務ルール違反.class);
        assertThatThrownBy(() -> new 会員番号(長すぎる)).isInstanceOf(業務ルール違反.class);
    }

    @Test
    void 電話番号が同じで会員番号がなければ別人として登録できない() {
        顧客の一覧 既存 = new 顧客の一覧(List.of(顧客("CST000001", "09012345678", "M-0001")));

        assertThat(new 顧客識別(new 電話番号("090-1234-5678"), null).別人として登録できる(既存)).isFalse();
    }

    @Test
    void 電話番号が同じでも新しい会員番号があれば別人として登録できる() {
        顧客の一覧 既存 = new 顧客の一覧(List.of(顧客("CST000001", "09012345678", "M-0001")));

        assertThat(new 顧客識別(new 電話番号("090-1234-5678"), new 会員番号("M-0002")).別人として登録できる(既存))
                .isTrue();
    }

    @Test
    void 会員番号が同じなら登録できない() {
        顧客の一覧 既存 = new 顧客の一覧(List.of(顧客("CST000001", "09012345678", "M-0001")));

        assertThat(new 顧客識別(new 電話番号("080-0000-0000"), new 会員番号("M-0001")).別人として登録できる(既存))
                .isFalse();
    }

    @Test
    void 候補がなければ登録できる() {
        assertThat(new 顧客識別(new 電話番号("090-1234-5678"), null).別人として登録できる(new 顧客の一覧(List.of())))
                .isTrue();
    }

    private static 顧客 顧客(String 番号, String 電話, String 会員) {
        return new 顧客(new com.example.salesmanagement.shared.顧客番号(番号), new 顧客名("既存 太郎"),
                new 顧客識別(new 電話番号(電話), new 会員番号(会員)));
    }
}
