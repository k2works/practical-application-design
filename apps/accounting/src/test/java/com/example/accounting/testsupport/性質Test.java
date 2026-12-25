package com.example.accounting.testsupport;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** 性質テストは、失敗した入力を種から作り直せる。 */
class 性質Test {

    @Test
    void 千回確かめる() {
        List<Long> 作った値 = new ArrayList<>();

        性質.いつも成り立つ(乱数 -> 作った値.add(乱数.nextLong()));

        assertThat(作った値).hasSize(1_000).doesNotHaveDuplicates();
    }

    @Test
    void 失敗すると種を示し_同じ種で同じ入力になる() {
        List<Long> 作った値 = new ArrayList<>();

        assertThatThrownBy(() -> 性質.この種で成り立つ(42L, 乱数 -> {
            作った値.add(乱数.nextLong());
            assertThat(作った値).isEmpty();
        })).isInstanceOf(AssertionError.class).hasMessageContaining("再現する種: 42L");

        性質.この種で成り立つ(42L, 乱数 -> assertThat(作った値).containsExactly(乱数.nextLong()));
    }
}
