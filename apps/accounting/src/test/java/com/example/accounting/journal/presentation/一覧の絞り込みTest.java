package com.example.accounting.journal.presentation;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import org.junit.jupiter.api.Test;

/** 仕訳一覧の指定の読み方。 */
class 一覧の絞り込みTest {

    @Test
    void ログインし直した後の印は_指定に数えない() {
        assertThat(new 一覧の絞り込み(Map.of("continue", "")).初めの表示()).isTrue();
        assertThat(new 一覧の絞り込み(Map.of("continue", "", "status", "確定")).初めの表示()).isFalse();
    }

    @Test
    void 記号を含む条件は_次のページでも同じ値で渡る() {
        assertThat(new 一覧の絞り込み(Map.of("description", "A+B&C %")).問い合わせ(2))
                .isEqualTo("?description=A%2BB%26C+%25&page=2");
    }
}
