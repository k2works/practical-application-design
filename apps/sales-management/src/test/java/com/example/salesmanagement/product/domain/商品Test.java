package com.example.salesmanagement.product.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.販売単位;
import com.example.salesmanagement.shared.販路;
import com.example.salesmanagement.shared.金額;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class 商品Test {

    private static final LocalDate 開始日 = LocalDate.of(2027, 2, 1);

    @ParameterizedTest
    @CsvSource({
        "食肉, 計量売り, 冷蔵", "食肉, 個数売り, 冷凍", "加工品, 個数売り, 冷蔵",
        "総菜, 個数売り, 常温", "半調理品, 個数売り, 冷凍"
    })
    void 区分が選べる販売単位と温度帯で扱える(商品区分 区分, 販売単位 単位, 温度帯 温度) {
        assertThat(new 取扱区分(区分, 単位, 温度).販売単位()).isEqualTo(単位);
    }

    @ParameterizedTest
    @CsvSource({
        "加工品, 計量売り, 冷蔵", "総菜, 計量売り, 常温", "総菜, 個数売り, 冷蔵",
        "加工品, 個数売り, 常温", "半調理品, 仕様売り, 冷蔵"
    })
    void 整合しない区分と販売単位と温度帯は扱えない(商品区分 区分, 販売単位 単位, 温度帯 温度) {
        assertThatThrownBy(() -> new 取扱区分(区分, 単位, 温度)).isInstanceOf(業務ルール違反.class);
    }

    @Test
    void 商品名が空だと生成できない() {
        assertThatThrownBy(() -> new 商品名("　", "はむ")).isInstanceOf(業務ルール違反.class);
    }

    @Test
    void 単価は1円以上() {
        金額 零円 = new 金額(0);

        assertThatThrownBy(() -> new 単価(零円)).isInstanceOf(業務ルール違反.class);
    }

    @Test
    void 適用開始日より前は価格が無い() {
        販売条件の履歴 条件 = new 販売条件の履歴(new 販路別販売条件(販路.直営小売, new 単価(new 金額(1200)), 開始日));

        assertThat(条件.有効な単価(販路.直営小売, 開始日.minusDays(1))).isEmpty();
        assertThat(条件.有効な単価(販路.直営小売, 開始日)).contains(new 単価(new 金額(1200)));
        assertThat(条件.有効な単価(販路.EC, 開始日)).isEmpty();
    }

    @ParameterizedTest
    @CsvSource({"食肉, 商品, true", "加工品, 製品, true", "総菜, 製品, false", "半調理品, 製品, true", "ギフトセット, 製品, true"})
    void 区分は会計上の扱いと在庫管理の有無を持つ(商品区分 区分, String 会計区分, boolean 在庫を管理する) {
        assertThat(区分.会計区分()).isEqualTo(会計区分);
        assertThat(区分.在庫を管理する()).isEqualTo(在庫を管理する);
    }

}
