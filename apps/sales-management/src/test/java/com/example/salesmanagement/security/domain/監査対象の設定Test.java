package com.example.salesmanagement.security.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.salesmanagement.shared.監査操作;
import java.util.Set;
import org.junit.jupiter.api.Test;

/** どの操作を監査ログに残すか（US-25）。 */
class 監査対象の設定Test {

    private final 監査対象の設定 設定 = new 監査対象の設定(Set.of(監査操作.閲覧, 監査操作.ログイン失敗, 監査操作.権限変更));

    @Test
    void 記録しないと設定した操作は残さない() {
        assertThat(設定.記録するか(監査操作.閲覧)).isFalse();
        assertThat(設定.記録するか(監査操作.取消)).isTrue();
    }

    @Test
    void ログインの失敗と権限の変更は設定で外せない() {
        assertThat(設定.記録するか(監査操作.ログイン失敗)).isTrue();
        assertThat(設定.記録するか(監査操作.権限変更)).isTrue();
    }
}
