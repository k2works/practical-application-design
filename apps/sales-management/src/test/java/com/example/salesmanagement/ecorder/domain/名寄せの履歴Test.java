package com.example.salesmanagement.ecorder.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.顧客番号;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class 名寄せの履歴Test {

    private static final EC注文番号 注文 = new EC注文番号("EC-1");
    private static final 顧客番号 花子 = new 顧客番号("CST000001");
    private static final 顧客番号 太郎 = new 顧客番号("CST000002");

    @Test
    void 何も無ければ_統合先は無い() {
        assertThat(new 名寄せの履歴(List.of()).現在の統合先()).isEmpty();
    }

    @Test
    void 統合すると_統合の行ができ_いまの統合先になる() {
        名寄せの行 行 = new 名寄せの履歴(List.of()).統合する(注文, 花子);

        assertThat(行).isEqualTo(new 名寄せの行(注文, 花子, 名寄せの種類.統合));
        assertThat(new 名寄せの履歴(List.of(行)).現在の統合先()).contains(花子);
    }

    @Test
    void 統合済みの注文は_もう一度統合できない() {
        名寄せの履歴 履歴 = new 名寄せの履歴(List.of(new 名寄せの行(注文, 花子, 名寄せの種類.統合)));

        assertThatThrownBy(() -> 履歴.統合する(注文, 太郎))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("すでに統合");
    }

    @Test
    void 解除すると_解除の行ができ_統合先は無くなる() {
        名寄せの履歴 統合後 = new 名寄せの履歴(List.of(new 名寄せの行(注文, 花子, 名寄せの種類.統合)));

        名寄せの行 解除 = 統合後.解除する(注文, Optional.empty());

        assertThat(解除).isEqualTo(new 名寄せの行(注文, 花子, 名寄せの種類.解除));
        assertThat(new 名寄せの履歴(List.of(統合後.行().get(0), 解除)).現在の統合先()).isEmpty();
    }

    @Test
    void 統合していない注文は_解除できない() {
        名寄せの履歴 空 = new 名寄せの履歴(List.of());
        Optional<解除の理由> 理由なし = Optional.empty();

        assertThatThrownBy(() -> 空.解除する(注文, 理由なし))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("統合していません");
    }

    @Test
    void 解除したあとは_別の顧客に統合し直せる() {
        名寄せの履歴 履歴 = new 名寄せの履歴(List.of(
                new 名寄せの行(注文, 花子, 名寄せの種類.統合), new 名寄せの行(注文, 花子, 名寄せの種類.解除)));

        assertThat(履歴.統合する(注文, 太郎)).isEqualTo(new 名寄せの行(注文, 太郎, 名寄せの種類.統合));
    }
}
