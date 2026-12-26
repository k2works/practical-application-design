package com.example.accounting.security.domain;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.accounting.shared.業務ルール違反;
import java.util.List;
import org.junit.jupiter.api.Test;

class 有効な責任者Test {

    private final ログインID 一人目 = new ログインID("sekinin");
    private final ログインID 二人目 = new ログインID("yamada");

    @Test
    void 最後の責任者は外せない() {
        有効な責任者 一人だけ = new 有効な責任者(List.of(一人目));

        assertThatThrownBy(() -> 一人だけ.外せることを確かめる(一人目))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("最後の");
    }

    @Test
    void ほかに責任者がいるか_責任者でなければ外せる() {
        assertThatCode(() -> new 有効な責任者(List.of(一人目, 二人目)).外せることを確かめる(一人目))
                .doesNotThrowAnyException();
        assertThatCode(() -> new 有効な責任者(List.of(一人目)).外せることを確かめる(二人目)).doesNotThrowAnyException();
    }
}
