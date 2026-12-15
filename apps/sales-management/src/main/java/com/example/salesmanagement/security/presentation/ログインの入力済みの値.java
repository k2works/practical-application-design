package com.example.salesmanagement.security.presentation;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import org.springframework.stereotype.Component;

/**
 * 開発環境とデモ環境で、ログインの画面に入力しておく値。メモリにだけ持つ。
 */
@Component
public class ログインの入力済みの値 {

    private final AtomicReference<値> 覚えた値 = new AtomicReference<>();

    void 覚える(String loginId, String password) {
        覚えた値.set(new 値(loginId, password));
    }

    Optional<値> 取り出す() {
        return Optional.ofNullable(覚えた値.get());
    }

    record 値(String loginId, String password) {
    }
}
