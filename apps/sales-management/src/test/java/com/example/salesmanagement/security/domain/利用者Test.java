package com.example.salesmanagement.security.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** ログインできる利用者の条件（US-22）。 */
class 利用者Test {

    private static final ログインID ログインID = new ログインID("staff");
    private static final パスワードハッシュ 設定済みのハッシュ = new パスワードハッシュ("{bcrypt}dummy");

    @Test
    void 有効でパスワードが設定されていればログインできる() {
        assertThat(new 利用者(ログインID, 設定済みのハッシュ, 利用者状態.有効, 役割の集まり.of(役割.店舗スタッフ), ログインの失敗.なし(), true)
                .ログインできる()).isTrue();
    }

    @Test
    void 停止された利用者はログインできない() {
        assertThat(new 利用者(ログインID, 設定済みのハッシュ, 利用者状態.停止, 役割の集まり.of(役割.店舗スタッフ), ログインの失敗.なし(), true)
                .ログインできる()).isFalse();
    }

    @Test
    void パスワードが未設定の利用者はログインできない() {
        assertThat(new 利用者(ログインID, new パスワードハッシュ("!"), 利用者状態.有効, 役割の集まり.of(役割.店舗スタッフ), ログインの失敗.なし(), true)
                .ログインできる()).isFalse();
    }
}
