package com.example.productionmanagement.master.domain;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.productionmanagement.shared.業務ルール違反;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** 画面からは送れない組合せを、設定が断る。 */
class 標準工程の設定Test {

    private static final 工程コード プレス = new 工程コード("PRESS");
    private static final 工程コード 組付 = new 工程コード("ASM");
    private static final 金型コード 金型 = new 金型コード("D-1");
    private static final 標準工程の選択肢 選択肢 = new 標準工程の選択肢(
            new 工程一覧(List.of(工程と設備の用意.工程(プレス, "プレス加工"), 工程と設備の用意.工程(組付, "製品部品組付"))),
            new 設備一覧(List.of(工程と設備の用意.設備("P-1", プレス), 工程と設備の用意.無効な設備("P-2", プレス))),
            new 金型一覧(List.of(new 金型(金型, "鍋用"))));

    @Test
    void 工程に属する設備と_ある金型なら設定できる() {
        標準工程の設定 設定 = 設定する(プレス, "P-1", new 段取の基準(金型, new 標準段取時間(0)));

        assertThatCode(() -> 設定.確かめる(製品区分.プレス加工製品, 選択肢)).doesNotThrowAnyException();
    }

    @Test
    void ほかの工程の設備は_候補にできない() {
        標準工程の設定 設定 = 設定する(組付, "P-1", 段取の基準.なし);

        assertThatThrownBy(() -> 設定.確かめる(製品区分.プレス加工製品, 選択肢))
                .isInstanceOf(業務ルール違反.class).hasMessage("設備の候補を選び直してください");
    }

    @Tag("US-02-AC2")
    @Test
    void 無効な設備は_候補にできない() {
        標準工程の設定 設定 = 設定する(プレス, "P-2", 段取の基準.なし);

        assertThatThrownBy(() -> 設定.確かめる(製品区分.プレス加工製品, 選択肢))
                .isInstanceOf(業務ルール違反.class).hasMessage("設備の候補を選び直してください");
    }

    @Test
    void 金型と段取時間は_プレス加工だけが持つ() {
        標準工程の設定 設定 = 設定する(組付, null, new 段取の基準(金型, null));

        assertThatThrownBy(() -> 設定.確かめる(製品区分.プレス加工製品, 選択肢))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("プレス加工だけ");
    }

    @Test
    void ない金型は_設定できない() {
        標準工程の設定 設定 = 設定する(プレス, null, new 段取の基準(new 金型コード("なし"), null));

        assertThatThrownBy(() -> 設定.確かめる(製品区分.プレス加工製品, 選択肢))
                .isInstanceOf(業務ルール違反.class).hasMessage("使用金型を選び直してください");
    }

    private static 標準工程の設定 設定する(工程コード 工程, String 設備, 段取の基準 段取) {
        List<設備コード> 候補 = 設備 == null ? List.of() : List.of(new 設備コード(設備));
        return new 標準工程の設定(List.of(new 工程の基準(工程, new 設備候補(候補), null, 段取)));
    }
}
