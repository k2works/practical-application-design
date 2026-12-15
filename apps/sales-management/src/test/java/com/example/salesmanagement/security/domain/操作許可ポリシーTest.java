package com.example.salesmanagement.security.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

/** 役割が操作を許すかの判断（US-24）。 */
class 操作許可ポリシーTest {

    private static final 役割操作権限 権限 = new 役割操作権限(Map.of(
            役割.店舗スタッフ, Set.of(操作.店頭販売),
            役割.経営, Set.of(操作.売上の参照)));

    private final 操作許可ポリシー ポリシー = new 操作許可ポリシー();

    @Test
    void 役割に許された操作だけができる() {
        利用者 店舗スタッフ = 利用者(利用者状態.有効, 役割.店舗スタッフ);

        assertThat(ポリシー.許すか(店舗スタッフ, 操作.店頭販売, 権限)).isTrue();
        assertThat(ポリシー.許すか(店舗スタッフ, 操作.利用者の管理, 権限)).isFalse();
    }

    @Test
    void 兼務する役割は許された操作を合わせる() {
        利用者 兼務 = 利用者(利用者状態.有効, 役割.店舗スタッフ, 役割.経営);

        assertThat(ポリシー.許すか(兼務, 操作.店頭販売, 権限)).isTrue();
        assertThat(ポリシー.許すか(兼務, 操作.売上の参照, 権限)).isTrue();
    }

    @Test
    void 停止された利用者はどの操作もできない() {
        assertThat(ポリシー.許すか(利用者(利用者状態.停止, 役割.店舗スタッフ), 操作.店頭販売, 権限)).isFalse();
    }

    @Test
    void 初回のパスワードを設定するまでどの操作もできない() {
        利用者 設定前 = new 利用者(new ログインID("x"), new パスワードハッシュ("{bcrypt}dummy"), 利用者状態.有効,
                役割の集まり.of(役割.店舗スタッフ), ログインの失敗.なし(), false);

        assertThat(ポリシー.許すか(設定前, 操作.店頭販売, 権限)).isFalse();
    }

    private static 利用者 利用者(利用者状態 状態, 役割... 役割) {
        return new 利用者(new ログインID("x"), new パスワードハッシュ("{bcrypt}dummy"), 状態, 役割の集まり.of(役割), ログインの失敗.なし(), true);
    }
}
