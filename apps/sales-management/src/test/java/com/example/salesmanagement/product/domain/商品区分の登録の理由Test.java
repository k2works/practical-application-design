package com.example.salesmanagement.product.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/** 単品として登録できない区分は、商品区分が自分で理由を言う（US-01、US-05）。 */
class 商品区分の登録の理由Test {

    @Test
    void ギフトセットは単品として登録できない理由を言う() {
        assertThat(商品区分.ギフトセット.単品で登録できない理由()).contains("ギフトセットは単品として登録できません");
    }

    @ParameterizedTest
    @EnumSource(value = 商品区分.class, mode = EnumSource.Mode.EXCLUDE, names = "ギフトセット")
    void ギフトセット以外は理由がない(商品区分 区分) {
        assertThat(区分.単品で登録できない理由()).isEmpty();
    }
}
