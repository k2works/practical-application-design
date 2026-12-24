package com.example.salesmanagement.stock.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.salesmanagement.product.domain.温度帯;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.業務ルール違反;
import java.time.LocalDate;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** 期限の状態（US-35 9-a、9-b）。閾値ちょうど、期限の当日・前日の境界を確かめる。 */
class 期限の状態Test {

    private static final LocalDate 今日 = LocalDate.of(2030, 4, 1);

    @Test
    void 残日数が閾値より大きければ_期限内() {
        assertThat(期限の状態.判定する(3, 2)).isEqualTo(期限の状態.期限内);
    }

    @Test
    void 閾値ちょうどは_期限間近() {
        assertThat(期限の状態.判定する(2, 2)).isEqualTo(期限の状態.期限間近);
    }

    @Test
    void 期限の当日は_期限間近_前日は期限切れ() {
        assertThat(期限の状態.判定する(0, 2)).isEqualTo(期限の状態.期限間近);
        assertThat(期限の状態.判定する(-1, 2)).isEqualTo(期限の状態.期限切れ);
    }

    @Test
    void 閾値が0なら_期限の当日だけが期限間近() {
        assertThat(期限の状態.判定する(0, 0)).isEqualTo(期限の状態.期限間近);
        assertThat(期限の状態.判定する(1, 0)).isEqualTo(期限の状態.期限内);
    }

    @Test
    void 通知の対象は_期限内以外() {
        assertThat(期限の状態.期限内.通知の対象()).isFalse();
        assertThat(期限の状態.期限間近.通知の対象()).isTrue();
        assertThat(期限の状態.期限切れ.通知の対象()).isTrue();
    }

    @Test
    void 閾値は温度帯ごと_初期値は冷蔵2_冷凍30_常温7() {
        期限の閾値の設定 設定 = 期限の閾値の設定.初期値();

        assertThat(設定.日数(温度帯.冷蔵)).isEqualTo(2);
        assertThat(設定.日数(温度帯.冷凍)).isEqualTo(30);
        assertThat(設定.日数(温度帯.常温)).isEqualTo(7);
    }

    @Test
    void ロットの状態は_温度帯の閾値で決まる() {
        期限の閾値の設定 設定 = 期限の閾値の設定.初期値();

        assertThat(設定.状態(行(温度帯.冷凍, 30), 今日)).as("冷凍は 30 日以内で期限間近").isEqualTo(期限の状態.期限間近);
        assertThat(設定.状態(行(温度帯.冷凍, 31), 今日)).isEqualTo(期限の状態.期限内);
        assertThat(設定.状態(行(温度帯.冷蔵, 3), 今日)).as("冷蔵は 3 日では期限内").isEqualTo(期限の状態.期限内);
        assertThat(設定.状態(行(温度帯.冷蔵, -1), 今日)).isEqualTo(期限の状態.期限切れ);
    }

    @Test
    void 閾値を変えても_元の設定は変わらず_ほかの温度帯もそのまま() {
        期限の閾値の設定 元 = 期限の閾値の設定.初期値();

        期限の閾値の設定 変更後 = 元.変更する(温度帯.冷蔵, 5);

        assertThat(変更後.日数(温度帯.冷蔵)).isEqualTo(5);
        assertThat(変更後.日数(温度帯.冷凍)).isEqualTo(30);
        assertThat(元.日数(温度帯.冷蔵)).isEqualTo(2);
    }

    @Test
    void 閾値を負にはできない() {
        期限の閾値の設定 元 = 期限の閾値の設定.初期値();

        assertThatThrownBy(() -> 変更を試す(元, -1))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("0 以上");
    }

    @Test
    void 設定は_温度帯がそろっていなければならない() {
        Map<温度帯, Integer> 足りない設定 = Map.of(温度帯.冷蔵, 2);

        assertThatThrownBy(() -> new 期限の閾値の設定(足りない設定))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("閾値");
    }

    @Test
    void 閾値は0以上() {
        Map<温度帯, Integer> 負の設定 = Map.of(温度帯.冷蔵, -1, 温度帯.冷凍, 30, 温度帯.常温, 7);

        assertThatThrownBy(() -> new 期限の閾値の設定(負の設定))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("0 以上");
    }

    @Test
    void 期限内の通知は作れない() {
        ロットの鍵 ロット = new ロットの鍵(new 商品コード("PD000001"), new ロット番号("LOT-A"));

        assertThatThrownBy(() -> new 期限の通知(ロット, 期限の状態.期限内, 今日))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("期限内");
        assertThat(new 期限の通知(ロット, 期限の状態.期限間近, 今日).状態()).isEqualTo(期限の状態.期限間近);
    }

    private static void 変更を試す(期限の閾値の設定 設定, int 日数) {
        assertThat(設定.変更する(温度帯.冷蔵, 日数)).isNotNull();
    }

    private static 在庫の行 行(温度帯 温度, int 残日数) {
        return new 在庫の行(
                new ロットの鍵(new 商品コード("PD000001"), new ロット番号("LOT-A")), new 保管場所("FACTORY-COLD"),
                温度, 在庫区分.原料, new 期限(今日.plusDays(残日数)), 5);
    }
}
