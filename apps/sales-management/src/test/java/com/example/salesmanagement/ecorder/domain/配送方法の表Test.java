package com.example.salesmanagement.ecorder.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.商品の温度帯の照会;
import com.example.salesmanagement.shared.業務ルール違反;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/** 温度帯から配送方法を決める表（H22。仮）。 */
class 配送方法の表Test {

    private static final 商品コード 肉 = new 商品コード("P-MEAT");
    private static final 商品コード 缶 = new 商品コード("P-CAN");
    private static final 商品コード 氷 = new 商品コード("P-ICE");

    private final 商品の温度帯の照会 温度帯 = 商品 -> Optional.ofNullable(
            Map.of(肉, "冷蔵", 缶, "常温", 氷, "冷凍").get(商品));

    private static EC引当の行の一覧 行(商品コード... 商品) {
        return new EC引当の行の一覧(java.util.Arrays.stream(商品).map(一つ -> new EC引当の行(一つ, 1)).toList());
    }

    @Test
    void 仮の表は_温度帯ごとに同じ名前の便を返す() {
        配送方法の表 表 = 配送方法の表.仮の表();

        assertThat(表.決める(行(缶), 温度帯)).isEqualTo(配送方法.常温便);
        assertThat(表.決める(行(肉), 温度帯)).isEqualTo(配送方法.冷蔵便);
        assertThat(表.決める(行(氷), 温度帯)).isEqualTo(配送方法.冷凍便);
    }

    @Test
    void 常温と冷蔵が混ざる注文は_冷蔵便にまとめる() {
        配送方法の表 表 = 配送方法の表.仮の表();

        assertThat(表.決める(行(缶, 肉), 温度帯)).isEqualTo(配送方法.冷蔵便);
        assertThat(表.決める(行(肉, 缶), 温度帯)).isEqualTo(配送方法.冷蔵便);
        assertThat(表.決める(行(缶, 氷), 温度帯)).isEqualTo(配送方法.冷凍便);
    }

    @Test
    void 冷蔵と冷凍が混ざる注文は_黙って冷凍便にせず_決めずに断る() {
        配送方法の表 表 = 配送方法の表.仮の表();
        EC引当の行の一覧 肉と氷 = 行(肉, 氷);
        EC引当の行の一覧 氷と肉 = 行(氷, 肉);
        EC引当の行の一覧 三つ = 行(缶, 肉, 氷);

        assertThatThrownBy(() -> 表.決める(肉と氷, 温度帯)).isInstanceOf(業務ルール違反.class)
                .hasMessageContaining("冷蔵と冷凍");
        assertThatThrownBy(() -> 表.決める(氷と肉, 温度帯)).isInstanceOf(業務ルール違反.class);
        assertThatThrownBy(() -> 表.決める(三つ, 温度帯)).isInstanceOf(業務ルール違反.class);
    }

    @Test
    void 温度帯が分からない商品がある注文は_決めずに断る() {
        配送方法の表 表 = 配送方法の表.仮の表();
        EC引当の行の一覧 不明 = 行(缶, new 商品コード("P-NONE"));

        assertThatThrownBy(() -> 表.決める(不明, 温度帯))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("温度帯が分からない");
    }

    @Test
    void 表に無い温度帯は_決めずに断る() {
        配送方法の表 表 = new 配送方法の表(Map.of("常温", 配送方法.常温便));
        EC引当の行の一覧 冷凍 = 行(氷);

        assertThatThrownBy(() -> 表.決める(冷凍, 温度帯))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("配送方法が決まっていません");
    }

    @Test
    void 明細が無ければ_決めずに断る() {
        配送方法の表 表 = 配送方法の表.仮の表();
        EC引当の行の一覧 空 = new EC引当の行の一覧(List.of());

        assertThatThrownBy(() -> 表.決める(空, 温度帯)).isInstanceOf(業務ルール違反.class);
    }
}
