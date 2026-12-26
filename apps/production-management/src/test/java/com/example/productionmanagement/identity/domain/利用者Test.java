package com.example.productionmanagement.identity.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Set;
import org.junit.jupiter.api.Test;

/** ログインできる利用者の条件（US-36）。 */
class 利用者Test {

    private static final ロックの決まり 決まり = new ロックの決まり(5, Duration.ofMinutes(15));
    private static final LocalDateTime 今 = LocalDateTime.of(2027, 1, 5, 9, 0);
    private static final パスワードハッシュ 設定済み = new パスワードハッシュ("{bcrypt}dummy");

    @Test
    void 有効でパスワードが設定されていればログインできる() {
        assertThat(利用者(設定済み, 利用者状態.有効).ログインできる(決まり, 今)).isTrue();
    }

    @Test
    void 停止された利用者はログインできない() {
        assertThat(利用者(設定済み, 利用者状態.停止).ログインできる(決まり, 今)).isFalse();
    }

    @Test
    void パスワードが未設定の利用者はログインできない() {
        assertThat(利用者(パスワードハッシュ.未設定, 利用者状態.有効).ログインできる(決まり, 今)).isFalse();
    }

    private static 利用者 利用者(パスワードハッシュ ハッシュ, 利用者状態 状態) {
        利用者の内容 内容 = new 利用者の内容(
                new 利用者名("佐藤"), new 部門コード("500"), new 役割の集まり(Set.of(役割.営業)), false);
        return new 利用者(new ログインID("sato"), 内容, new 保存したパスワード(ハッシュ, false), 状態,
                ログインの失敗.なし, new 利用者の版(1, 1));
    }
}
