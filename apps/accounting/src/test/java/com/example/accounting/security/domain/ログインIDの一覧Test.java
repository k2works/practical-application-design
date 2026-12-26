package com.example.accounting.security.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** パスワードが未設定の利用者を、起動のときに知らせる。 */
class ログインIDの一覧Test {

    private static final ログインID 経理 = new ログインID("keiri");
    private static final ログインID 責任者 = new ログインID("sekinin");

    @Test
    void 空かどうかを答える() {
        assertThat(new ログインIDの一覧(List.of()).空である()).isTrue();
        assertThat(new ログインIDの一覧(List.of(経理)).空である()).isFalse();
    }

    @Test
    void すべての利用者に_順に行う() {
        List<ログインID> 行った相手 = new ArrayList<>();

        new ログインIDの一覧(List.of(経理, 責任者)).それぞれに行う(行った相手::add);

        assertThat(行った相手).containsExactly(経理, 責任者);
    }
}
