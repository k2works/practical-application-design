package com.example.salesmanagement.security.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.記録の対象;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

/** 監査ログに残す 1 件。 */
class 監査記録Test {

    /** ログインの失敗では、画面から入力された任意の文字列が届く。 */
    @Test
    void 長すぎるログインIDは列の長さで切り詰めて残す() {
        監査記録 記録 = new 監査記録("a".repeat(80), 監査操作.ログイン失敗, 記録の結果.失敗,
                new 記録の対象("利用者マスタ", "a".repeat(120)), LocalDateTime.of(2030, 4, 1, 10, 0), null);

        assertThat(記録.ログインID()).hasSize(50);
        assertThat(記録.対象().レコードID()).hasSize(100);
    }
}
