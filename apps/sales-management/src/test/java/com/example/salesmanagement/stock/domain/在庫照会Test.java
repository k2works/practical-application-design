package com.example.salesmanagement.stock.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.salesmanagement.product.domain.温度帯;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.業務ルール違反;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/** 在庫照会の値（US-34）。残日数と、絞り込みの形を確かめる。 */
class 在庫照会Test {

    private static final LocalDate 今日 = LocalDate.of(2030, 4, 1);

    @Test
    void 残日数は_期限の日までの日数で_期限切れは負() {
        assertThat(行(今日.plusDays(5)).残日数(今日)).isEqualTo(5);
        assertThat(行(今日).残日数(今日)).as("期限の日は、残り 0 日（その日までは有効）").isZero();
        assertThat(行(今日.minusDays(2)).残日数(今日)).isEqualTo(-2);
    }

    @Test
    void 期限切れは_期限が今日より前() {
        assertThat(行(今日.minusDays(1)).期限切れ(今日)).isTrue();
        assertThat(行(今日).期限切れ(今日)).isFalse();
    }

    @Test
    void 絞り込みなしは_条件がすべて空() {
        在庫の絞り込み 条件 = 在庫の絞り込み.なし();

        assertThat(条件.温度帯()).isEmpty();
        assertThat(条件.区分()).isEmpty();
        assertThat(条件.商品()).isEmpty();
        assertThat(条件.場所()).isEmpty();
        assertThat(条件.残日数以内()).isEmpty();
    }

    @Test
    void 残日数以内は_期限の上限の日付にできる() {
        在庫の絞り込み 条件 = new 在庫の絞り込み(温度帯.冷凍, null, null, null, 30);

        assertThat(条件.期限の上限(今日)).contains(LocalDate.of(2030, 5, 1));
        assertThat(在庫の絞り込み.なし().期限の上限(今日)).isEmpty();
    }

    @Test
    void 残日数以内は_0以上() {
        assertThatThrownBy(() -> new 在庫の絞り込み(null, null, null, null, -1))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("0 以上");
    }

    private static 在庫の行 行(LocalDate 期限) {
        return new 在庫の行(
                new ロットの鍵(new 商品コード("PD000001"), new ロット番号("LOT-A")), new 保管場所("FACTORY-COLD"),
                温度帯.冷蔵, 在庫区分.原料, new 期限(期限), 5);
    }
}
