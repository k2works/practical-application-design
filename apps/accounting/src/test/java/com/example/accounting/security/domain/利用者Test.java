package com.example.accounting.security.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/** ログインできる利用者の条件（US-23）。 */
class 利用者Test {

    private static final ログインID ログインID = new ログインID("keiri");
    private static final パスワードハッシュ 設定済み = new パスワードハッシュ("{bcrypt}dummy");
    private static final ロックの規則 規則 = new ロックの規則(5, Duration.ofMinutes(15));
    private static final LocalDateTime 今 = LocalDateTime.of(2027, 4, 1, 9, 0);
    private static final ログインの失敗 ロック中 = new ログインの失敗(5, Optional.of(今));

    @Test
    void 有効でパスワードが設定されていればログインできる() {
        利用者 利用者 = new 利用者(ログインID, 設定済み, 利用の状態.使える(), ログインの失敗.なし(), 役割.経理担当者);

        assertThat(利用者.ログインできる(今, 規則)).isTrue();
        assertThat(利用者.失敗の理由(今, 規則)).isEqualTo(ログイン失敗の理由.パスワードの誤り);
    }

    @Test
    void 停止された利用者はログインできない() {
        ログインできない(new 利用者(ログインID, 設定済み, 利用の状態.停止した(), ロック中, 役割.経理担当者), ログイン失敗の理由.停止中);
    }

    @Test
    void パスワードが未設定の利用者はログインできない() {
        ログインできない(new 利用者(ログインID, new パスワードハッシュ("!"), 利用の状態.使える(), ログインの失敗.なし(), 役割.経理担当者),
                ログイン失敗の理由.パスワード未設定);
    }

    @Test
    void ロックされている利用者はログインできない() {
        ログインできない(new 利用者(ログインID, 設定済み, 利用の状態.使える(), ロック中, 役割.経理担当者), ログイン失敗の理由.ロック中);
    }

    private static void ログインできない(利用者 利用者, ログイン失敗の理由 理由) {
        assertThat(利用者.ログインできる(今, 規則)).isFalse();
        assertThat(利用者.失敗の理由(今, 規則)).isEqualTo(理由);
    }
}
