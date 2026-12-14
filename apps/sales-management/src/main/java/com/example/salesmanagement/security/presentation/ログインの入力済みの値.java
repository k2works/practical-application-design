package com.example.salesmanagement.security.presentation;

import java.util.Optional;
import org.springframework.stereotype.Component;

/**
 * 開発環境で、ログインの画面に入力しておく値。メモリにだけ持つ。
 */
@Component
public class ログインの入力済みの値 {

    private volatile 値 値;

    void 覚える(String loginId, String password) {
        this.値 = new 値(loginId, password);
    }

    Optional<値> 取り出す() {
        return Optional.ofNullable(値);
    }

    record 値(String loginId, String password) {
    }
}
