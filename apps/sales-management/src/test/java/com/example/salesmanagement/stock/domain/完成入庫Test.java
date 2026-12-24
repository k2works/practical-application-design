package com.example.salesmanagement.stock.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.salesmanagement.product.domain.温度帯;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.業務ルール違反;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class 完成入庫Test {

    private static final LocalDate 今日 = LocalDate.of(2030, 4, 1);
    private static final 商品コード 製品 = new 商品コード("PD-PRODUCT");
    private static final 商品コード 原料A = new 商品コード("PD-RAW-A");
    private static final 完成入庫番号 番号 = new 完成入庫番号("PR-0001");

    @Test
    void US31_9a_受け付けると_製品のロットを_期限と数量と保管場所つきで作る() {
        完成入庫 完成 = 完成入庫.受け付ける(番号, 申込み(12, 今日.plusDays(30), new 原料の使用(原料A, 14)), 今日);

        在庫ロット ロット = 完成.製品ロットにする(new ロット番号("LOT-P1"), new 保管場所("FACTORY-COLD"), 温度帯.冷蔵);

        assertThat(ロット.在庫区分()).isEqualTo(在庫区分.製品);
        assertThat(ロット.商品コード()).isEqualTo(製品);
        assertThat(ロット.入庫数量()).isEqualTo(12);
        assertThat(ロット.期限().日()).isEqualTo(今日.plusDays(30));
        assertThat(完成.使う原料().使用()).containsExactly(new 原料の使用(原料A, 14));
    }

    @Test
    void US31_9b_使う原料が無くても受け付ける() {
        完成入庫 完成 = 完成入庫.受け付ける(番号, 申込み(3, 今日, new 原料の使用の一覧(List.of())), 今日);

        assertThat(完成.使う原料().使用()).isEmpty();
        assertThat(完成.数量()).isEqualTo(3);
    }

    @Test
    void US31_数量は1以上_期限は必須で今日以降() {
        完成入庫の申込み 数量0 = 申込み(0, 今日, 原料なし());
        assertThatThrownBy(() -> 完成入庫.受け付ける(番号, 数量0, 今日))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("数量は 1 以上");
        完成入庫の申込み 期限切れ = 申込み(1, 今日.minusDays(1), 原料なし());
        assertThatThrownBy(() -> 完成入庫.受け付ける(番号, 期限切れ, 今日))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("期限が切れています");
        完成入庫の申込み 期限なし = new 完成入庫の申込み(製品, 1, null, 原料なし());
        assertThatThrownBy(() -> 完成入庫.受け付ける(番号, 期限なし, 今日))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("期限を入力");
    }

    @Test
    void US31_原料は数量が1以上で_同じ原料を2回書けない() {
        assertThatThrownBy(() -> new 原料の使用(原料A, 0))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("原料の数量は 1 以上");
        List<原料の使用> 同じ原料 = List.of(new 原料の使用(原料A, 1), new 原料の使用(原料A, 2));
        assertThatThrownBy(() -> new 原料の使用の一覧(同じ原料))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("同じ原料");
    }

    @Test
    void US31_製造使用の明細は_ロット番号と数量が空でない() {
        ロット番号 ロット = new ロット番号("LOT-A");
        assertThatThrownBy(() -> new 製造使用の明細(原料A, ロット, 0))
                .isInstanceOf(業務ルール違反.class);
        assertThat(new 製造使用の明細(原料A, new ロット番号("LOT-A"), 4).数量()).isEqualTo(4);
    }

    private static 完成入庫の申込み 申込み(int 数量, LocalDate 期限日, 原料の使用... 原料) {
        return 申込み(数量, 期限日, new 原料の使用の一覧(List.of(原料)));
    }

    private static 完成入庫の申込み 申込み(int 数量, LocalDate 期限日, 原料の使用の一覧 原料) {
        return new 完成入庫の申込み(製品, 数量, new 期限(期限日), 原料);
    }

    private static 原料の使用の一覧 原料なし() {
        return new 原料の使用の一覧(List.of());
    }
}
