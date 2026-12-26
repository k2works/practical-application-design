package com.example.salesmanagement.productplan.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.金額;
import java.util.function.Supplier;
import org.assertj.core.api.AbstractThrowableAssert;
import org.junit.jupiter.api.Test;

/** US-27 商品企画の状態と採否の規則。 */
class 商品企画Test {

    private static 商品企画 企画() {
        return 商品企画.起こす(new 企画番号("PLAN-0001"), "冷凍ハンバーグの惣菜化", "在庫の冷凍肉を使い切る", "店頭・ギフト");
    }

    /** 操作が例外で断られることを確かめる。値を返す操作を、メソッド参照で渡す（戻り値を無視する警告を避ける）。 */
    private static AbstractThrowableAssert<?, ? extends Throwable> 断られる(Supplier<?> 操作) {
        return assertThatThrownBy(操作::get);
    }

    private static 商品企画 試作評価の企画() {
        return 企画().試作を記録する(new 試作の記録("焼き色はよい", new 金額(320)));
    }

    @Test
    void 起こした企画は_企画中で_試作も理由も無い() {
        商品企画 企画 = 企画();

        assertThat(企画.状態()).isEqualTo(企画の状態.企画中);
        assertThat(企画.試作().件数()).isZero();
        assertThat(企画.理由()).isEmpty();
    }

    @Test
    void 名称と狙いが空の企画は_起こせない() {
        断られる(() -> 商品企画.起こす(new 企画番号("PLAN-0002"), " ", "狙い", "販路"))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("名称");
        断られる(() -> 商品企画.起こす(new 企画番号("PLAN-0002"), "名称", "", "販路"))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("狙い");
    }

    @Test
    void 試作を記録すると_試作評価になり_試作が増える() {
        商品企画 企画 = 試作評価の企画().試作を記録する(new 試作の記録("味を直した", new 金額(300)));

        assertThat(企画.状態()).isEqualTo(企画の状態.試作評価);
        assertThat(企画.試作().件数()).isEqualTo(2);
    }

    @Test
    void 試作のメモが空なら_記録できない() {
        断られる(() -> new 試作の記録(" ", new 金額(100)))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("メモ");
    }

    @Test
    void 桁が大きすぎる入力は_DBに届く前に断る() {
        String 長い = "あ".repeat(501);
        String 長い名称 = "あ".repeat(101);
        金額 大きい = new 金額(1_000_001L);
        金額 一円 = new 金額(1);
        企画番号 番号 = new 企画番号("PLAN1");

        assertThatThrownBy(() -> 商品企画.起こす(番号, 長い名称, "狙い", "店頭"))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("名称は");
        assertThatThrownBy(() -> new 試作の記録(長い, 一円))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("メモは");
        assertThatThrownBy(() -> new 試作の記録("メモ", 大きい))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("原価の見込みは");
    }

    @Test
    void 原価の見込みは_商品の原価の上限と同じ_100万円まで受ける() {
        assertThat(new 試作の記録("メモ", new 金額(1_000_000L)).原価見込み().円()).isEqualTo(1_000_000L);
        assertThat(new 試作の記録("メモ", new 金額(0)).原価見込み().円()).isZero();
    }

    @Test
    void 店舗の評価は_種別が店舗評価で_原価を持たず_試作評価へ進める() {
        試作の記録 評価 = 試作の記録.店舗評価("店頭で評判がよい");

        assertThat(評価.種別()).isEqualTo(評価の種別.店舗評価);
        assertThat(評価.原価見込み().円()).isZero();
        assertThat(企画().試作を記録する(評価).状態()).isEqualTo(企画の状態.試作評価);
    }

    @Test
    void 原価の見込みが負なら_記録できない() {
        金額 負 = new 金額(-1);
        assertThatThrownBy(() -> new 試作の記録("メモ", 負))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("0 円以上");
    }

