package com.example.productionmanagement.identity.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;
import org.junit.jupiter.api.Test;

/** ログインできる利用者の条件（US-36）。 */
class 利用者Test {

    private static final パスワードハッシュ 設定済み = new パスワードハッシュ("{bcrypt}dummy");

    @Test
    void 有効でパスワードが設定されていればログインできる() {
        assertThat(利用者(設定済み, 利用者状態.有効).ログインできる()).isTrue();
    }

    @Test
    void 停止された利用者はログインできない() {
        assertThat(利用者(設定済み, 利用者状態.停止).ログインできる()).isFalse();
    }

    @Test
    void パスワードが未設定の利用者はログインできない() {
        assertThat(利用者(パスワードハッシュ.未設定, 利用者状態.有効).ログインできる()).isFalse();
    }

    private static 利用者 利用者(パスワードハッシュ ハッシュ, 利用者状態 状態) {
        return new 利用者(new ログインID("sato"), "佐藤", ハッシュ, 状態, new 役割の集まり(Set.of(役割.営業)));
    }
}
