package com.example.accounting.master.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.accounting.shared.業務ルール違反;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/** 費用の科目だけが、費用の区分を必ず持つ（US-02）。 */
class 科目の分類Test {

    @ParameterizedTest
    @EnumSource(費用区分.class)
    void 費用の科目は費用の区分を持つ(費用区分 区分) {
        assertThat(new 科目の分類(取引要素区分.費用, Optional.of(区分)).費用の区分()).contains(区分);
    }

    @Test
    void 費用の科目は費用の区分がないと作れない() {
        var 区分なし = Optional.<費用区分>empty();
        assertThatThrownBy(() -> new 科目の分類(取引要素区分.費用, 区分なし))
                .isInstanceOf(業務ルール違反.class)
                .hasMessage("費用の科目は、費用の区分（変動費・固定費・対象外）を選んでください。");
    }

    @ParameterizedTest
    @EnumSource(value = 取引要素区分.class, mode = EnumSource.Mode.EXCLUDE, names = "費用")
    void 費用以外の科目は費用の区分を持てない(取引要素区分 要素) {
        assertThat(new 科目の分類(要素, Optional.empty()).費用の区分()).isEmpty();
        var 対象外の区分 = Optional.of(費用区分.対象外);
        assertThatThrownBy(() -> new 科目の分類(要素, 対象外の区分))
                .isInstanceOf(業務ルール違反.class)
                .hasMessage("費用の区分は、費用の科目だけで選べます。");
    }
}
