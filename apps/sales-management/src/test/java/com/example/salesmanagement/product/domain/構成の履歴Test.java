package com.example.salesmanagement.product.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.金額;
import java.util.List;
import org.junit.jupiter.api.Test;

class 構成の履歴Test {

    private static final ギフトセット構成 初版 = 版(1, "PD1", 1);
    private static final ギフトセット構成 二版 = 版(2, "PD2", 3);

    @Test
    void 今の構成はいちばん大きい版() {
        assertThat(new 構成の履歴(List.of(二版, 初版)).今の構成()).contains(二版);
        assertThat(new 構成の履歴(List.of(初版, 二版)).版の一覧()).containsExactly(二版, 初版);
        assertThat(new 構成の履歴(List.of()).今の構成()).isEmpty();
    }

    @Test
    void 参考原価は原価かける数量の合計() {
        原価の一覧 原価 = new 原価の一覧(List.of(new 構成の原価(new 金額(800), 2), new 構成の原価(new 金額(1500), 1)));

        assertThat(原価.参考原価()).contains(new 金額(3100));
    }

    @Test
    void 原価のない商品があると参考原価は出さない() {
        原価の一覧 原価 = new 原価の一覧(List.of(new 構成の原価(new 金額(800), 2), new 構成の原価(null, 1)));

        assertThat(原価.参考原価()).isEmpty();
    }

    private static ギフトセット構成 版(int 版, String コード, int 数量) {
        return new ギフトセット構成(版, new 構成明細の一覧(List.of(new 構成明細(new 商品コード(コード), 数量))));
    }
}
