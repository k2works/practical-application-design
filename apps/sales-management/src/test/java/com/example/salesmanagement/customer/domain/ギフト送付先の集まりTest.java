package com.example.salesmanagement.customer.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.salesmanagement.shared.業務ルール違反;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** ギフト送付先は、有効なものが 10 件まで（Q24）。無効にしたものは数えない（Q25）。 */
class ギフト送付先の集まりTest {

    @Test
    void 有効な送付先が10件なら11件目は足せない() {
        ギフト送付先の集まり 集まり = new ギフト送付先の集まり(送付先を作る(10, true));

        assertThatThrownBy(集まり::足せることを確かめる)
                .isInstanceOf(業務ルール違反.class)
                .hasMessageContaining("10 件まで");
    }

    @Test
    void 有効な送付先が9件なら足せる() {
        ギフト送付先の集まり 集まり = new ギフト送付先の集まり(送付先を作る(9, true));

        集まり.足せることを確かめる();

        assertThat(集まり.有効な件数()).isEqualTo(9);
    }

    @Test
    void 無効にした送付先は数えず一覧にも出さない() {
        List<ギフト送付先> 送付先 = new ArrayList<>(送付先を作る(10, true));
        送付先.add(送付先(11, false));
        ギフト送付先の集まり 集まり = new ギフト送付先の集まり(送付先);

        assertThat(集まり.有効な件数()).isEqualTo(10);
        assertThat(集まり.有効なもの().全部()).hasSize(10).allMatch(ギフト送付先::有効);
    }

    @Test
    void 宛名と住所は空にできない() {
        assertThatThrownBy(() -> new 宛名(" ")).isInstanceOf(業務ルール違反.class);
        assertThatThrownBy(() -> new 住所("")).isInstanceOf(業務ルール違反.class);
        String 長い宛名 = "あ".repeat(101);
        String 長い住所 = "あ".repeat(201);
        assertThatThrownBy(() -> new 宛名(長い宛名)).isInstanceOf(業務ルール違反.class);
        assertThatThrownBy(() -> new 住所(長い住所)).isInstanceOf(業務ルール違反.class);
    }

    @Test
    void 宛名と住所の前後の空白は取る() {
        assertThat(new 宛名(" 山田 花子 ").値()).isEqualTo("山田 花子");
        assertThat(new 住所(" 東京都千代田区 ").値()).isEqualTo("東京都千代田区");
    }

    @Test
    void 有効な送付先がなければ_直せない_無効にできない() {
        ギフト送付先の集まり 集まり = new ギフト送付先の集まり(List.of(送付先(1, true), 送付先(2, false)));

        集まり.直せることを確かめる(1);
        集まり.無効にできることを確かめる(1);
        assertThatThrownBy(() -> 集まり.直せることを確かめる(2)).isInstanceOf(業務ルール違反.class)
                .hasMessage("ギフト送付先が見つかりません");
        assertThatThrownBy(() -> 集まり.無効にできることを確かめる(3)).isInstanceOf(業務ルール違反.class)
                .hasMessage("ギフト送付先が見つかりません");
    }

    @Test
    void 戻せるのは_無効な送付先で_有効な件数が上限に満たないとき() {
        ギフト送付先の集まり 集まり = new ギフト送付先の集まり(List.of(送付先(1, true), 送付先(2, false)));

        集まり.戻せることを確かめる(2);
        assertThatThrownBy(() -> 集まり.戻せることを確かめる(1)).isInstanceOf(業務ルール違反.class)
                .hasMessage("ギフト送付先が見つかりません");
    }

    @Test
    void 有効な送付先が上限のときは_戻せない() {
        List<ギフト送付先> 送付先 = new ArrayList<>(送付先を作る(10, true));
        送付先.add(送付先(11, false));
        ギフト送付先の集まり 集まり = new ギフト送付先の集まり(送付先);

        assertThatThrownBy(() -> 集まり.戻せることを確かめる(11)).isInstanceOf(業務ルール違反.class)
                .hasMessageContaining("10 件まで");
    }

    private static List<ギフト送付先> 送付先を作る(int 件数, boolean 有効) {
        List<ギフト送付先> 一覧 = new ArrayList<>();
        for (int 番号 = 1; 番号 <= 件数; 番号++) {
            一覧.add(送付先(番号, 有効));
        }
        return 一覧;
    }

    private static ギフト送付先 送付先(int 番号, boolean 有効) {
        return new ギフト送付先(番号, new 宛名("宛名" + 番号), new 住所("住所" + 番号), new 電話番号("0312345678"), 有効);
    }
}
