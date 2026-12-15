package com.example.salesmanagement.security.domain;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.salesmanagement.shared.業務ルール違反;
import java.util.List;
import org.junit.jupiter.api.Test;

/** 変更の後も、有効な管理者が 1 人以上いる（US-23）。 */
class 管理者の条件Test {

    private static final ログインID 専務 = new ログインID("senmu");
    private static final ログインID 副 = new ログインID("fuku");

    @Test
    void ただ1人の管理者は管理者でなくせない() {
        管理者の条件 条件 = new 管理者の条件(new ログインIDの一覧(List.of(専務)));

        assertThatThrownBy(() -> 条件.外してよいか確かめる(専務))
                .isInstanceOf(業務ルール違反.class)
                .hasMessageContaining("管理者がいなくなる");
    }

    @Test
    void ほかに管理者がいれば外せる() {
        assertThatCode(() -> new 管理者の条件(new ログインIDの一覧(List.of(専務, 副))).外してよいか確かめる(専務))
                .doesNotThrowAnyException();
    }

    @Test
    void 管理者でない利用者はいつでも変えられる() {
        assertThatCode(() -> new 管理者の条件(new ログインIDの一覧(List.of(専務))).外してよいか確かめる(副))
                .doesNotThrowAnyException();
    }
}
