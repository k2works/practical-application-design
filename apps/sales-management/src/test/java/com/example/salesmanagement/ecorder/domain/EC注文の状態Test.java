package com.example.salesmanagement.ecorder.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;
import org.junit.jupiter.api.Test;

/** 状態の判定は、ここに 1 か所だけある。呼ぶ側（集約・要約・画面・手続き）は、これを使う。 */
class EC注文の状態Test {

    private static Set<EC注文の状態> 該当する(java.util.function.Predicate<EC注文の状態> 判定) {
        Set<EC注文の状態> 結果 = new java.util.LinkedHashSet<>();
        for (EC注文の状態 状態 : EC注文の状態.values()) {
            if (判定.test(状態)) {
                結果.add(状態);
            }
        }
        return 結果;
    }

    @Test
    void 顧客を結べるのは_保留とキャンセルを除く状態() {
        assertThat(該当する(EC注文の状態::顧客を結べる)).containsExactlyInAnyOrder(
                EC注文の状態.取込済, EC注文の状態.引当待ち, EC注文の状態.引当済, EC注文の状態.出荷指示済, EC注文の状態.出荷済);
    }

    @Test
    void 引き当てられるのは_取込済と引当待ち() {
        assertThat(該当する(EC注文の状態::引き当てられる))
                .containsExactlyInAnyOrder(EC注文の状態.取込済, EC注文の状態.引当待ち);
    }

    @Test
    void 出荷後は_出荷済だけ() {
        assertThat(該当する(EC注文の状態::出荷後)).containsExactly(EC注文の状態.出荷済);
    }

    @Test
    void キャンセルで引当を戻すのは_引当済と出荷指示済() {
        assertThat(該当する(EC注文の状態::引当を戻す必要がある))
                .containsExactlyInAnyOrder(EC注文の状態.引当済, EC注文の状態.出荷指示済);
    }
}
