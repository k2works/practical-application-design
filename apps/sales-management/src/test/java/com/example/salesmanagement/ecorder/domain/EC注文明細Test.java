package com.example.salesmanagement.ecorder.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.salesmanagement.shared.業務ルール違反;
import org.junit.jupiter.api.Test;

/** EC の注文番号・商品コード・明細の検査。数量の上限は、商品・販売の規則に任せ、ここには書かない。 */
class EC注文明細Test {

    @Test
    void 注文番号と商品コードは_空を断り_上限を超えたら断る() {
        assertThatThrownBy(() -> new EC注文番号(" "))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("EC 注文番号がありません");
        String 長すぎる = "N".repeat(65);
        assertThatThrownBy(() -> new EC注文番号(長すぎる))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("64 文字まで");
        assertThat(new EC注文番号("N".repeat(64)).値()).hasSize(64);
        assertThatThrownBy(() -> new EC商品コード(""))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("EC 商品コードがありません");
    }

    @Test
    void 明細の数量は_1_以上_金額は_0_円以上() {
        assertThatThrownBy(() -> EC注文明細.作る("SKU-1", 0, 500))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("数量は 1 以上");
        assertThatThrownBy(() -> EC注文明細.作る("SKU-1", 1, -1))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("金額は 0 円以上");
        assertThat(EC注文明細.作る("SKU-1", 1, 0).数量()).isEqualTo(1);
    }
}
