package com.example.salesmanagement.stock.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.業務ルール違反;
import java.util.List;
import org.junit.jupiter.api.Test;

class 引当Test {

    private static final 商品コード 商品 = new 商品コード("PD000001");
    private static final 呼び出し元 元 = new 呼び出し元("出庫指示", "SHIP-1");

    private static 引当 確定した() {
        引当の計画 計画 = new 引当の計画(
                new 引当明細の一覧(List.of(new 引当明細(new ロット番号("L-1"), 4))), 0);
        return 引当.確定する(new 引当番号("ALLOC-1"), 商品, 元, 計画);
    }

    @Test
    void US32_確定した引当は引当済みで_明細を持つ() {
        引当 引当 = 確定した();

        assertThat(引当.状態()).isEqualTo(引当の状態.引当済み);
        assertThat(引当.明細().合計()).isEqualTo(4);
    }

    @Test
    void US32_4a_不足があるとき_確定しない() {
        引当の計画 不足 = new 引当の計画(new 引当明細の一覧(List.of(new 引当明細(new ロット番号("L-1"), 3))), 2);

        引当番号 番号 = new 引当番号("ALLOC-2");
        assertThatThrownBy(() -> 引当.確定する(番号, 商品, 元, 不足))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("不足").hasMessageContaining("2");
    }

    @Test
    void US32_3a_出庫すると出庫済になる() {
        assertThat(確定した().出庫する().状態()).isEqualTo(引当の状態.出庫済);
    }

    @Test
    void US32_5a_出庫前なら取り消せる() {
        assertThat(確定した().取り消す().状態()).isEqualTo(引当の状態.取消);
    }

    @Test
    void US32_5b_出庫済は取り消せない() {
        引当 出庫済 = 確定した().出庫する();

        assertThatThrownBy(出庫済::取り消す)
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("出庫済");
    }

    @Test
    void US32_3b_取消済や出庫済は_もう一度出庫できない() {
        引当 取消済 = 確定した().取り消す();
        引当 出庫済 = 確定した().出庫する();

        assertThatThrownBy(取消済::出庫する).isInstanceOf(業務ルール違反.class);
        assertThatThrownBy(出庫済::出庫する).isInstanceOf(業務ルール違反.class);
    }

    @Test
    void US32_8c_呼び出し元と番号は空にできない() {
        assertThatThrownBy(() -> new 呼び出し元("", "X")).isInstanceOf(業務ルール違反.class);
        assertThatThrownBy(() -> new 引当番号(" ")).isInstanceOf(業務ルール違反.class);
    }
}