    @Test
    void 試作評価の企画は_理由を付けて採用できる() {
        商品企画 企画 = 試作評価の企画().採用する("原価が 320 円で収まり、店舗の評価もよい");

        assertThat(企画.状態()).isEqualTo(企画の状態.採用);
        assertThat(企画.理由()).contains("原価が 320 円");
    }

    @Test
    void 試作の前の企画は_採用できない() {
        断られる(() -> 企画().採用する("理由"))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("採用");
    }

    @Test
    void 採用と見送りは_理由が要る() {
        断られる(() -> 試作評価の企画().採用する(" "))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("理由");
        断られる(() -> 企画().見送る(""))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("理由");
    }

    @Test
    void 企画中でも試作評価でも_理由を付けて見送れる() {
        assertThat(企画().見送る("原料が足りない").状態()).isEqualTo(企画の状態.見送り);
        assertThat(試作評価の企画().見送る("原価が高い").状態()).isEqualTo(企画の状態.見送り);
    }

    @Test
    void 見送った企画には_試作も採用も戻しもできない() {
        商品企画 見送り = 企画().見送る("原料が足りない");

        断られる(() -> 見送り.試作を記録する(new 試作の記録("もう一度", new 金額(100))))
                .isInstanceOf(業務ルール違反.class);
        断られる(() -> 見送り.採用する("やはり採用")).isInstanceOf(業務ルール違反.class);
    }

    @Test
    void 採用した企画は_商品登録済になり_そのあと販売中になる() {
        商品企画 登録済 = 試作評価の企画().採用する("よい").商品登録済にする();
        assertThat(登録済.状態()).isEqualTo(企画の状態.商品登録済);

        assertThat(登録済.販売中にする().状態()).isEqualTo(企画の状態.販売中);
    }

    @Test
    void 採用の前に_商品登録済や販売中にはできない() {
        断られる(() -> 試作評価の企画().商品登録済にする()).isInstanceOf(業務ルール違反.class);
        断られる(() -> 試作評価の企画().採用する("よい").販売中にする()).isInstanceOf(業務ルール違反.class);
    }

    @Test
    void 状態ごとに_進める先が決まっている() {
        assertThat(企画の状態.企画中.進められる(企画の状態.試作評価)).isTrue();
        assertThat(企画の状態.企画中.進められる(企画の状態.採用)).isFalse();
        assertThat(企画の状態.試作評価.進められる(企画の状態.試作評価)).isTrue();
        assertThat(企画の状態.採用.進められる(企画の状態.見送り)).as("商品にする前なら、採用したあとでも見送れる").isTrue();
        assertThat(企画の状態.商品登録済.進められる(企画の状態.見送り)).as("商品にしたあとは見送れない").isFalse();
        assertThat(企画の状態.販売中.進められる(企画の状態.見送り)).as("販売中は見送れない").isFalse();
        assertThat(企画の状態.見送り.進められる(企画の状態.企画中)).isFalse();
        assertThat(企画の状態.販売中.進められる(企画の状態.商品登録済)).isFalse();
    }

    @Test
    void 採用した企画は_商品にする前なら_理由を付けて見送れる() {
        商品企画 採用 = 試作評価の企画().採用する("よい");

        商品企画 見送り = 採用.見送る("原料の値上がりで原価が合わなくなった");

        assertThat(見送り.状態()).isEqualTo(企画の状態.見送り);
        assertThat(見送り.理由()).isEqualTo("原料の値上がりで原価が合わなくなった");
        断られる(() -> 採用.見送る("")).isInstanceOf(業務ルール違反.class).hasMessageContaining("理由");
    }

    @Test
    void 商品にした企画は_見送れない() {
        商品企画 登録済 = 試作評価の企画().採用する("よい").商品登録済にする();

        断られる(() -> 登録済.見送る("やはり見送る")).isInstanceOf(業務ルール違反.class)
                .hasMessageContaining("見送れるのは");
        断られる(() -> 登録済.販売中にする().見送る("やはり見送る")).isInstanceOf(業務ルール違反.class);
    }
}
